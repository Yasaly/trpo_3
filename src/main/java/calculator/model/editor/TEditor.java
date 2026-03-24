package calculator.model.editor;

public class TEditor {
    public static final String DIVIDER = ",";
    public static final String ZERO = "0";

    public static final int CMD_TOGGLE_SIGN = -1;
    public static final int CMD_ADD_DIVIDER = -2;
    public static final int CMD_ADD_ZERO = -3;
    public static final int CMD_BACKSPACE = -4;
    public static final int CMD_CLEAR = -5;

    private String text;
    private final boolean integerMode;

    public TEditor() {
        this(false);
    }

    public TEditor(boolean integerMode) {
        this.integerMode = integerMode;
        this.text = ZERO;
    }

    public boolean isZero() {
        return ZERO.equals(text) || ("-" + ZERO).equals(text);
    }

    public String addSign() {
        if (text.startsWith("-")) {
            text = text.substring(1);
            if (text.isEmpty()) {
                text = ZERO;
            }
        } else {
            if (!isZero()) {
                text = "-" + text;
            }
        }
        normalize();
        return text;
    }

    public String addDigit(int digit) {
        if (digit < 1 || digit > 15) {
            throw new IllegalArgumentException("Допустимы цифры 1..15, ноль добавляется отдельно");
        }

        char ch = toDigitChar(digit);

        if (isZero()) {
            text = text.startsWith("-") ? "-" + ch : String.valueOf(ch);
        } else {
            text += ch;
        }

        normalize();
        return text;
    }

    public String addZero() {
        if (isZero()) {
            return text;
        }

        text += "0";
        normalize();
        return text;
    }

    public String addDivider() {
        if (integerMode) {
            return text;
        }

        if (!text.contains(DIVIDER)) {
            text += DIVIDER;
        }

        normalize();
        return text;
    }

    public String backspace() {
        if (text.length() <= 1 || "-".equals(text)) {
            text = ZERO;
            return text;
        }

        text = text.substring(0, text.length() - 1);

        if (text.isEmpty() || "-".equals(text) || "-0".equals(text) || text.equals(DIVIDER) || text.equals("-" + DIVIDER)) {
            text = ZERO;
        }

        normalize();
        return text;
    }

    public String clear() {
        text = ZERO;
        return text;
    }

    public String edit(int command) {
        if (command >= 1 && command <= 15) {
            return addDigit(command);
        }

        return switch (command) {
            case CMD_TOGGLE_SIGN -> addSign();
            case CMD_ADD_DIVIDER -> addDivider();
            case CMD_ADD_ZERO -> addZero();
            case CMD_BACKSPACE -> backspace();
            case CMD_CLEAR -> clear();
            default -> throw new IllegalArgumentException("Неизвестная команда редактора: " + command);
        };
    }

    public String getText() {
        return text;
    }

    public void setText(String value) {
        if (value == null || value.isBlank()) {
            text = ZERO;
        } else {
            text = value.trim().toUpperCase().replace('.', ',');
        }
        normalize();
    }

    private void normalize() {
        text = text.toUpperCase().replace('.', ',');

        if (text.isEmpty() || "-".equals(text)) {
            text = ZERO;
            return;
        }

        if (text.startsWith("-")) {
            text = "-" + normalizeUnsigned(text.substring(1));
            if ("-0".equals(text)) {
                text = ZERO;
            }
        } else {
            text = normalizeUnsigned(text);
        }
    }

    private String normalizeUnsigned(String value) {
        if (value.isEmpty()) {
            return ZERO;
        }

        String result = value;

        if (!integerMode) {
            int firstDivider = result.indexOf(DIVIDER);
            if (firstDivider != -1) {
                String left = result.substring(0, firstDivider);
                String right = result.substring(firstDivider + 1).replace(DIVIDER, "");
                result = left + DIVIDER + right;
            }
        } else {
            result = result.replace(DIVIDER, "");
        }

        if (result.startsWith(DIVIDER)) {
            result = ZERO + result;
        }

        if (result.contains(DIVIDER)) {
            String[] parts = result.split(",", -1);
            String intPart = stripLeadingZeros(parts[0]);
            String fracPart = parts.length > 1 ? parts[1] : "";
            result = intPart + DIVIDER + fracPart;
        } else {
            result = stripLeadingZeros(result);
        }

        if (result.isEmpty()) {
            result = ZERO;
        }

        return result;
    }

    private String stripLeadingZeros(String s) {
        int i = 0;
        while (i < s.length() - 1 && s.charAt(i) == '0') {
            i++;
        }
        return s.substring(i);
    }

    private char toDigitChar(int digit) {
        if (digit >= 0 && digit <= 9) {
            return (char) ('0' + digit);
        }
        return (char) ('A' + digit - 10);
    }
}