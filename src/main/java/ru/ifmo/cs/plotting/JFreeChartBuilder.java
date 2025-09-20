package ru.ifmo.cs.plotting;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.XYPlot;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import ru.ifmo.cs.model.result.ODEResult;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class JFreeChartBuilder {

    public static ChartPanel createSolutionChart(List<ODEResult> results,
                                                 String[] methodNames,
                                                 ODEResult exactResult) {

        System.out.println("=== СОЗДАНИЕ ГРАФИКА РЕШЕНИЙ ===");
        System.out.println("Количество результатов: " + results.size());
        System.out.println("Названия методов: " + java.util.Arrays.toString(methodNames));

        XYSeriesCollection dataset = new XYSeriesCollection();

        XYSeries exactSeries = new XYSeries("Точное решение");
        double[] exactX = exactResult.getXValues();
        double[] exactY = exactResult.getExactSolution();
        
        System.out.println("Точное решение - количество точек: " + exactX.length);
        int exactPointsAdded = 0;
        for (int i = 0; i < exactX.length; i++) {
            if (Double.isFinite(exactY[i])) {
                exactSeries.add(exactX[i], exactY[i]);
                exactPointsAdded++;
            }
        }
        System.out.println("Точное решение - добавлено точек: " + exactPointsAdded);
        dataset.addSeries(exactSeries);

        for (int i = 0; i < results.size(); i++) {
            ODEResult result = results.get(i);
            XYSeries series = new XYSeries(methodNames[i]);
            double[] xValues = result.getXValues();
            double[] yValues = result.getSolution();
            
            System.out.println("Метод " + methodNames[i] + " - количество точек: " + xValues.length);
            int pointsAdded = 0;
            for (int j = 0; j < xValues.length; j++) {
                if (Double.isFinite(yValues[j])) {
                    series.add(xValues[j], yValues[j]);
                    pointsAdded++;
                }
            }
            System.out.println("Метод " + methodNames[i] + " - добавлено точек: " + pointsAdded);
            dataset.addSeries(series);
        }

        System.out.println("Общее количество серий в датасете: " + dataset.getSeriesCount());
        for (int i = 0; i < dataset.getSeriesCount(); i++) {
            System.out.println("Серия " + i + ": " + dataset.getSeries(i).getKey() + " (точек: " + dataset.getSeries(i).getItemCount() + ")");
        }

        JFreeChart chart = ChartFactory.createXYLineChart(
                "Решение ОДУ", "x", "y", dataset
        );

        chart.setBackgroundPaint(Color.WHITE);

        XYPlot plot = chart.getXYPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setDomainGridlinePaint(Color.LIGHT_GRAY);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
        plot.setDomainGridlinesVisible(true);
        plot.setRangeGridlinesVisible(true);

        plot.getRenderer().setSeriesPaint(0, Color.BLACK);

        Color[] colors = {Color.RED, Color.BLUE, Color.GREEN, Color.ORANGE, Color.MAGENTA};
        for (int i = 1; i <= results.size(); i++) {
            if (i - 1 < colors.length) {
                plot.getRenderer().setSeriesPaint(i, colors[i - 1]);
                System.out.println("Установлен цвет " + colors[i - 1] + " для серии " + i + " (" + methodNames[i-1] + ")");
            }
        }

        for (int i = 0; i <= results.size(); i++) {
            plot.getRenderer().setSeriesStroke(i, new BasicStroke(2.0f));
            System.out.println("Установлена толщина линии для серии " + i);
        }
        
        System.out.println("Тип рендерера: " + plot.getRenderer().getClass().getSimpleName());

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(800, 600));
        chartPanel.setMouseWheelEnabled(true);
        chartPanel.setDomainZoomable(true);
        chartPanel.setRangeZoomable(true);

        return chartPanel;
    }

    public static ChartPanel createErrorChart(List<ODEResult> results, String[] methodNames) {
        System.out.println("=== СОЗДАНИЕ ГРАФИКА ПОГРЕШНОСТЕЙ ===");
        System.out.println("Количество результатов: " + results.size());
        
        XYSeriesCollection dataset = new XYSeriesCollection();

        for (int i = 0; i < results.size(); i++) {
            ODEResult result = results.get(i);
            XYSeries series = new XYSeries(methodNames[i]);
            double[] xValues = result.getXValues();
            double[] errors = result.getErrors();
            
            System.out.println("Погрешности " + methodNames[i] + " - количество точек: " + xValues.length);
            int pointsAdded = 0;
            for (int j = 0; j < xValues.length; j++) {
                if (Double.isFinite(errors[j])) {
                    series.add(xValues[j], errors[j]);
                    pointsAdded++;
                }
            }
            System.out.println("Погрешности " + methodNames[i] + " - добавлено точек: " + pointsAdded);
            dataset.addSeries(series);
        }

        JFreeChart chart = ChartFactory.createXYLineChart(
                "Погрешности методов", "x", "Погрешность", dataset
        );

        chart.setBackgroundPaint(Color.WHITE);

        XYPlot plot = chart.getXYPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setDomainGridlinePaint(Color.LIGHT_GRAY);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
        plot.setDomainGridlinesVisible(true);
        plot.setRangeGridlinesVisible(true);

        Color[] colors = {Color.RED, Color.BLUE, Color.GREEN, Color.ORANGE, Color.MAGENTA};
        for (int i = 0; i < results.size(); i++) {
            if (i < colors.length) {
                plot.getRenderer().setSeriesPaint(i, colors[i]);
            }
        }

        for (int i = 0; i < results.size(); i++) {
            plot.getRenderer().setSeriesStroke(i, new BasicStroke(2.0f));
        }

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(800, 600));
        chartPanel.setMouseWheelEnabled(true);
        chartPanel.setDomainZoomable(true);
        chartPanel.setRangeZoomable(true);

        return chartPanel;
    }

    public static JPanel createCombinedChart(List<ODEResult> results,
                                             String[] methodNames,
                                             ODEResult exactResult) {
        JPanel panel = new JPanel(new BorderLayout());
        
        JTabbedPane tabbedPane = new JTabbedPane();
        
        ChartPanel solutionChart = createSolutionChart(results, methodNames, exactResult);
        tabbedPane.addTab("Решения", solutionChart);
        
        ChartPanel errorChart = createErrorChart(results, methodNames);
        tabbedPane.addTab("Погрешности", errorChart);
        
        panel.add(tabbedPane, BorderLayout.CENTER);
        return panel;
    }
}