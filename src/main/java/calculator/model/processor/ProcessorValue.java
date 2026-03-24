package calculator.model.processor;

import calculator.model.memory.MemoryValue;

public interface ProcessorValue<T> extends MemoryValue<T> {
    T sub(T other);
    T mul(T other);
    T div(T other);
    T rev();
    T sqr();
}