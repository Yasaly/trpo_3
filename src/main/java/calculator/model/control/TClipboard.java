package calculator.model.control;

public class TClipboard {
    private String value = "";

    public String copyFrom(String source) {
        value = source == null ? "" : source;
        return value;
    }

    public String pasteTo() {
        return value;
    }

    public void clear() {
        value = "";
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value == null ? "" : value;
    }
}