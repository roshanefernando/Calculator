import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public final class CalculatorFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final int MAX_HISTORY = 20;
    private enum Kind { NUMBER, OPERATOR, UTILITY, EQUALS }
    private final CalculatorEngine engine = new CalculatorEngine();
    private final JTextField display = new JTextField("0");
    private final JLabel expressionLabel = new JLabel(" ");
    private final JTextArea historyArea = new JTextArea();
    private final RoundPanel screenPanel = new RoundPanel(22);
    private final RoundPanel historyPanel = new RoundPanel(16);
    private final JLabel title = new JLabel("24/ENG/043 24/ENG/035");
    private final JLabel subtitle = new JLabel("  CALCULATOR");
    private final List<KeyButton> buttons = new ArrayList<>();
    private final Deque<String> history = new ArrayDeque<>();
    private KeyButton themeButton;
    private boolean darkTheme;
    private Color background, panelColor, textColor, mutedColor;
    private Color numberColor, operatorColor, utilityColor, accentColor;
    public CalculatorFrame() {
        super("Nova Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(340, 620));
        setSize(380, 720);
        setLocationRelativeTo(null);
        buildInterface();
        applyTheme();
        installKeyboardBindings();
        updateView();
    }
    private void buildInterface() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBorder(new EmptyBorder(16, 16, 16, 16));
        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 11));
        JPanel brand = new JPanel(new BorderLayout());
        brand.setOpaque(false);
        brand.add(title, BorderLayout.WEST);
        brand.add(subtitle, BorderLayout.CENTER);
        themeButton = new KeyButton("Dark", Kind.UTILITY);
        themeButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        themeButton.setPreferredSize(new Dimension(64, 32));
        themeButton.setToolTipText("Switch light / dark theme");
        themeButton.addActionListener(e -> {
            darkTheme = !darkTheme;
            applyTheme();
        });
        heading.add(brand, BorderLayout.WEST);
        heading.add(themeButton, BorderLayout.EAST);
        expressionLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        expressionLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        display.setEditable(false);
        display.setFocusable(false);
        display.setOpaque(false);
        display.setBorder(null);
        display.setHorizontalAlignment(SwingConstants.RIGHT);
        display.setFont(new Font("SansSerif", Font.BOLD, 40));
        screenPanel.setLayout(new BorderLayout(0, 4));
        screenPanel.setBorder(new EmptyBorder(12, 16, 12, 16));
        screenPanel.setPreferredSize(new Dimension(100, 110));
        screenPanel.add(expressionLabel, BorderLayout.NORTH);
        screenPanel.add(display, BorderLayout.CENTER);
        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(heading, BorderLayout.NORTH);
        top.add(screenPanel, BorderLayout.CENTER);
        // Keypad
        JPanel keypad = new JPanel(new GridLayout(5, 4, 10, 10));
        keypad.setOpaque(false);
        String[][] keys = {
                {"C", "⌫", "%", "√"},
                {"7", "8", "9", "÷"},
                {"4", "5", "6", "×"},
                {"1", "2", "3", "−"},
                {"±", "0", ".", "+"}
        };
        for (String[] row : keys) {
            for (String key : row) keypad.add(createKey(key));
        }
        KeyButton equals = createKey("=");
        equals.setPreferredSize(new Dimension(100, 56));
        JPanel pad = new JPanel(new BorderLayout(0, 10));
        pad.setOpaque(false);
        pad.add(keypad, BorderLayout.CENTER);
        pad.add(equals, BorderLayout.SOUTH);
        // History
        historyArea.setEditable(false);
        historyArea.setFocusable(false);
        historyArea.setOpaque(false);
        historyArea.setFont(new Font("SansSerif", Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(historyArea);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setFocusable(false);
        historyPanel.setLayout(new BorderLayout());
        historyPanel.setBorder(new EmptyBorder(8, 12, 8, 12));
        historyPanel.setPreferredSize(new Dimension(100, 76));
        historyPanel.add(scroll, BorderLayout.CENTER);

        root.add(top, BorderLayout.NORTH);
        root.add(pad, BorderLayout.CENTER);
        root.add(historyPanel, BorderLayout.SOUTH);
        setContentPane(root);
    }
    private KeyButton createKey(String key) {
        KeyButton button = new KeyButton(key, kindOf(key));
        button.setFont(new Font("SansSerif", Font.BOLD, 20));
        button.addActionListener(e -> handleKey(key));
        return button;
    }
    private Kind kindOf(String key) {
        if (key.equals("=")) return Kind.EQUALS;
        if ("÷×−+".contains(key)) return Kind.OPERATOR;
        if ("C⌫%√±".contains(key)) return Kind.UTILITY;
        return Kind.NUMBER;
    }
    private void applyTheme() {
        if (darkTheme) {
            background = new Color(18, 24, 38);
            panelColor = new Color(11, 17, 29);
            textColor = new Color(236, 242, 250);
            mutedColor = new Color(160, 177, 201);
            numberColor = new Color(39, 51, 72);
            operatorColor = new Color(52, 78, 122);
            utilityColor = new Color(58, 68, 88);
            accentColor = new Color(36, 126, 230);
        } else {
            background = new Color(240, 244, 250);
            panelColor = Color.WHITE;
            textColor = new Color(30, 42, 60);
            mutedColor = new Color(105, 120, 140);
            numberColor = Color.WHITE;
            operatorColor = new Color(214, 229, 250);
            utilityColor = new Color(226, 232, 242);
            accentColor = new Color(35, 112, 220);
        }
        getContentPane().setBackground(background);
        screenPanel.setFill(panelColor);
        historyPanel.setFill(panelColor);
        title.setForeground(accentColor);
        subtitle.setForeground(mutedColor);
        expressionLabel.setForeground(mutedColor);
        display.setForeground(textColor);
        historyArea.setForeground(mutedColor);
        themeButton.setText(darkTheme ? "Light" : "Dark");
        for (KeyButton b : buttons) b.refreshColors();
        themeButton.refreshColors();
        repaint();
    }
    private void handleKey(String key) {
        if (key.length() == 1 && Character.isDigit(key.charAt(0))) engine.inputDigit(key.charAt(0));
        else if (key.equals(".")) engine.inputDecimalPoint();
        else if ("+−×÷".contains(key)) engine.chooseOperator(key);
        else if (key.equals("=")) engine.calculate();
        else if (key.equals("C")) engine.clear();
        else if (key.equals("⌫")) engine.backspace();
        else if (key.equals("±")) engine.toggleSign();
        else if (key.equals("%")) engine.percent();
        else if (key.equals("√")) engine.squareRoot();
        updateView();
    }
    private void updateView() {
        String text = engine.getDisplay();
        display.setText(text);
        int size = engine.hasError() ? 20 : text.length() <= 10 ? 40 : text.length() <= 13 ? 32
                : text.length() <= 17 ? 26 : 20;
        display.setFont(display.getFont().deriveFont((float) size));
        display.setForeground(engine.hasError() ? new Color(220, 70, 70) : textColor);
        String expression = engine.getExpression();
        expressionLabel.setText(expression.isEmpty() ? " " : expression);

        String finished = engine.takeHistory();
        if (finished != null) {
            history.addFirst(finished);
            while (history.size() > MAX_HISTORY) history.removeLast();
        }
        historyArea.setText(history.isEmpty() ? "No calculations yet" : String.join("\n", history));
        historyArea.setCaretPosition(0);
    }
    private void installKeyboardBindings() {
        for (char c = '0'; c <= '9'; c++) bindChar(c, String.valueOf(c));
        bindChar('.', "."); bindChar(',', ".");
        bindChar('+', "+"); bindChar('-', "−");
        bindChar('*', "×"); bindChar('x', "×"); bindChar('X', "×");
        bindChar('/', "÷"); bindChar('=', "=");
        bindChar('%', "%");
        bindChar('r', "√"); bindChar('R', "√");
        bindChar('c', "C"); bindChar('C', "C");
        bindChar('n', "±"); bindChar('N', "±");
        bindCode(KeyEvent.VK_ENTER, "=");
        bindCode(KeyEvent.VK_BACK_SPACE, "⌫");
        bindCode(KeyEvent.VK_DELETE, "C");
        bindCode(KeyEvent.VK_ESCAPE, "C");
    }
    private void bindChar(char ch, String action) {
        bind(KeyStroke.getKeyStroke(Character.valueOf(ch)), "char-" + (int) ch, action);
    }
    private void bindCode(int code, String action) {
        bind(KeyStroke.getKeyStroke(code, 0), "code-" + code, action);
    }
    private void bind(KeyStroke stroke, String name, String action) {
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(stroke, name);
        getRootPane().getActionMap().put(name, new AbstractAction() {
            private static final long serialVersionUID = 1L;
            @Override
            public void actionPerformed(ActionEvent event) {
                handleKey(action);
            }
        });
    }
    /** Rounded button with hover and pressed states. */
    private final class KeyButton extends JButton {
        private static final long serialVersionUID = 1L;
        private final Kind kind;
        private Color base = Color.GRAY;
        private boolean hover;
        KeyButton(String text, Kind kind) {
            super(text);
            this.kind = kind;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setFocusable(false); // keeps Enter/Space from re-clicking a button
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override
                public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
            if (kind != Kind.UTILITY || !text.equals("Dark")) buttons.add(this);
        }
        void refreshColors() {
            switch (kind) {
                case NUMBER -> base = numberColor;
                case OPERATOR -> base = operatorColor;
                case UTILITY -> base = utilityColor;
                case EQUALS -> base = accentColor;
            }
            repaint();
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Color fill = base;
            if (getModel().isPressed()) fill = blend(base, Color.BLACK, 0.18f);
            else if (hover) fill = darkTheme ? blend(base, Color.WHITE, 0.12f) : blend(base, Color.BLACK, 0.06f);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
            g2.setColor(kind == Kind.EQUALS ? Color.WHITE
                    : kind == Kind.OPERATOR && !darkTheme ? accentColor : textColor);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(getText())) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(getText(), x, y);
            g2.dispose();
        }
    }
    /** Panel with a rounded background. */
    private static final class RoundPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private final int arc;
        private Color fill = Color.WHITE;
        RoundPanel(int arc) {
            this.arc = arc;
            setOpaque(false);
        }
        void setFill(Color color) {
            fill = color;
            repaint();
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
            g2.dispose();
        }
    }
    private static Color blend(Color a, Color b, float ratio) {
        float inv = 1f - ratio;
        return new Color(Math.round(a.getRed() * inv + b.getRed() * ratio),
                Math.round(a.getGreen() * inv + b.getGreen() * ratio),
                Math.round(a.getBlue() * inv + b.getBlue() * ratio));
    }
}
