import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.*;

public class FunctionApp extends JFrame {

    private JTextField functionField = new JTextField("exp(-a*x)*sin(x)");
    private JTextField paramField = new JTextField("1.0");
    private JTextField startField = new JTextField("-6");
    private JTextField stopField = new JTextField("6");
    private JTextField stepField = new JTextField("0.1");

    private JRadioButton analyticBtn = new JRadioButton("Analytical", true);
    private JRadioButton treeSetBtn = new JRadioButton("CSV -> TreeSet");
    private JRadioButton treeMapBtn = new JRadioButton("CSV -> TreeMap");

    private ChartPanel chartPanel;

    public FunctionApp() {
        setTitle("Function Plotter");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new GridLayout(3, 4));

        top.add(new JLabel("f(x)="));
        top.add(functionField);
        top.add(new JLabel("a="));
        top.add(paramField);

        top.add(new JLabel("Start"));
        top.add(startField);
        top.add(new JLabel("Stop"));
        top.add(stopField);

        top.add(new JLabel("Step"));
        top.add(stepField);

        ButtonGroup group = new ButtonGroup();
        group.add(analyticBtn);
        group.add(treeSetBtn);
        group.add(treeMapBtn);

        top.add(analyticBtn);
        top.add(treeSetBtn);
        top.add(treeMapBtn);

        add(top, BorderLayout.NORTH);

        JButton plotBtn = new JButton("Plot");
        plotBtn.addActionListener(e -> plot());
        add(plotBtn, BorderLayout.SOUTH);

        chartPanel = new ChartPanel(null);
        add(chartPanel, BorderLayout.CENTER);

        setVisible(true);
    }

    private void plot() {
        double start = Double.parseDouble(startField.getText());
        double stop = Double.parseDouble(stopField.getText());
        double step = Double.parseDouble(stepField.getText());
        double a = Double.parseDouble(paramField.getText());

        XYSeries functionSeries = new XYSeries("Function");
        XYSeries derivativeSeries = new XYSeries("Derivative");

        if (analyticBtn.isSelected()) {
            for (double x = start; x <= stop; x += step) {
                double y = evaluate(functionField.getText(), x, a);
                double dy = numericalDerivative(functionField.getText(), x, a);
                functionSeries.add(x, y);
                derivativeSeries.add(x, dy);
            }
        } else {
            JFileChooser chooser = new JFileChooser();
            int res = chooser.showOpenDialog(this);
            if (res != JFileChooser.APPROVE_OPTION) return;

            File file = chooser.getSelectedFile();
            try {
                if (treeSetBtn.isSelected()) {
                    TreeSet<Point> set = loadToTreeSet(file);
                    for (Point p : set) {
                        functionSeries.add(p.x, p.y);
                    }
                } else {
                    TreeMap<Double, Double> map = loadToTreeMap(file);
                    for (Map.Entry<Double, Double> entry : map.entrySet()) {
                        functionSeries.add(entry.getKey(), entry.getValue());
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(functionSeries);
        if (analyticBtn.isSelected())
            dataset.addSeries(derivativeSeries);

        JFreeChart chart = ChartFactory.createXYLineChart(
                "Function Plot",
                "X",
                "Y",
                dataset
        );

        chartPanel.setChart(chart);
    }

    private double evaluate(String expr, double x, double a) {
        Expression e = new ExpressionBuilder(expr)
                .variables("x", "a")
                .build()
                .setVariable("x", x)
                .setVariable("a", a);
        return e.evaluate();
    }

    private double numericalDerivative(String expr, double x, double a) {
        double h = 1e-5;
        return (evaluate(expr, x + h, a) - evaluate(expr, x - h, a)) / (2 * h);
    }

    private TreeSet<Point> loadToTreeSet(File file) throws Exception {
        TreeSet<Point> set = new TreeSet<>();
        BufferedReader br = new BufferedReader(new FileReader(file));
        String line;
        br.readLine();
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;
            String[] parts = line.split("[,;\\t]");
            if (parts.length < 2) continue;
            double x = Double.parseDouble(parts[0].trim());
            double y = Double.parseDouble(parts[1].trim());
            set.add(new Point(x, y));
        }
        br.close();
        return set;
    }

    private TreeMap<Double, Double> loadToTreeMap(File file) throws Exception {
        TreeMap<Double, Double> map = new TreeMap<>();
        BufferedReader br = new BufferedReader(new FileReader(file));
        String line;
        br.readLine();
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;
            String[] parts = line.split("[,;\\t]");
            if (parts.length < 2) continue;
            double x = Double.parseDouble(parts[0].trim());
            double y = Double.parseDouble(parts[1].trim());
            map.put(x, y);
        }
        br.close();
        return map;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(FunctionApp::new);
    }

    static class Point implements Comparable<Point> {
        double x, y;
        Point(double x, double y) { this.x = x; this.y = y; }

        @Override
        public int compareTo(Point o) {
            return Double.compare(this.x, o.x);
        }
    }
}
