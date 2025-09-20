package ru.ifmo.cs.view.components;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class PlotPanel extends JPanel {
    private Map<String, double[]> solutions;
    private double[] xValues;

    public void setData(double[] xValues, Map<String, double[]> solutions) {
        this.xValues = xValues;
        this.solutions = solutions;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
    }
}
