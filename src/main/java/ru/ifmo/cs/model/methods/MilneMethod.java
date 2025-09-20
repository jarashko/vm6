package ru.ifmo.cs.model.methods;

import ru.ifmo.cs.model.ode.ODEFunction;

public class MilneMethod implements ODESolver {
    @Override
    public double[] solve(ODEFunction function, double x0, double y0, double h, int steps, double epsilon) {
        double[] y = new double[steps + 1];
        y[0] = y0;

        if (steps < 4) {
            RungeKuttaMethod rungeKutta = new RungeKuttaMethod();
            return rungeKutta.solve(function, x0, y0, h, steps, epsilon);
        }

        RungeKuttaMethod rungeKutta = new RungeKuttaMethod();
        double[] initialValues = rungeKutta.solve(function, x0, y0, h, 3, epsilon);

        System.arraycopy(initialValues, 0, y, 0, 4);

        for (int i = 4; i <= steps; i++) {
            double x = x0 + i * h;

            double yPred = y[i - 4] +
                    4 * h / 3 * (2 * function.calculate(x0 + (i - 3) * h, y[i - 3]) -
                            function.calculate(x0 + (i - 2) * h, y[i - 2]) +
                            2 * function.calculate(x0 + (i - 1) * h, y[i - 1]));

            double yCorr = y[i - 2] +
                    h / 3 * (function.calculate(x0 + (i - 2) * h, y[i - 2]) +
                            4 * function.calculate(x0 + (i - 1) * h, y[i - 1]) +
                            function.calculate(x, yPred));

            double prevCorr;
            int iterations = 0;
            do {
                prevCorr = yCorr;
                yCorr = y[i - 2] +
                        h / 3 * (function.calculate(x0 + (i - 2) * h, y[i - 2]) +
                                4 * function.calculate(x0 + (i - 1) * h, y[i - 1]) +
                                function.calculate(x, prevCorr));
                iterations++;
            } while (Math.abs(yCorr - prevCorr) > epsilon && iterations < 100);

            y[i] = yCorr;
        }

        return y;
    }

    @Override
    public String getName() {
        return "Метод Милна";
    }
}