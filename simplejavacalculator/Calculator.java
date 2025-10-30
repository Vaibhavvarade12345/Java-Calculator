package simplejavacalculator;

import static java.lang.Double.NaN;
import static java.lang.Math.log10;
import static java.lang.Math.pow;

public class Calculator {

    public enum BiOperatorModes {
        normal, add, minus, multiply, divide, xpowerofy
    }

    public enum MonoOperatorModes {
        square, squareRoot, oneDividedBy, cos, sin, tan, log, rate, abs
    }

    private double num1, num2;
    private BiOperatorModes mode = BiOperatorModes.normal;

    private double calculateBiImpl() {
        switch (mode) {
            case normal:
                return num2;
            case add:
                return num1 + num2;
            case minus:
                return num1 - num2;
            case multiply:
                return num1 * num2;
            case divide:
                if (num2 == 0) return NaN;
                return num1 / num2;
            case xpowerofy:
                return pow(num1, num2);
            default:
                throw new Error("Unknown operation mode: " + mode);
        }
    }

    public Double calculateBi(BiOperatorModes newMode, Double num) {
        if (mode == BiOperatorModes.normal) {
            num2 = 0.0;
            num1 = num;
            mode = newMode;
            return NaN;
        } else {
            num2 = num;
            num1 = calculateBiImpl();
            mode = newMode;
            return num1;
        }
    }

    public Double calculateEqual(Double num) {
        return calculateBi(BiOperatorModes.normal, num);
    }

    public Double reset() {
        num2 = 0.0;
        num1 = 0.0;
        mode = BiOperatorModes.normal;
        return NaN;
    }

    public Double calculateMono(MonoOperatorModes newMode, Double num) {
        switch (newMode) {
            case square:
                return num * num;
            case squareRoot:
                if (num < 0) return NaN;
                return Math.sqrt(num);
            case oneDividedBy:
                if (num == 0) return NaN;
                return 1 / num;
            case cos:
                return Math.cos(Math.toRadians(num));
            case sin:
                return Math.sin(Math.toRadians(num));
            case tan:
                if (num % 180 == 0) return 0.0;
                if (num % 90 == 0 && num % 180 != 0) return NaN;
                return Math.tan(Math.toRadians(num));
            case log:
                if (num <= 0) return NaN;
                return log10(num);
            case rate:
                return num / 100;
            case abs:
                return Math.abs(num);
            default:
                throw new Error("Unknown mono operation mode: " + newMode);
        }
    }
}
