package ru.ifmo.cs.model.ode;

public interface ODE extends ODEFunction, ExactSolution {
    String getName();
    String getFormula();
}
