package ru.ifmo.cs.model.methods;

public class SolverFactory {
    public enum SolverType {
        EULER,
        RUNGE_KUTTA,
        MILNE
    }

    public static ODESolver createSolver(SolverType type) {
        switch (type) {
            case EULER: return new EulerMethod();
            case RUNGE_KUTTA: return new RungeKuttaMethod();
            case MILNE: return new MilneMethod();
            default: throw new IllegalArgumentException("Unknown solver type");
        }
    }
}
