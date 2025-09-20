package ru.ifmo.cs.model.ode.equations;

import ru.ifmo.cs.model.ode.ODE;

public class Equation1 implements ODE {
    @Override
    public double calculate(double x, double y) {
        return x + y;
    }

    @Override
    public double solve(double x, double initialX, double initialY) {
        return -x - 1 + (initialY + initialX + 1) * Math.exp(x - initialX);
    }

    @Override
    public String getName() {
        return "y' = x + y";
    }

    @Override
    public String getFormula() {
        return "f(x,y) = x + y";
    }
}
