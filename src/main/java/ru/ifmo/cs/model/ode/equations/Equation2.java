package ru.ifmo.cs.model.ode.equations;

import ru.ifmo.cs.model.ode.ODE;

public class Equation2 implements ODE {
    @Override
    public double calculate(double x, double y) {
        return x * y;
    }

    @Override
    public double solve(double x, double initialX, double initialY) {
        return initialY * Math.exp((x * x - initialX * initialX) / 2);
    }

    @Override
    public String getName() {
        return "y' = x * y";
    }

    @Override
    public String getFormula() {
        return "f(x,y) = x * y";
    }
}