package ru.ifmo.cs.model.ode.equations;

import ru.ifmo.cs.model.ode.ODE;

public class Equation3 implements ODE {
    @Override
    public double calculate(double x, double y) {
        return 2 * x;
    }

    @Override
    public double solve(double x, double initialX, double initialY) {
        return x * x - initialX * initialX + initialY;
    }

    @Override
    public String getName() {
        return "y' = 2*x";
    }

    @Override
    public String getFormula() {
        return "f(x,y) = 2*x";
    }
}