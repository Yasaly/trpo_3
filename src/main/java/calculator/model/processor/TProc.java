package calculator.model.processor;

public class TProc<T extends ProcessorValue<T>> {
    private final T defaultValue;

    private T lopRes;
    private T rop;
    private TOperation operation;

    public TProc(T defaultValue) {
        if (defaultValue == null) {
            throw new IllegalArgumentException("Значение по умолчанию не может быть null");
        }
        this.defaultValue = defaultValue.copy();
        resetProcessor();
    }

    public void resetProcessor() {
        this.lopRes = defaultValue.copy();
        this.rop = defaultValue.copy();
        this.operation = TOperation.NONE;
    }

    public void resetOperation() {
        this.operation = TOperation.NONE;
    }

    public void executeOperation() {
        switch (operation) {
            case NONE -> {
                // ничего не делаем
            }
            case ADD -> lopRes = lopRes.add(rop);
            case SUB -> lopRes = lopRes.sub(rop);
            case MUL -> lopRes = lopRes.mul(rop);
            case DIV -> lopRes = lopRes.div(rop);
        }
    }

    public void executeFunction(TFunction func) {
        if (func == null) {
            throw new IllegalArgumentException("Функция не может быть null");
        }

        switch (func) {
            case REV -> rop = rop.rev();
            case SQR -> rop = rop.sqr();
        }
    }

    public T readLeftOperand() {
        return lopRes.copy();
    }

    public void writeLeftOperand(T operand) {
        if (operand == null) {
            throw new IllegalArgumentException("Левый операнд не может быть null");
        }
        this.lopRes = operand.copy();
    }

    public T readRightOperand() {
        return rop.copy();
    }

    public void writeRightOperand(T operand) {
        if (operand == null) {
            throw new IllegalArgumentException("Правый операнд не может быть null");
        }
        this.rop = operand.copy();
    }

    public TOperation readOperation() {
        return operation;
    }

    public void writeOperation(TOperation operation) {
        if (operation == null) {
            throw new IllegalArgumentException("Операция не может быть null");
        }
        this.operation = operation;
    }
}