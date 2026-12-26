package com.sham.calc;

public class CalcEngine {

    public double compute(double a, double b, String op) {
        return switch (op) {
            case "+" -> a + b;
            case "-" -> a - b;
            case "*" -> a * b;
            case "/" -> {
                if (b == 0) {
                    throw new ArithmeticException("Cannot divide by zero");
                }
                yield a / b;
            }
            case "^" -> Math.pow(a, b);
            default -> b;
        };
    }

    public double computeSci(double val, String func, boolean degMode) {
        double angle = degMode ? Math.toRadians(val) : val;

        return switch (func) {
            case "sin" -> cleanZero(Math.sin(angle));
            case "cos" -> cleanZero(Math.cos(angle));
            case "tan" -> {
                if (Math.abs(Math.cos(angle)) < 1e-12) {
                    throw new ArithmeticException("Undefined");
                }
                yield cleanZero(Math.tan(angle));
            }
            case "log" -> {
                if (val <= 0) {
                    throw new ArithmeticException("Invalid log input");
                }
                yield Math.log10(val);
            }
            case "ln" -> {
                if (val <= 0) {
                    throw new ArithmeticException("Invalid ln input");
                }
                yield Math.log(val);
            }
            case "√" -> {
                if (val < 0) {
                    throw new ArithmeticException("Negative root");
                }
                yield Math.sqrt(val);
            }
            case "x²" -> val * val;
            case "1/x" -> {
                if (val == 0) {
                    throw new ArithmeticException("Cannot divide by zero");
                }
                yield 1.0 / val;
            }
            case "n!" -> factorial(val);
            case "|x|" -> Math.abs(val);
            case "10^x" -> Math.pow(10, val);
            default -> val;
        };
    }

    private double factorial(double val) {
        if (val < 0 || val != (long) val || val > 20) {
            throw new ArithmeticException("Invalid factorial");
        }
        long res = 1;
        for (int i = 2; i <= (long) val; i++) {
            res *= i;
        }
        return res;
    }

    private double cleanZero(double val) {
        return Math.abs(val) < 1e-12 ? 0.0 : val;
    }

    public String format(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new ArithmeticException("Math error");
        }
        if (value == (long) value) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }
}