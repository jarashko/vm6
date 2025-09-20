package ru.ifmo.cs.model.methods;

import ru.ifmo.cs.model.ode.ODEFunction;

public class EulerMethod implements ODESolver {
    @Override
    public double[] solve(ODEFunction function, double x0, double y0, double h, int steps, double epsilon) {
        double[] y = new double[steps + 1];
        y[0] = y0;
        double x = x0;

        for (int i = 0; i < steps; i++) {
            y[i + 1] = y[i] + h * function.calculate(x, y[i]);
            x += h;
        }
        return y;
    }

    @Override
    public String getName() {
        return "Метод Эйлера";
    }
}