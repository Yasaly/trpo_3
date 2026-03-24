package calculator.model.memory;

public class TMemory<T extends MemoryValue<T>> {
    private final T defaultValue;
    private T fNumber;
    private TMemoryState fState;

    public TMemory(T defaultValue) {
        if (defaultValue == null) {
            throw new IllegalArgumentException("Значение по умолчанию не может быть null");
        }
        this.defaultValue = defaultValue.copy();
        this.fNumber = defaultValue.copy();
        this.fState = TMemoryState.OFF;
    }

    public void store(T e) {
        if (e == null) {
            throw new IllegalArgumentException("Сохраняемое значение не может быть null");
        }
        this.fNumber = e.copy();
        this.fState = TMemoryState.ON;
    }

    public T get() {
        return fNumber.copy();
    }

    public void add(T e) {
        if (e == null) {
            throw new IllegalArgumentException("Добавляемое значение не может быть null");
        }
        this.fNumber = this.fNumber.add(e);
        this.fState = TMemoryState.ON;
    }

    public void clear() {
        this.fNumber = defaultValue.copy();
        this.fState = TMemoryState.OFF;
    }

    public TMemoryState getState() {
        return fState;
    }

    public boolean isOn() {
        return fState == TMemoryState.ON;
    }

    public boolean isOff() {
        return fState == TMemoryState.OFF;
    }

    public String getStateString() {
        return isOn() ? "On" : "Off";
    }
}