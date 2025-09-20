package ru.ifmo.cs.model.methods;

import ru.ifmo.cs.model.ode.ODEFunction;

public class RungeKuttaMethod implements ODESolver {
    @Override
    public double[] solve(ODEFunction function, double x0, double y0, double h, int steps, double epsilon) {
        double[] y = new double[steps + 1];
        y[0] = y0;
        double x = x0;

        for (int i = 0; i < steps; i++) {
            double k1 = h * function.calculate(x, y[i]);
            double k2 = h * function.calculate(x + h / 2, y[i] + k1 / 2);
            double k3 = h * function.calculate(x + h / 2, y[i] + k2 / 2);
            double k4 = h * function.calculate(x + h, y[i] + k3);

            y[i + 1] = y[i] + (k1 + 2 * k2 + 2 * k3 + k4) / 6;
            x += h;
        }
        
        return y;
    }

    @Override
    public String getName() {
        return "Метод Рунге-Кутта";
    }
}