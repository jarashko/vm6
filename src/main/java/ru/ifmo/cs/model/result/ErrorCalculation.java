package ru.ifmo.cs.model.result;

public class ErrorCalculation {
    
    public static double[] calculateErrors(double[] calculated, double[] exact) {
        if (calculated.length != exact.length) {
            throw new IllegalArgumentException("Массивы должны иметь одинаковую длину");
        }
        
        double[] errors = new double[calculated.length];
        for (int i = 0; i < calculated.length; i++) {
            errors[i] = Math.abs(calculated[i] - exact[i]);
        }
        return errors;
    }
    
    public static double maxError(double[] errors) {
        double max = 0;
        for (double error : errors) {
            if (error > max) max = error;
        }
        return max;
    }
}
