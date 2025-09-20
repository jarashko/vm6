package ru.ifmo.cs.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import ru.ifmo.cs.model.ode.ODE;
import ru.ifmo.cs.model.ode.equations.Equation1;
import ru.ifmo.cs.model.ode.equations.Equation2;
import ru.ifmo.cs.model.ode.equations.Equation3;
import ru.ifmo.cs.model.result.ODEResult;
import ru.ifmo.cs.service.CalculationService;
import ru.ifmo.cs.plotting.JFreeChartBuilder;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class MainController {

    @FXML private ComboBox<String> equationCombo;
    @FXML private TextField x0Field;
    @FXML private TextField y0Field;
    @FXML private TextField xnField;
    @FXML private TextField hField;
    @FXML private TextField epsField;
    @FXML private TableView<ResultRow> resultTable;
    @FXML private LineChart<Number, Number> chart;
    @FXML private TabPane tabPane;
    @FXML private Button plotButton;
    @FXML private Button jfreeChartButton;

    private final CalculationService calculationService = new CalculationService();

    @FXML
    public void initialize() {
        equationCombo.getItems().addAll(
                "y' = x + y",
                "y' = x * y",
                "y' = 2*x"
        );
        equationCombo.getSelectionModel().selectFirst();

        configureTableColumns();
        
        chart.setAnimated(false);
        chart.setCreateSymbols(false);
        chart.setLegendVisible(true);
        chart.setTitle("Решение обыкновенных дифференциальных уравнений");
        
        chart.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        
        NumberAxis xAxis = (NumberAxis) chart.getXAxis();
        NumberAxis yAxis = (NumberAxis) chart.getYAxis();
        xAxis.setLabel("X");
        yAxis.setLabel("Y");
    }

    private void configureTableColumns() {
        TableColumn<ResultRow, Double> xCol = new TableColumn<>("x");
        xCol.setCellValueFactory(new PropertyValueFactory<>("x"));

        TableColumn<ResultRow, Double> exactCol = new TableColumn<>("Точное");
        exactCol.setCellValueFactory(new PropertyValueFactory<>("exact"));

        resultTable.getColumns().addAll(
                xCol, exactCol,
                createColumn("Эйлер", "euler"),
                createColumn("Погр. Эйлера", "eulerError"),
                createColumn("Рунге-Кутта", "rungeKutta"),
                createColumn("Погр. Р-К", "rungeKuttaError"),
                createColumn("Милн", "milne"),
                createColumn("Погр. Милна", "milneError")
        );
    }

    private TableColumn<ResultRow, Double> createColumn(String title, String property) {
        TableColumn<ResultRow, Double> col = new TableColumn<>(title);
        col.setCellValueFactory(new PropertyValueFactory<>(property));
        col.setPrefWidth(100);
        return col;
    }

    @FXML
    private void handleCalculate() {
        try {
            ODE equation = getSelectedEquation();

            double x0 = Double.parseDouble(x0Field.getText());
            double y0 = Double.parseDouble(y0Field.getText());
            double xn = Double.parseDouble(xnField.getText());
            double h = Double.parseDouble(hField.getText());
            double eps = Double.parseDouble(epsField.getText());

            List<ODEResult> results = calculationService.calculateAll(equation, x0, y0, xn, h, eps);

            updateResultTable(results);
            updateChart(results);

        } catch (Exception e) {
            showError("Ошибка", e.getMessage());
        }
    }

    @FXML
    private void handlePlot() {
        try {
            System.out.println("=== НАЧАЛО ПОСТРОЕНИЯ PYTHON ГРАФИКА ===");
            
            ODE equation = getSelectedEquation();

            double x0 = Double.parseDouble(x0Field.getText());
            double y0 = Double.parseDouble(y0Field.getText());
            double xn = Double.parseDouble(xnField.getText());
            double h = Double.parseDouble(hField.getText());
            double eps = Double.parseDouble(epsField.getText());

            System.out.println("Параметры: x0=" + x0 + ", y0=" + y0 + ", xn=" + xn + ", h=" + h);

            createPythonPlotScript(equation, x0, y0, xn, h, eps);
            
            runPythonScript();

        } catch (Exception e) {
            System.err.println("Ошибка при построении Python графика: " + e.getMessage());
            e.printStackTrace();
            showError("Ошибка", e.getMessage());
        }
    }

    @FXML
    private void handleJFreeChart() {
        try {
            System.out.println("=== НАЧАЛО ПОСТРОЕНИЯ JFREECHART ГРАФИКА ===");
            
            ODE equation = getSelectedEquation();

            double x0 = Double.parseDouble(x0Field.getText());
            double y0 = Double.parseDouble(y0Field.getText());
            double xn = Double.parseDouble(xnField.getText());
            double h = Double.parseDouble(hField.getText());
            double eps = Double.parseDouble(epsField.getText());

            System.out.println("Параметры: x0=" + x0 + ", y0=" + y0 + ", xn=" + xn + ", h=" + h);

            List<ODEResult> results = calculationService.calculateAll(equation, x0, y0, xn, h, eps);
            
            String[] methodNames = new String[results.size()];
            for (int i = 0; i < results.size(); i++) {
                methodNames[i] = results.get(i).getSolver().getName();
            }
            
            ODEResult exactResult = results.get(0);
            
            showJFreeChart(results, methodNames, exactResult);

        } catch (Exception e) {
            System.err.println("Ошибка при построении JFreeChart графика: " + e.getMessage());
            e.printStackTrace();
            showError("Ошибка", e.getMessage());
        }
    }

    private ODE getSelectedEquation() {
        int index = equationCombo.getSelectionModel().getSelectedIndex();
        switch (index) {
            case 0: return new Equation1();
            case 1: return new Equation2();
            case 2: return new Equation3();
            default: throw new IllegalArgumentException("Неизвестное уравнение");
        }
    }

    private void updateResultTable(List<ODEResult> results) {
        resultTable.getItems().clear();

        if (results.isEmpty()) return;

        double[] xValues = results.get(0).getXValues();
        double[] exactSolution = results.get(0).getExactSolution();

        double[] eulerSolution = null;
        double[] eulerErrors = null;
        double[] rungeKuttaSolution = null;
        double[] rungeKuttaErrors = null;
        double[] milneSolution = null;
        double[] milneErrors = null;

        for (ODEResult result : results) {
            switch (result.getSolver().getName()) {
                case "Метод Эйлера":
                    eulerSolution = result.getSolution();
                    eulerErrors = result.getErrors();
                    break;
                case "Метод Рунге-Кутта":
                    rungeKuttaSolution = result.getSolution();
                    rungeKuttaErrors = result.getErrors();
                    break;
                case "Метод Милна":
                    milneSolution = result.getSolution();
                    milneErrors = result.getErrors();
                    break;
            }
        }

        for (int i = 0; i < xValues.length; i++) {
            ResultRow row = new ResultRow();
            row.setX(xValues[i]);
            row.setExact(exactSolution[i]);

            if (eulerSolution != null) {
                row.setEuler(eulerSolution[i]);
                row.setEulerError(eulerErrors[i]);
            }

            if (rungeKuttaSolution != null) {
                row.setRungeKutta(rungeKuttaSolution[i]);
                row.setRungeKuttaError(rungeKuttaErrors[i]);
            }

            if (milneSolution != null) {
                row.setMilne(milneSolution[i]);
                row.setMilneError(milneErrors[i]);
            }

            resultTable.getItems().add(row);
        }
    }

    private void updateChart(List<ODEResult> results) {
        if (results.isEmpty()) return;

        Platform.runLater(() -> {
            updateJFreeChart(results);
        });
    }

    private void updateJFreeChart(List<ODEResult> results) {
        if (results.isEmpty()) return;

        String[] methodNames = new String[results.size()];
        for (int i = 0; i < results.size(); i++) {
            methodNames[i] = results.get(i).getSolver().getName();
        }
        
        ODEResult exactResult = results.get(0);
        
        showJFreeChart(results, methodNames, exactResult);
    }
    
    private void applyChartStyles() {
        chart.getStylesheets().clear();
        chart.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        
        chart.setLegendVisible(true);
        chart.setAnimated(false);
        chart.setCreateSymbols(false);
        
        NumberAxis xAxis = (NumberAxis) chart.getXAxis();
        NumberAxis yAxis = (NumberAxis) chart.getYAxis();
        
        xAxis.setTickMarkVisible(true);
        yAxis.setTickMarkVisible(true);
        xAxis.setMinorTickVisible(true);
        yAxis.setMinorTickVisible(true);
    }

    private void showJFreeChart(List<ODEResult> results, String[] methodNames, ODEResult exactResult) {
        javax.swing.JFrame chartFrame = new javax.swing.JFrame("Графики решений ОДУ");
        chartFrame.setDefaultCloseOperation(javax.swing.JFrame.DISPOSE_ON_CLOSE);
        
        javax.swing.JPanel chartPanel = JFreeChartBuilder.createCombinedChart(results, methodNames, exactResult);
        
        chartFrame.add(chartPanel);
        chartFrame.pack();
        chartFrame.setLocationRelativeTo(null);
        chartFrame.setVisible(true);
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class ResultRow {
        private double x;
        private double exact;
        private double euler;
        private double eulerError;
        private double rungeKutta;
        private double rungeKuttaError;
        private double milne;
        private double milneError;

        public double getX() { return x; }
        public void setX(double x) { this.x = x; }

        public double getExact() { return exact; }
        public void setExact(double exact) { this.exact = exact; }

        public double getEuler() { return euler; }
        public void setEuler(double euler) { this.euler = euler; }

        public double getEulerError() { return eulerError; }
        public void setEulerError(double eulerError) { this.eulerError = eulerError; }

        public double getRungeKutta() { return rungeKutta; }
        public void setRungeKutta(double rungeKutta) { this.rungeKutta = rungeKutta; }

        public double getRungeKuttaError() { return rungeKuttaError; }
        public void setRungeKuttaError(double rungeKuttaError) { this.rungeKuttaError = rungeKuttaError; }

        public double getMilne() { return milne; }
        public void setMilne(double milne) { this.milne = milne; }

        public double getMilneError() { return milneError; }
        public void setMilneError(double milneError) { this.milneError = milneError; }
    }

    private void createPythonPlotScript(ODE equation, double x0, double y0, double xn, double h, double eps) {
        try {
            System.out.println("Создание Python скрипта...");
            
            List<ODEResult> results = calculationService.calculateAll(equation, x0, y0, xn, h, eps);
            
            String equationName = getEquationName(equation);
            String equationFunc = getEquationFunction(equation);
            String exactSolution = getExactSolution(equation);
            
            System.out.println("Уравнение: " + equationName);
            System.out.println("Функция: " + equationFunc);
            
            String pythonScript = String.format("""
                #!/usr/bin/env python3
                import numpy as np
                import matplotlib.pyplot as plt
                
                # Параметры
                x0 = %s
                y0 = %s
                xn = %s
                h = %s
                steps = int((xn - x0) / h)
                
                # Функция уравнения
                f = lambda x, y: %s
                
                # Метод Эйлера
                def euler_method(f, x0, y0, h, steps):
                    y = np.zeros(steps + 1)
                    x = np.zeros(steps + 1)
                    y[0] = y0
                    x[0] = x0
                    for i in range(steps):
                        x[i + 1] = x[i] + h
                        y[i + 1] = y[i] + h * f(x[i], y[i])
                    return x, y
                
                # Метод Рунге-Кутта
                def runge_kutta_method(f, x0, y0, h, steps):
                    y = np.zeros(steps + 1)
                    x = np.zeros(steps + 1)
                    y[0] = y0
                    x[0] = x0
                    for i in range(steps):
                        x[i + 1] = x[i] + h
                        k1 = h * f(x[i], y[i])
                        k2 = h * f(x[i] + h/2, y[i] + k1/2)
                        k3 = h * f(x[i] + h/2, y[i] + k2/2)
                        k4 = h * f(x[i] + h, y[i] + k3)
                        y[i + 1] = y[i] + (k1 + 2*k2 + 2*k3 + k4) / 6
                    return x, y
                
                # Точное решение
                def exact_solution(x):
                    return %s
                
                # Создание графика
                plt.figure(figsize=(10, 6))
                
                # Построение точного решения
                x_exact = np.linspace(x0, xn, 1000)
                y_exact = exact_solution(x_exact)
                plt.plot(x_exact, y_exact, 'r-', linewidth=3, label='Точное решение')
                
                # Численные методы
                x_euler, y_euler = euler_method(f, x0, y0, h, steps)
                plt.plot(x_euler, y_euler, 'b-o', linewidth=2, label='Метод Эйлера', markersize=3)
                
                x_rk, y_rk = runge_kutta_method(f, x0, y0, h, steps)
                plt.plot(x_rk, y_rk, 'g-o', linewidth=2, label='Метод Рунге-Кутта', markersize=3)
                
                # Настройка графика
                plt.xlabel('X', fontsize=12)
                plt.ylabel('Y', fontsize=12)
                plt.title('Решение ОДУ: %s', fontsize=14, fontweight='bold')
                plt.grid(True, alpha=0.3)
                plt.legend()
                
                # Показать график
                plt.show()
                
                print("График построен!")
                """, 
                String.format("%.6f", x0).replace(',', '.'),
                String.format("%.6f", y0).replace(',', '.'),
                String.format("%.6f", xn).replace(',', '.'),
                String.format("%.6f", h).replace(',', '.'),
                equationFunc, exactSolution, equationName);
            
            try (FileWriter writer = new FileWriter("temp_plot.py")) {
                writer.write(pythonScript);
                System.out.println("Python скрипт записан в temp_plot.py");
            }
            
        } catch (IOException e) {
            System.err.println("Ошибка записи Python скрипта: " + e.getMessage());
            showError("Ошибка", "Не удалось создать Python скрипт: " + e.getMessage());
        }
    }
    
    private void runPythonScript() {
        try {
            System.out.println("Запуск Python скрипта...");
            ProcessBuilder pb = new ProcessBuilder("python3", "temp_plot.py");
            pb.directory(new java.io.File("."));
            Process process = pb.start();
            
            System.out.println("Python процесс запущен с PID: " + process.pid());
            
            new Thread(() -> {
                try {
                    int exitCode = process.waitFor();
                    System.out.println("Python процесс завершен с кодом: " + exitCode);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.err.println("Python процесс прерван: " + e.getMessage());
                }
            }).start();
            
        } catch (IOException e) {
            System.err.println("Ошибка запуска Python скрипта: " + e.getMessage());
            showError("Ошибка", "Не удалось запустить Python скрипт: " + e.getMessage());
        }
    }
    
    private String getEquationName(ODE equation) {
        if (equation instanceof Equation1) return "y' = x + y";
        if (equation instanceof Equation2) return "y' = x * y";
        if (equation instanceof Equation3) return "y' = 2*x";
        return "Неизвестное уравнение";
    }
    
    private String getEquationFunction(ODE equation) {
        if (equation instanceof Equation1) return "x + y";
        if (equation instanceof Equation2) return "x * y";
        if (equation instanceof Equation3) return "2 * x";
        return "0";
    }
    
    private String getExactSolution(ODE equation) {
        if (equation instanceof Equation1) return "(y0 + x0 + 1) * np.exp(x - x0) - x - 1";
        if (equation instanceof Equation2) return "y0 * np.exp((x**2 - x0**2) / 2)";
        if (equation instanceof Equation3) return "y0 + x**2 - x0**2";
        return "0";
    }
}