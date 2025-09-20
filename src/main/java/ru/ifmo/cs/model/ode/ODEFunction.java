package ru.ifmo.cs.model.ode;

@FunctionalInterface
public interface ODEFunction {
    double calculate(double x, double y);
}
