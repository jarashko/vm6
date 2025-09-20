package ru.ifmo.cs.service;

import ru.ifmo.cs.model.ode.ODE;
import ru.ifmo.cs.model.methods.ODESolver;
import ru.ifmo.cs.model.methods.SolverFactory;
import ru.ifmo.cs.model.result.ODEResult;
import ru.ifmo.cs.model.result.ErrorCalculation;

import java.util.ArrayList;
import java.util.List;

public class CalculationService {

    public List<ODEResult> calculateAll(ODE equation, double x0, double y0,
                                        double xn, double h, double epsilon) {

        validateParameters(x0, xn, h, epsilon);

        int steps = (int) Math.ceil((xn - x0) / h);
        double adjustedH = (xn - x0) / steps;

        double[] xValues = generateXValues(x0, adjustedH, steps);
        double[] exactSolution = calculateExactSolution(equation, xValues, x0, y0);

        List<ODEResult> results = new ArrayList<>();

        for (SolverFactory.SolverType type : SolverFactory.SolverType.values()) {
            try {
                ODESolver solver = SolverFactory.createSolver(type);
                double[] solution = solver.solve(equation, x0, y0, adjustedH, steps, epsilon);

                if (solution.length != steps + 1) {
                    System.err.println("Метод " + type + " вернул решение неправильной длины: " +
                            solution.length + " вместо " + (steps + 1));
                    continue;
                }

                double[] errors = ErrorCalculation.calculateErrors(solution, exactSolution);
                ODEResult result = new ODEResult(solver, xValues, solution, exactSolution, errors);
                results.add(result);
            } catch (Exception e) {
                System.err.println("Ошибка при расчете методом " + type + ": " + e.getMessage());
                e.printStackTrace();
            }
        }

        return results;
    }

    private double[] generateXValues(double x0, double h, int steps) {
        double[] xValues = new double[steps + 1];
        for (int i = 0; i <= steps; i++) {
            xValues[i] = x0 + i * h;
        }
        return xValues;
    }

    private double[] calculateExactSolution(ODE equation, double[] xValues, double x0, double y0) {
        double[] exact = new double[xValues.length];
        for (int i = 0; i < xValues.length; i++) {
            exact[i] = equation.solve(xValues[i], x0, y0);
        }
        return exact;
    }

    private void validateParameters(double x0, double xn, double h, double epsilon) {
        if (x0 >= xn) throw new IllegalArgumentException("x0 должно быть меньше xn");
        if (h <= 0) throw new IllegalArgumentException("Шаг h должен быть положительным");
        if (epsilon <= 0) throw new IllegalArgumentException("Точность ε должна быть положительной");
    }
}