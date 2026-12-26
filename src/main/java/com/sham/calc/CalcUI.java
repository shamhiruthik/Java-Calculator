package com.sham.calc;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.KeyboardFocusManager;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class CalcUI extends JFrame {

    // Dark theme colors
    private static final Color DARK_BG = new Color(30, 30, 30);
    private static final Color DARK_TEXT = Color.WHITE;
    private static final Color DARK_EXPR = new Color(170, 170, 170);
    private static final Color DARK_NUM = new Color(58, 58, 58);
    private static final Color DARK_TOP = new Color(92, 92, 92);
    private static final Color DARK_SCI = new Color(46, 46, 54);

    // Light theme colors
    private static final Color LIGHT_BG = new Color(242, 242, 245);
    private static final Color LIGHT_TEXT = new Color(25, 25, 25);
    private static final Color LIGHT_EXPR = new Color(110, 110, 115);
    private static final Color LIGHT_NUM = Color.WHITE;
    private static final Color LIGHT_TOP = new Color(216, 216, 222);
    private static final Color LIGHT_SCI = new Color(228, 230, 238);

    // Shared operator accent
    private static final Color BTN_OP = new Color(235, 145, 30);

    private JPanel topPanel;
    private JPanel modeBar;
    private JPanel leftControls;
    private JPanel centerPanel;
    private JPanel sciPanel;
    private JPanel stdPanel;
    private JLabel watermarkLabel;
    private JLabel exprLabel;
    private JTextField screen;
    private JButton modeBtn;
    private JButton themeBtn;
    private JButton degBtn;

    private final List<JButton> numBtns = new ArrayList<>();
    private final List<JButton> topBtns = new ArrayList<>();
    private final List<JButton> opBtns = new ArrayList<>();
    private final List<JButton> sciBtns = new ArrayList<>();

    private final CalcEngine engine = new CalcEngine();

    private double firstNum = 0;
    private String operator = "";
    private boolean startNew = true;
    private boolean isSciMode = false;
    private boolean degMode = true;
    private boolean darkMode = true;

    public CalcUI() {
        setTitle("Calculator");
        setSize(340, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout(8, 8));

        initTopArea();
        initCenterButtons();
        initKeys();
        applyTheme();

        setVisible(true);
    }

    private void initTopArea() {
        topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 4, 12));

        modeBar = new JPanel(new BorderLayout());

        leftControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));

        modeBtn = createBarButton("Scientific");
        modeBtn.addActionListener(e -> toggleSciMode());

        themeBtn = createBarButton("Light");
        themeBtn.addActionListener(e -> toggleTheme());

        leftControls.add(modeBtn);
        leftControls.add(themeBtn);

        watermarkLabel = new JLabel("Made by Sham Hiruthik");
        watermarkLabel.setFont(new Font("SansSerif", Font.ITALIC, 11));
        watermarkLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        modeBar.add(leftControls, BorderLayout.WEST);
        modeBar.add(watermarkLabel, BorderLayout.EAST);

        exprLabel = new JLabel(" ");
        exprLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        exprLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        exprLabel.setBorder(BorderFactory.createEmptyBorder(8, 4, 2, 4));

        screen = new JTextField("0");
        screen.setFont(new Font("SansSerif", Font.BOLD, 34));
        screen.setHorizontalAlignment(JTextField.RIGHT);
        screen.setEditable(false);
        screen.setFocusable(false);
        screen.setBorder(BorderFactory.createEmptyBorder(4, 4, 10, 4));

        topPanel.add(modeBar, BorderLayout.NORTH);
        topPanel.add(exprLabel, BorderLayout.CENTER);
        topPanel.add(screen, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
    }

    private JButton createBarButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusable(false);
        return btn;
    }

    private void initCenterButtons() {
        centerPanel = new JPanel(new BorderLayout(8, 8));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        sciPanel = buildSciPanel();
        sciPanel.setVisible(false);

        stdPanel = buildStdPanel();

        centerPanel.add(sciPanel, BorderLayout.WEST);
        centerPanel.add(stdPanel, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel buildSciPanel() {
        JPanel panel = new JPanel(new GridLayout(5, 3, 8, 8));

        String[] sciLabels = {
            "sin", "cos", "tan",
            "log", "ln", "√",
            "x²", "x^y", "1/x",
            "n!", "π", "e",
            "DEG", "|x|", "10^x"
        };

        Font sciFont = new Font("SansSerif", Font.BOLD, 15);

        for (String text : sciLabels) {
            JButton btn = new JButton(text);
            btn.setFont(sciFont);
            btn.setOpaque(true);
            btn.setBorderPainted(false);
            btn.setFocusable(false);

            if (text.equals("DEG")) {
                degBtn = btn;
            }

            btn.addActionListener(e -> onSciClick(text));
            sciBtns.add(btn);
            panel.add(btn);
        }

        return panel;
    }

    private JPanel buildStdPanel() {
        JPanel panel = new JPanel(new GridLayout(5, 4, 8, 8));

        String[] labels = {
            "C", "DEL", "%", "/",
            "7", "8", "9", "*",
            "4", "5", "6", "-",
            "1", "2", "3", "+",
            "+/-", "0", ".", "="
        };

        Font btnFont = new Font("SansSerif", Font.BOLD, 18);

        for (String text : labels) {
            JButton btn = new JButton(text);
            btn.setFont(btnFont);
            btn.setOpaque(true);
            btn.setBorderPainted(false);
            btn.setFocusable(false);

            if (text.equals("/") || text.equals("*") || text.equals("-")
                    || text.equals("+") || text.equals("=")) {
                opBtns.add(btn);
            } else if (text.equals("C") || text.equals("DEL") || text.equals("%")) {
                topBtns.add(btn);
            } else {
                numBtns.add(btn);
            }

            btn.addActionListener(e -> onButtonClick(text));
            panel.add(btn);
        }

        return panel;
    }

    private void toggleTheme() {
        darkMode = !darkMode;
        applyTheme();
    }

    private void applyTheme() {
        Color bg = darkMode ? DARK_BG : LIGHT_BG;
        Color text = darkMode ? DARK_TEXT : LIGHT_TEXT;
        Color exprColor = darkMode ? DARK_EXPR : LIGHT_EXPR;
        Color numColor = darkMode ? DARK_NUM : LIGHT_NUM;
        Color topColor = darkMode ? DARK_TOP : LIGHT_TOP;
        Color sciColor = darkMode ? DARK_SCI : LIGHT_SCI;

        getContentPane().setBackground(bg);
        topPanel.setBackground(bg);
        modeBar.setBackground(bg);
        leftControls.setBackground(bg);
        centerPanel.setBackground(bg);
        sciPanel.setBackground(bg);
        stdPanel.setBackground(bg);

        exprLabel.setForeground(exprColor);
        watermarkLabel.setForeground(exprColor);
        screen.setBackground(bg);
        screen.setForeground(text);

        modeBtn.setBackground(topColor);
        modeBtn.setForeground(text);
        themeBtn.setBackground(topColor);
        themeBtn.setForeground(text);
        themeBtn.setText(darkMode ? "Light" : "Dark");

        for (JButton btn : numBtns) {
            btn.setBackground(numColor);
            btn.setForeground(text);
        }
        for (JButton btn : topBtns) {
            btn.setBackground(topColor);
            btn.setForeground(text);
        }
        for (JButton btn : sciBtns) {
            btn.setBackground(sciColor);
            btn.setForeground(text);
        }
        for (JButton btn : opBtns) {
            btn.setBackground(BTN_OP);
            btn.setForeground(Color.WHITE);
        }

        repaint();
    }

    private void toggleSciMode() {
        isSciMode = !isSciMode;
        sciPanel.setVisible(isSciMode);
        modeBtn.setText(isSciMode ? "Standard" : "Scientific");
        setSize(isSciMode ? 540 : 340, 520);
        revalidate();
        repaint();
    }

    private void initKeys() {
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(e -> {
            if (e.getID() == KeyEvent.KEY_PRESSED) {
                int code = e.getKeyCode();
                if (code == KeyEvent.VK_ENTER) {
                    onButtonClick("=");
                    return true;
                } else if (code == KeyEvent.VK_BACK_SPACE) {
                    onButtonClick("DEL");
                    return true;
                } else if (code == KeyEvent.VK_ESCAPE) {
                    onButtonClick("C");
                    return true;
                }
            } else if (e.getID() == KeyEvent.KEY_TYPED) {
                char ch = e.getKeyChar();
                if ((ch >= '0' && ch <= '9') || ch == '.' || ch == '+'
                        || ch == '-' || ch == '*' || ch == '/' || ch == '%' || ch == '^') {
                    onButtonClick(String.valueOf(ch));
                    return true;
                } else if (ch == '=') {
                    onButtonClick("=");
                    return true;
                } else if (ch == 'c' || ch == 'C') {
                    onButtonClick("C");
                    return true;
                }
            }
            return false;
        });
    }

    private void onSciClick(String key) {
        if (key.equals("DEG")) {
            degMode = !degMode;
            degBtn.setText(degMode ? "DEG" : "RAD");
            return;
        }

        if (screen.getText().equals("Error")) {
            reset();
        }

        if (key.equals("π")) {
            screen.setText(engine.format(Math.PI));
            startNew = true;
            return;
        }

        if (key.equals("e")) {
            screen.setText(engine.format(Math.E));
            startNew = true;
            return;
        }

        if (key.equals("x^y")) {
            handleOperator("^");
            return;
        }

        double val = Double.parseDouble(screen.getText());
        exprLabel.setText(key + "(" + engine.format(val) + ")");
        try {
            double result = engine.computeSci(val, key, degMode);
            screen.setText(engine.format(result));
        } catch (ArithmeticException ex) {
            screen.setText("Error");
            exprLabel.setText(" ");
            firstNum = 0;
            operator = "";
        }
        startNew = true;
    }

    private void onButtonClick(String key) {
        if (screen.getText().equals("Error") && !key.equals("C")) {
            reset();
        }

        if (key.matches("[0-9]")) {
            handleDigit(key);
        } else if (key.equals(".")) {
            handleDecimal();
        } else if (key.equals("C")) {
            reset();
        } else if (key.equals("DEL")) {
            handleDelete();
        } else if (key.equals("+/-")) {
            handleSign();
        } else if (key.equals("%")) {
            handlePercent();
        } else if (key.equals("=")) {
            handleEquals();
        } else {
            handleOperator(key);
        }
    }

    private void handleDigit(String digit) {
        if (startNew || screen.getText().equals("0")) {
            if (operator.isEmpty()) {
                exprLabel.setText(" ");
            }
            screen.setText(digit);
            startNew = false;
        } else {
            screen.setText(screen.getText() + digit);
        }
    }

    private void handleDecimal() {
        if (startNew) {
            if (operator.isEmpty()) {
                exprLabel.setText(" ");
            }
            screen.setText("0.");
            startNew = false;
        } else if (!screen.getText().contains(".")) {
            screen.setText(screen.getText() + ".");
        }
    }

    private void handleOperator(String op) {
        if (!operator.isEmpty() && !startNew) {
            handleEquals();
            if (screen.getText().equals("Error")) {
                return;
            }
        }
        firstNum = Double.parseDouble(screen.getText());
        operator = op;
        exprLabel.setText(engine.format(firstNum) + " " + operator);
        startNew = true;
    }

    private void handleEquals() {
        if (operator.isEmpty()) {
            return;
        }

        double secondNum = Double.parseDouble(screen.getText());
        String fullExpr = engine.format(firstNum) + " " + operator + " " + engine.format(secondNum) + " =";

        try {
            double result = engine.compute(firstNum, secondNum, operator);
            screen.setText(engine.format(result));
            exprLabel.setText(fullExpr);
            firstNum = result;
        } catch (ArithmeticException ex) {
            screen.setText("Error");
            exprLabel.setText(" ");
            firstNum = 0;
        }
        operator = "";
        startNew = true;
    }

    private void handleDelete() {
        String current = screen.getText();
        if (startNew || current.length() <= 1 || (current.length() == 2 && current.startsWith("-"))) {
            screen.setText("0");
            startNew = true;
        } else {
            screen.setText(current.substring(0, current.length() - 1));
        }
    }

    private void handleSign() {
        double value = Double.parseDouble(screen.getText());
        if (value != 0) {
            screen.setText(engine.format(-value));
        }
    }

    private void handlePercent() {
        double value = Double.parseDouble(screen.getText());
        screen.setText(engine.format(value / 100.0));
        startNew = true;
    }

    private void reset() {
        screen.setText("0");
        exprLabel.setText(" ");
        firstNum = 0;
        operator = "";
        startNew = true;
    }
}