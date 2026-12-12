import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public final class CalculatorEngine {
    private static final MathContext MC = new MathContext(16, RoundingMode.HALF_UP);
    private static final MathContext SHORT = new MathContext(10, RoundingMode.HALF_UP);
    private static final int MAX_DIGITS = 15;
    private BigDecimal accumulator = BigDecimal.ZERO;
    private String operator;
    private String entry = "0";
    private String expression = "";
    private String errorMessage;
    private String lastHistory;
    private boolean replaceOnDigit = true; 
    private boolean hasOperand = true;    
    public void clear() {
        accumulator = BigDecimal.ZERO;
        operator = null;
        entry = "0";
        expression = "";
        errorMessage = null;
        replaceOnDigit = true;
        hasOperand = true;
    }
    public void inputDigit(char digit) {
        if (digit < '0' || digit > '9') return;
        if (hasError()) clear();
        startEntry();
        if (entry.equals("0")) entry = String.valueOf(digit);
        else if (entry.equals("-0")) entry = "-" + digit;
        else if (digitCount() < MAX_DIGITS) entry += digit;
    }
    public void inputDecimalPoint() {
        if (hasError()) clear();
        startEntry();
        if (!entry.contains(".")) entry += ".";
    }
    public void chooseOperator(String op) {
        if (hasError()) return;
        if (operator != null && !hasOperand) { // just swap the operator
            operator = op;
            expression = format(accumulator) + " " + op;
            return;
        }
        BigDecimal value = current();
        if (operator != null) {
            BigDecimal result = apply(accumulator, operator, value);
            if (result == null) return;
            accumulator = result;
        } else {
            accumulator = value;
        }
        operator = op;
        entry = format(accumulator);
        expression = entry + " " + op;
        replaceOnDigit = true;
        hasOperand = false;
    }
    public void calculate() {
        if (hasError() || operator == null) return;
        BigDecimal value = current();
        BigDecimal result = apply(accumulator, operator, value);
        if (result == null) return;
        String full = expression + " " + format(value);
        lastHistory = full + " = " + format(result);
        expression = full + " =";
        accumulator = result;
        entry = format(result);
        operator = null;
        replaceOnDigit = true;
        hasOperand = true;
    }
    public void backspace() {
        if (hasError()) {
            clear();
            return;
        }
        if (replaceOnDigit) return; // results cannot be edited
        entry = entry.substring(0, entry.length() - 1);
        if (entry.isEmpty() || entry.equals("-")) entry = "0";
    }
    public void toggleSign() {
        if (hasError() || entry.equals("0")) return;
        entry = entry.startsWith("-") ? entry.substring(1) : "-" + entry;
        hasOperand = true;
    }
    public void squareRoot() {
        if (hasError()) return;
        BigDecimal value = current();
        if (value.signum() < 0) {
            fail("Invalid input");
            return;
        }
        if (operator == null) expression = "√(" + format(value) + ")";
        setResult(value.sqrt(MC));
    }
    public void percent() {
        if (hasError()) return;
        BigDecimal value = current();
        BigDecimal hundred = BigDecimal.valueOf(100);
        BigDecimal result;
        if (operator != null && (operator.equals("+") || operator.equals("−"))) {
            result = accumulator.multiply(value, MC).divide(hundred, MC); // percent of the first number
        } else {
            result = value.divide(hundred, MC);
        }
        setResult(result);
    }
    public String getDisplay() {
        return hasError() ? errorMessage : group(entry);
    }
    public String getExpression() {
        return expression;
    }
    public boolean hasError() {
        return errorMessage != null;
    }
    public String takeHistory() {
        String item = lastHistory;
        lastHistory = null;
        return item;
    }
    private void startEntry() {
        if (!replaceOnDigit) return;
        entry = "0";
        replaceOnDigit = false;
        hasOperand = true;
        if (operator == null) expression = "";
    }
    private void setResult(BigDecimal value) {
        entry = format(value);
        replaceOnDigit = true;
        hasOperand = true;
    }
    private BigDecimal current() {
        String text = entry.endsWith(".") ? entry.substring(0, entry.length() - 1) : entry;
        return new BigDecimal(text);
    }
    private int digitCount() {
        int count = 0;
        for (char c : entry.toCharArray()) if (Character.isDigit(c)) count++;
        return count;
    }
    private BigDecimal apply(BigDecimal left, String op, BigDecimal right) {
        try {
            switch (op) {
                case "+": return left.add(right, MC);
                case "−": return left.subtract(right, MC);
                case "×": return left.multiply(right, MC);
                case "÷":
                    if (right.signum() == 0) return fail("Cannot divide by zero");
                    return left.divide(right, MC);
                default: return fail("Invalid input");
            }
        } catch (ArithmeticException ex) {
            return fail("Math error");
        }
    }
    private BigDecimal fail(String message) {
        errorMessage = message;
        expression = "";
        operator = null;
        accumulator = BigDecimal.ZERO;
        replaceOnDigit = true;
        return null;
    }
    private String format(BigDecimal value) {
        if (value.signum() == 0) return "0";
        BigDecimal n = value.stripTrailingZeros();
        String plain = n.toPlainString();
        if (plain.length() > 20) {
            plain = n.round(SHORT).stripTrailingZeros().toString();
        }
        return plain;
    }

    private String group(String text) {
        if (text.contains("E")) return text;
        String sign = text.startsWith("-") ? "-" : "";
        String body = sign.isEmpty() ? text : text.substring(1);
        int dot = body.indexOf('.');
        String whole = dot < 0 ? body : body.substring(0, dot);
        String rest = dot < 0 ? "" : body.substring(dot);
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < whole.length(); i++) {
            if (i > 0 && (whole.length() - i) % 3 == 0) out.append(',');
            out.append(whole.charAt(i));
        }
        return sign + out + rest;
    }
}
