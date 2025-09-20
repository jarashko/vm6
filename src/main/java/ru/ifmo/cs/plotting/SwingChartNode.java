package ru.ifmo.cs.plotting;

import javafx.embed.swing.SwingNode;
import org.jfree.chart.ChartPanel;
import ru.ifmo.cs.model.result.ODEResult;

import java.util.List;

public class SwingChartNode extends SwingNode {
    
    public void setChart(ChartPanel chartPanel) {
        setContent(chartPanel);
    }
    
    public static SwingChartNode createSolutionChart(List<ODEResult> results, 
                                                    String[] methodNames, 
                                                    ODEResult exactResult) {
        SwingChartNode node = new SwingChartNode();
        ChartPanel chartPanel = JFreeChartBuilder.createSolutionChart(results, methodNames, exactResult);
        node.setChart(chartPanel);
        return node;
    }
    
    public static SwingChartNode createErrorChart(List<ODEResult> results, String[] methodNames) {
        SwingChartNode node = new SwingChartNode();
        ChartPanel chartPanel = JFreeChartBuilder.createErrorChart(results, methodNames);
        node.setChart(chartPanel);
        return node;
    }
}


