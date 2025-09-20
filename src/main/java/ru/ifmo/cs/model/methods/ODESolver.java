package ru.ifmo.cs.model.methods;

import ru.ifmo.cs.model.ode.ODEFunction;

public interface ODESolver {
    double[] solve(ODEFunction function, double x0, double y0, double h, int steps, double epsilon);
    String getName();
}