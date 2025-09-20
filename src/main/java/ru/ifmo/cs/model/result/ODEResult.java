package ru.ifmo.cs.model.result;

import ru.ifmo.cs.model.methods.ODESolver;

public class ODEResult {
    private final ODESolver solver;
    private final double[] xValues;
    private final double[] solution;
    private final double[] exactSolution;
    private final double[] errors;

    public ODEResult(ODESolver solver, double[] xValues, double[] solution,
                     double[] exactSolution, double[] errors) {
        this.solver = solver;
        this.xValues = xValues;
        this.solution = solution;
        this.exactSolution = exactSolution;
        this.errors = errors;
    }

    public ODESolver getSolver() {
        return solver;
    }

    public double[] getXValues() {
        return xValues;
    }

    public double[] getSolution() {
        return solution;
    }

    public double[] getExactSolution() {
        return exactSolution;
    }

    public double[] getErrors() {
        return errors;
    }
}