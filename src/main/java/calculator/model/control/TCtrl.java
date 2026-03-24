package calculator.model.control;

import calculator.model.editor.TEditor;
import calculator.model.memory.TMemory;
import calculator.model.memory.TMemoryCommand;
import calculator.model.number.TPNumber;
import calculator.model.processor.TFunction;
import calculator.model.processor.TOperation;
import calculator.model.processor.TProc;

public class TCtrl {
    private final TEditor editor;
    private final TProc<TPNumber> processor;
    private final TMemory<TPNumber> memory;
    private final TClipboard clipboard;

    private int base;
    private final int precision;
    private final boolean integerMode;

    private TCtrlState state;
    private TPNumber number;
    private TOperation lastOperation;
    private TPNumber lastRightOperand;

    public TCtrl(int base, int precision, boolean integerMode) {
        this.base = base;
        this.precision = precision;
        this.integerMode = integerMode;

        this.editor = new TEditor(integerMode);
        TPNumber zero = new TPNumber("0", base, precision);
        this.processor = new TProc<>(zero);
        this.memory = new TMemory<>(zero);
        this.clipboard = new TClipboard();

        this.number = zero.copy();
        this.state = TCtrlState.START;
        this.lastOperation = TOperation.NONE;
        this.lastRightOperand = zero.copy();
    }

    public String executeCalculatorCommand(int command, StringBuilder clipboardValue, StringBuilder memoryState) {
        try {
            String result;

            if (command >= 1 && command <= 15
                    || command == TEditor.CMD_TOGGLE_SIGN
                    || command == TEditor.CMD_ADD_DIVIDER
                    || command == TEditor.CMD_ADD_ZERO
                    || command == TEditor.CMD_BACKSPACE
                    || command == TEditor.CMD_CLEAR) {
                result = executeEditorCommand(command);
            } else {
                throw new IllegalArgumentException("Неизвестная команда калькулятора: " + command);
            }

            if (clipboardValue != null) {
                clipboardValue.setLength(0);
                clipboardValue.append(clipboard.getValue());
            }

            if (memoryState != null) {
                memoryState.setLength(0);
                memoryState.append(memory.getStateString());
            }

            return result;
        } catch (Exception e) {
            state = TCtrlState.ERROR;
            return "Error";
        }
    }

    public String executeEditorCommand(int command) {
        try {
            boolean startNewInput =
                    state == TCtrlState.START
                            || state == TCtrlState.EXP_DONE
                            || state == TCtrlState.FUN_DONE
                            || state == TCtrlState.VAL_DONE
                            || state == TCtrlState.ERROR;

            boolean isDigitInput =
                    (command >= 1 && command <= 15)
                            || command == TEditor.CMD_ADD_ZERO;

            boolean isDividerInput =
                    command == TEditor.CMD_ADD_DIVIDER;

            if (startNewInput && (isDigitInput || isDividerInput)) {
                editor.clear();

                if (isDividerInput) {
                    editor.edit(TEditor.CMD_ADD_ZERO);
                    editor.edit(TEditor.CMD_ADD_DIVIDER);
                } else {
                    editor.edit(command);
                }

                number = createNumberFromEditor();
                state = TCtrlState.EDITING;
                return editor.getText();
            }

            String result = editor.edit(command);
            number = createNumberFromEditor();
            state = TCtrlState.EDITING;
            return result;
        } catch (Exception e) {
            state = TCtrlState.ERROR;
            return "Error";
        }
    }

    public String executeOperation(TOperation operation) {
        try {
            TPNumber current = createNumberFromEditor();
            TOperation pendingOperation = processor.readOperation();

            switch (state) {
                case OP_CHANGE -> {
                    processor.writeOperation(operation);
                    state = TCtrlState.OP_CHANGE;
                    return processor.readLeftOperand().getPString();
                }
                case EDITING, FUN_DONE, VAL_DONE -> {
                    if (pendingOperation != TOperation.NONE) {
                        processor.writeRightOperand(current);
                        processor.executeOperation();
                        number = processor.readLeftOperand();
                        editor.setText(number.getPString());
                    } else {
                        processor.writeLeftOperand(current);
                        number = current;
                    }
                }
                case EXP_DONE -> {
                    processor.writeLeftOperand(current);
                    number = current;
                }
                case START, ERROR -> {
                    processor.writeLeftOperand(current);
                    number = current;
                }
            }

            processor.writeOperation(operation);
            editor.clear();
            state = TCtrlState.OP_CHANGE;
            return number.getPString();
        } catch (Exception e) {
            state = TCtrlState.ERROR;
            return "Error";
        }
    }

    public String executeFunction(TFunction function) {
        try {
            TPNumber current = createNumberFromEditor();
            processor.writeRightOperand(current);
            processor.executeFunction(function);

            number = processor.readRightOperand();
            editor.setText(number.getPString());
            state = TCtrlState.FUN_DONE;
            return number.getPString();
        } catch (Exception e) {
            state = TCtrlState.ERROR;
            return "Error";
        }
    }

