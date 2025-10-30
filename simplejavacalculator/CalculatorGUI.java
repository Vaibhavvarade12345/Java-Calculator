package simplejavacalculator;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class CalculatorGUI extends JFrame {
    private final JTextField display = new JTextField();
    private final Calculator logic = new Calculator();
    private boolean startNewNumber = true;

    public CalculatorGUI() {
        setTitle("Simple Java Calculator — Modern Dark UI");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(420, 560);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        initUI();
    }

    private void initUI() {
        // Dark theme colors
        Color bg = new Color(34, 34, 34);
        Color panel = new Color(45, 45, 45);
        Color btnBg = new Color(60, 63, 65);
        Color accent = new Color(220, 220, 220);
        Color opColor = new Color(255, 140, 0);

        getContentPane().setBackground(bg);

        display.setFont(new Font("Segoe UI", Font.PLAIN, 30));
        display.setHorizontalAlignment(SwingConstants.RIGHT);
        display.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        display.setBackground(panel);
        display.setForeground(accent);
        display.setEditable(false);
        display.setText("0");
        display.setPreferredSize(new Dimension(400, 80));
        add(display, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(6, 4, 8, 8));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        buttonPanel.setBackground(bg);

        String[] buttons = {
            "C", "±", "abs", "1/x",
            "sin", "cos", "tan", "x^y",
            "7", "8", "9", "÷",
            "4", "5", "6", "×",
            "1", "2", "3", "−",
            "0", ".", "%", "+"
        };

        for (String key : buttons) {
            JButton b = makeButton(key, btnBg, accent);
            if ("÷×−+".contains(key)) b.setForeground(opColor);
            buttonPanel.add(b);
            b.addActionListener(e -> onButtonPress(key));
        }

        // Add extra row with equals and some functions at bottom
        JPanel bottomPanel = new JPanel(new GridLayout(1, 3, 8, 8));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0,12,12,12));
        bottomPanel.setBackground(bg);

        JButton sqrtBtn = makeButton("√", btnBg, accent);
        JButton x2Btn = makeButton("x²", btnBg, accent);
        JButton logBtn = makeButton("log", btnBg, accent);
        JButton eqBtn = makeButton("=", opColor, Color.WHITE);

        sqrtBtn.addActionListener(e -> onMono("sqrt"));
        x2Btn.addActionListener(e -> onMono("sqr"));
        logBtn.addActionListener(e -> onMono("log"));
        eqBtn.addActionListener(e -> onEqual());

        // Place equals spanning right side
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(bg);
        eqBtn.setFont(new Font("Segoe UI", Font.BOLD, 26));
        eqBtn.setPreferredSize(new Dimension(100, 60));
        rightPanel.add(eqBtn, BorderLayout.CENTER);

        JPanel leftBottom = new JPanel(new GridLayout(3,1,8,8));
        leftBottom.setBackground(bg);
        leftBottom.add(sqrtBtn);
        leftBottom.add(x2Btn);
        leftBottom.add(logBtn);

        JPanel bottomWrap = new JPanel(new BorderLayout(8,8));
        bottomWrap.setBorder(BorderFactory.createEmptyBorder(0,12,12,12));
        bottomWrap.setBackground(bg);
        bottomWrap.add(leftBottom, BorderLayout.CENTER);
        bottomWrap.add(rightPanel, BorderLayout.EAST);

        add(buttonPanel, BorderLayout.CENTER);
        add(bottomWrap, BorderLayout.SOUTH);

        // Key bindings support
        addKeyBindings();
    }

    private JButton makeButton(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 18));
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        return b;
    }

    private void onButtonPress(String key) {
        try {
            switch (key) {
                case "C": clear(); break;
                case "±": toggleSign(); break;
                case "abs": applyMono(Calculator.MonoOperatorModes.abs); break;
                case "1/x": applyMono(Calculator.MonoOperatorModes.oneDividedBy); break;
                case "sin": applyMono(Calculator.MonoOperatorModes.sin); break;
                case "cos": applyMono(Calculator.MonoOperatorModes.cos); break;
                case "tan": applyMono(Calculator.MonoOperatorModes.tan); break;
                case "x^y": startBinary(Calculator.BiOperatorModes.xpowerofy); break;
                case "÷": startBinary(Calculator.BiOperatorModes.divide); break;
                case "×": startBinary(Calculator.BiOperatorModes.multiply); break;
                case "−": startBinary(Calculator.BiOperatorModes.minus); break;
                case "+": startBinary(Calculator.BiOperatorModes.add); break;
                case "%": applyPercent(); break;
                case ".": appendDot(); break;
                default:
                    // digits
                    if (key.matches("\\d")) appendDigit(key);
                    break;
            }
        } catch (Exception ex) {
            display.setText("Error");
            startNewNumber = true;
        }
    }

    private void onMono(String cmd) {
        try {
            double val = getDisplayValue();
            switch (cmd) {
                case "sqrt": applyMono(Calculator.MonoOperatorModes.squareRoot); break;
                case "sqr": applyMono(Calculator.MonoOperatorModes.square); break;
                case "log": applyMono(Calculator.MonoOperatorModes.log); break;
            }
        } catch (Exception ex) {
            display.setText("Error");
            startNewNumber = true;
        }
    }

    private void applyMono(Calculator.MonoOperatorModes mode) {
        double val = getDisplayValue();
        Double res = logic.calculateMono(mode, val);
        if (res.isNaN()) display.setText("Error");
        else display.setText(stripTrailingZeros(res));
        startNewNumber = true;
    }

    private void startBinary(Calculator.BiOperatorModes op) {
        double val = getDisplayValue();
        Double res = logic.calculateBi(op, val);
        if (!res.isNaN()) {
            display.setText(stripTrailingZeros(res));
        }
        startNewNumber = true;
    }

    private void onEqual() {
        double val = getDisplayValue();
        Double res = logic.calculateEqual(val);
        if (res.isNaN()) display.setText(stripTrailingZeros(val));
        else display.setText(stripTrailingZeros(res));
        startNewNumber = true;
    }

    private void applyPercent() {
        double val = getDisplayValue();
        Double res = logic.calculateMono(Calculator.MonoOperatorModes.rate, val);
        display.setText(stripTrailingZeros(res));
        startNewNumber = true;
    }

    private void appendDigit(String d) {
        if (startNewNumber) {
            display.setText(d);
            startNewNumber = false;
        } else {
            if (display.getText().equals("0")) display.setText(d);
            else display.setText(display.getText() + d);
        }
    }

    private void appendDot() {
        if (startNewNumber) {
            display.setText("0.");
            startNewNumber = false;
        } else if (!display.getText().contains(".")) {
            display.setText(display.getText() + ".");
        }
    }

    private void toggleSign() {
        double val = getDisplayValue();
        val = -val;
        display.setText(stripTrailingZeros(val));
    }

    private double getDisplayValue() {
        String t = display.getText();
        if (t.equals("Error")) return 0;
        return Double.parseDouble(t);
    }

    private void clear() {
        display.setText("0");
        logic.reset();
        startNewNumber = true;
    }

    private String stripTrailingZeros(Double v) {
        if (v.isNaN()) return "Error";
        if (v == Math.rint(v)) return String.format("%.0f", v);
        return v.toString();
    }

    private void addKeyBindings() {
        // Allow number keys and basic ops
        display.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (Character.isDigit(c)) appendDigit(String.valueOf(c));
                else if (c == '+') startBinary(Calculator.BiOperatorModes.add);
                else if (c == '-') startBinary(Calculator.BiOperatorModes.minus);
                else if (c == '*') startBinary(Calculator.BiOperatorModes.multiply);
                else if (c == '/') startBinary(Calculator.BiOperatorModes.divide);
                else if (c == '=') onEqual();
                else if (c == '.') appendDot();
            }
        });
    }
}
