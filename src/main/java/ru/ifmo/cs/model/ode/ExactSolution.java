package ru.ifmo.cs.model.ode;

public interface ExactSolution {
    double solve(double x, double initialX, double initialY);
}