    public String calculateExpression() {
        try {
            TOperation pendingOperation = processor.readOperation();
            TPNumber current = createNumberFromEditor();

            if (pendingOperation == TOperation.NONE) {
                number = current;
                editor.setText(number.getPString());
                state = TCtrlState.EXP_DONE;
                return number.getPString();
            }

            TPNumber rightOperand;

            if (state == TCtrlState.OP_CHANGE) {
                rightOperand = processor.readLeftOperand();
            } else if (state == TCtrlState.EXP_DONE) {
                if (lastOperation == TOperation.NONE) {
                    number = processor.readLeftOperand();
                    editor.setText(number.getPString());
                    return number.getPString();
                }
                processor.writeOperation(lastOperation);
                rightOperand = lastRightOperand.copy();
            } else {
                rightOperand = current;
            }

            processor.writeRightOperand(rightOperand);
            processor.executeOperation();

            number = processor.readLeftOperand();
            editor.setText(number.getPString());
            lastOperation = processor.readOperation();
            lastRightOperand = rightOperand.copy();
            state = TCtrlState.EXP_DONE;
            return number.getPString();
        } catch (Exception e) {
            state = TCtrlState.ERROR;
            return "Error";
        }
    }

    public String setStartState(int ignoredCommand) {
        TPNumber zero = new TPNumber("0", base, precision);

        editor.clear();
        processor.resetProcessor();
        //memory.clear();
        clipboard.clear();

        number = zero;
        state = TCtrlState.START;
        lastOperation = TOperation.NONE;
        lastRightOperand = zero.copy();
        return editor.getText();
    }

    public String executeMemoryCommand(TMemoryCommand command, StringBuilder memoryState) {
        try {
            String result;

            switch (command) {
                case STORE -> {
                    memory.store(createNumberFromEditor());
                    result = editor.getText();
                }
                case LOAD -> {
                    number = memory.get();
                    editor.setText(number.getPString());
                    result = editor.getText();
                    state = TCtrlState.VAL_DONE;
                }
                case ADD -> {
                    memory.add(createNumberFromEditor());
                    result = editor.getText();
                }
                case CLEAR -> {
                    memory.clear();
                    result = editor.getText();
                }
                default -> throw new IllegalArgumentException("Неизвестная команда памяти");
            }

            if (memoryState != null) {
                memoryState.setLength(0);
                memoryState.append(memory.getStateString());
            }

            return result;
        } catch (Exception e) {
            state = TCtrlState.ERROR;
            if (memoryState != null) {
                memoryState.setLength(0);
                memoryState.append(memory.getStateString());
            }
            return "Error";
        }
    }

    public String executeClipboardCommand(TClipboardCommand command, StringBuilder buffer) {
        try {
            String result;

            switch (command) {
                case COPY -> result = clipboard.copyFrom(editor.getText());
                case PASTE -> {
                    editor.setText(clipboard.pasteTo());
                    number = createNumberFromEditor();
                    state = TCtrlState.VAL_DONE;
                    result = editor.getText();
                }
                case CLEAR -> {
                    clipboard.clear();
                    result = "";
                }
                default -> throw new IllegalArgumentException("Неизвестная команда буфера обмена");
            }

            if (buffer != null) {
                buffer.setLength(0);
                buffer.append(clipboard.getValue());
            }

            return result;
        } catch (Exception e) {
            state = TCtrlState.ERROR;
            if (buffer != null) {
                buffer.setLength(0);
                buffer.append(clipboard.getValue());
            }
            return "Error";
        }
    }

    public TCtrlState getState() {
        return state;
    }

    public void setState(TCtrlState state) {
        this.state = state;
    }

    public String getDisplay() {
        return editor.getText();
    }

    public String getMemoryState() {
        return memory.getStateString();
    }

    public String getClipboardValue() {
        return clipboard.getValue();
    }

    public void setBase(int newBase) {
        if (newBase < 2 || newBase > 16) {
            throw new IllegalArgumentException("Основание должно быть в диапазоне [2..16]");
        }

        TPNumber current = createNumberFromEditor();
        TPNumber left = processor.readLeftOperand();
        TPNumber right = processor.readRightOperand();
        TOperation operation = processor.readOperation();

        boolean memoryWasOn = "On".equals(memory.getStateString());
        TPNumber memoryValue = memory.get();
        TPNumber savedLastRight = lastRightOperand == null ? new TPNumber("0", base, precision) : lastRightOperand;

        this.base = newBase;

        number = new TPNumber(current.getNumber(), base, precision);
        editor.setText(number.getPString());

        processor.resetProcessor();
        processor.writeLeftOperand(new TPNumber(left.getNumber(), base, precision));
        processor.writeRightOperand(new TPNumber(right.getNumber(), base, precision));
        processor.writeOperation(operation);

        memory.clear();
        if (memoryWasOn) {
            memory.store(new TPNumber(memoryValue.getNumber(), base, precision));
        }

        lastRightOperand = new TPNumber(savedLastRight.getNumber(), base, precision);
        state = TCtrlState.START;
    }

    public int getBase() {
        return base;
    }

    public int getPrecision() {
        return precision;
    }

    public boolean isIntegerMode() {
        return integerMode;
    }

    private TPNumber createNumberFromEditor() {
        return new TPNumber(editor.getText(), base, precision);
    }
}
