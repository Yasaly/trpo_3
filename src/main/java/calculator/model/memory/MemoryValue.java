package calculator.model.memory;

public interface MemoryValue<T> {
    T copy();
    T add(T other);
}