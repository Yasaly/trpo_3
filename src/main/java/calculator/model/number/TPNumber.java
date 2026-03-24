package calculator.model.number;

import calculator.model.processor.ProcessorValue;

public class TPNumber implements ProcessorValue<TPNumber> {
    private static final double EPS = 1e-12;

    private double n;
    private int b;
    private int c;

    public TPNumber(double a, int base, int precision) {
        validateBase(base);
        validatePrecision(precision);
        this.n = a;
        this.b = base;
        this.c = precision;
    }

    public TPNumber(String a, String base, String precision) {
        int parsedBase;
        int parsedPrecision;

        try {
            parsedBase = Integer.parseInt(base);
            parsedPrecision = Integer.parseInt(precision);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Основание и точность должны быть целыми числами");
        }

        validateBase(parsedBase);
        validatePrecision(parsedPrecision);

        this.b = parsedBase;
        this.c = parsedPrecision;
        this.n = parsePNumber(a, this.b);
    }

    public TPNumber(String a, int base, int precision) {
        validateBase(base);
        validatePrecision(precision);
        this.b = base;
        this.c = precision;
        this.n = parsePNumber(a, this.b);
    }

    @Override
    public TPNumber copy() {
        return new TPNumber(this.n, this.b, this.c);
    }

    @Override
    public TPNumber add(TPNumber d) {
        validateCompatible(d);
        return new TPNumber(this.n + d.n, this.b, this.c);
    }

    @Override
    public TPNumber sub(TPNumber d) {
        validateCompatible(d);
        return new TPNumber(this.n - d.n, this.b, this.c);
    }

    @Override
    public TPNumber mul(TPNumber d) {
        validateCompatible(d);
        return new TPNumber(this.n * d.n, this.b, this.c);
    }

    @Override
    public TPNumber div(TPNumber d) {
        validateCompatible(d);
        if (Math.abs(d.n) < EPS) {
            throw new ArithmeticException("Деление на ноль");
        }
        return new TPNumber(this.n / d.n, this.b, this.c);
    }

    @Override
    public TPNumber rev() {
        if (Math.abs(this.n) < EPS) {
            throw new ArithmeticException("Нельзя обратить ноль");
        }
        return new TPNumber(1.0 / this.n, this.b, this.c);
    }

    @Override
    public TPNumber sqr() {
        return new TPNumber(this.n * this.n, this.b, this.c);
    }

    public double getNumber() {
        return n;
    }

    public String getPString() {
        return convertToPString(n, b, c);
    }

    public int getBaseNumber() {
        return b;
    }

    public String getBaseString() {
        return Integer.toString(b);
    }

    public int getPrecisionNumber() {
        return c;
    }

    public String getPrecisionString() {
        return Integer.toString(c);
    }

    public void setBaseNumber(int newBase) {
        validateBase(newBase);
        this.b = newBase;
    }

    public void setBaseString(String bs) {
        try {
            setBaseNumber(Integer.parseInt(bs));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректное основание");
        }
    }

    public void setPrecisionNumber(int newPrecision) {
        validatePrecision(newPrecision);
        this.c = newPrecision;
    }

    public void setPrecisionString(String cs) {
        try {
            setPrecisionNumber(Integer.parseInt(cs));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректная точность");
        }
    }

    private void validateBase(int base) {
        if (base < 2 || base > 16) {
            throw new IllegalArgumentException("Основание должно быть в диапазоне [2..16]");
        }
    }

    private void validatePrecision(int precision) {
        if (precision < 0) {
            throw new IllegalArgumentException("Точность должна быть >= 0");
        }
    }

    private void validateCompatible(TPNumber other) {
        if (this.b != other.b || this.c != other.c) {
            throw new IllegalArgumentException("Основание и точность должны совпадать");
        }
    }

    private static int charToDigit(char ch) {
        ch = Character.toUpperCase(ch);
        if (ch >= '0' && ch <= '9') return ch - '0';
        if (ch >= 'A' && ch <= 'F') return 10 + (ch - 'A');
        throw new IllegalArgumentException("Недопустимый символ: " + ch);
    }

    private static char digitToChar(int digit) {
        if (digit >= 0 && digit <= 9) return (char) ('0' + digit);
        if (digit >= 10 && digit <= 15) return (char) ('A' + digit - 10);
        throw new IllegalArgumentException("Недопустимая цифра: " + digit);
    }

    private static double parsePNumber(String source, int base) {
        if (source == null || source.isBlank()) {
            throw new IllegalArgumentException("Пустая строка числа");
        }

        String s = source.trim().replace(',', '.');

        boolean negative = false;
        int pos = 0;

        if (s.charAt(pos) == '-') {
            negative = true;
            pos++;
        } else if (s.charAt(pos) == '+') {
            pos++;
        }

        if (pos >= s.length()) {
            throw new IllegalArgumentException("Некорректная запись числа");
        }

        int dotPos = s.indexOf('.', pos);
        String intPart = (dotPos == -1) ? s.substring(pos) : s.substring(pos, dotPos);
        String fracPart = (dotPos == -1) ? "" : s.substring(dotPos + 1);

        if (intPart.isEmpty()) {
            intPart = "0";
        }

        double result = 0.0;

        for (char ch : intPart.toCharArray()) {
            int digit = charToDigit(ch);
            if (digit >= base) {
                throw new IllegalArgumentException("Цифра " + ch + " недопустима для основания " + base);
            }
            result = result * base + digit;
        }

        double factor = 1.0 / base;
        for (char ch : fracPart.toCharArray()) {
            int digit = charToDigit(ch);
            if (digit >= base) {
                throw new IllegalArgumentException("Цифра " + ch + " недопустима для основания " + base);
            }
            result += digit * factor;
            factor /= base;
        }

        return negative ? -result : result;
    }

    private static String convertToPString(double value, int base, int precision) {
        if (Math.abs(value) < EPS) {
            if (precision == 0) return "0";
            return "0," + "0".repeat(precision);
        }

        boolean negative = value < 0;
        if (negative) {
            value = -value;
        }

        long intPart = (long) Math.floor(value + EPS);
        double fracPart = value - intPart;

        String intString;
        if (intPart == 0) {
            intString = "0";
        } else {
            StringBuilder sb = new StringBuilder();
            while (intPart > 0) {
                int digit = (int) (intPart % base);
                sb.append(digitToChar(digit));
                intPart /= base;
            }
            intString = sb.reverse().toString();
        }

        StringBuilder fracString = new StringBuilder();
        for (int i = 0; i < precision; i++) {
            fracPart *= base;
            int digit = (int) Math.floor(fracPart + EPS);
            if (digit >= base) digit = base - 1;
            fracString.append(digitToChar(digit));
            fracPart -= digit;
        }

        String result = intString;
        if (precision > 0) {
            result += "," + fracString;
        }

        return negative ? "-" + result : result;
    }

    @Override
    public String toString() {
        return getPString();
    }
}