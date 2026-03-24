package calculator;

import calculator.model.control.TClipboardCommand;
import calculator.model.control.TCtrl;
import calculator.model.control.TCtrlState;
import calculator.model.editor.TEditor;
import calculator.model.processor.TFunction;
import calculator.model.memory.TMemory;
import calculator.model.memory.TMemoryCommand;
import calculator.model.memory.TMemoryState;
import calculator.model.processor.TOperation;
import calculator.model.number.TPNumber;
import calculator.model.processor.TProc;

public class Main {

    private static void test(String name, String got, String expected) {
        System.out.println(name + ": " +
                (got.equals(expected) ? "OK" : "FAIL") +
                " | got = " + got +
                " | expected = " + expected);
    }

    private static void test(String name, boolean got, boolean expected) {
        System.out.println(name + ": " +
                (got == expected ? "OK" : "FAIL") +
                " | got = " + got +
                " | expected = " + expected);
    }

    private static void test(String name, TMemoryState got, TMemoryState expected) {
        System.out.println(name + ": " +
                (got == expected ? "OK" : "FAIL") +
                " | got = " + got +
                " | expected = " + expected);
    }

    private static void test(String name, TOperation got, TOperation expected) {
        System.out.println(name + ": " +
                (got == expected ? "OK" : "FAIL") +
                " | got = " + got +
                " | expected = " + expected);
    }

    private static void test(String name, TCtrlState got, TCtrlState expected) {
        System.out.println(name + ": " +
                (got == expected ? "OK" : "FAIL") +
                " | got = " + got +
                " | expected = " + expected);
    }

    private static void testThrows(String name, Runnable action) {
        try {
            action.run();
            System.out.println(name + ": FAIL | exception expected");
        } catch (Exception e) {
            System.out.println(name + ": OK | " + e.getClass().getSimpleName() + " | " + e.getMessage());
        }
    }

    private static void runLab1Tests() {
        System.out.println("===== LAB 1: TPNumber =====");

        TPNumber a = new TPNumber("10,1", 2, 3);
        TPNumber b = new TPNumber("1,1", 2, 3);

        test("GetPString a", a.getPString(), "10,100");
        test("GetPString b", b.getPString(), "1,100");

        test("Add", a.add(b).getPString(), "100,000");
        test("Sub", a.sub(b).getPString(), "1,000");
        test("Mul", a.mul(b).getPString(), "11,110");
        test("Div", a.div(b).getPString(), "1,101");

        TPNumber c = new TPNumber("2A,4", 16, 2);
        test("Hex string", c.getPString(), "2A,40");

        TPNumber d = new TPNumber(10.75, 10, 2);
        test("Decimal string", d.getPString(), "10,75");

        TPNumber e = new TPNumber("5", 10, 2);
        test("Sqr", e.sqr().getPString(), "25,00");
        test("Rev", e.rev().getPString(), "0,20");

        TPNumber f = new TPNumber("15,5", 10, 1);
        f.setBaseNumber(2);
        test("Change base", f.getPString(), "1111,1");

        TPNumber g = new TPNumber("A", 16, 0);
        g.setBaseString("10");
        test("Base as string", g.getPString(), "10");

        TPNumber h = new TPNumber("3,1415", 10, 4);
        h.setPrecisionNumber(2);
        test("Change precision", h.getPString(), "3,14");

        testThrows("Division by zero", () -> {
            TPNumber x = new TPNumber("10", 10, 2);
            TPNumber y = new TPNumber("0", 10, 2);
            x.div(y);
        });

        testThrows("Reverse zero", () -> {
            TPNumber x = new TPNumber("0", 10, 2);
            x.rev();
        });

        testThrows("Different base/precision", () -> {
            TPNumber x = new TPNumber("10", 10, 2);
            TPNumber y = new TPNumber("10", 2, 2);
            x.add(y);
        });

        System.out.println();
    }

    private static void runLab2Tests() {
        System.out.println("===== LAB 2: TEditor =====");

        TEditor ed = new TEditor(false);

        test("Initial zero", ed.getText(), "0");
        test("Is zero", ed.isZero(), true);

        ed.addDigit(5);
        test("Add digit 5", ed.getText(), "5");

        ed.addZero();
        test("Add zero", ed.getText(), "50");

        ed.addDivider();
        test("Add divider", ed.getText(), "50,");

        ed.addDigit(10);
        test("Add digit A", ed.getText(), "50,A");

        ed.addSign();
        test("Toggle sign", ed.getText(), "-50,A");

        ed.addSign();
        test("Toggle sign back", ed.getText(), "50,A");

        ed.backspace();
        test("Backspace A", ed.getText(), "50,");

        ed.backspace();
        test("Backspace divider", ed.getText(), "50");

        ed.clear();
        test("Clear", ed.getText(), "0");
        test("Is zero after clear", ed.isZero(), true);

        TEditor ed2 = new TEditor(false);
        ed2.edit(1);
        ed2.edit(2);
        ed2.edit(TEditor.CMD_ADD_DIVIDER);
        ed2.edit(15);
        test("Edit sequence 12,F", ed2.getText(), "12,F");

        TEditor ed3 = new TEditor(true);
        ed3.addDigit(1);
        ed3.addDivider();
        test("Divider ignored in integer mode", ed3.getText(), "1");

        TEditor ed4 = new TEditor(false);
        ed4.setText("000A");
        test("Normalize leading zeros", ed4.getText(), "A");

        TEditor ed5 = new TEditor(false);
        ed5.setText(",5");
        test("Normalize leading divider", ed5.getText(), "0,5");

        TEditor ed6 = new TEditor(false);
        ed6.setText("-0");
        test("Normalize -0", ed6.getText(), "0");

        TEditor ed7 = new TEditor(false);
        ed7.addDigit(1);
        ed7.addDivider();
        ed7.addDivider();
        test("Only one divider", ed7.getText(), "1,");

        TEditor ed8 = new TEditor(false);
        ed8.addSign();
        test("Sign ignored for zero", ed8.getText(), "0");

        TEditor ed9 = new TEditor(false);
        ed9.addDigit(15);
        test("Hex digit F", ed9.getText(), "F");

        testThrows("Unknown editor command", () -> {
            TEditor x = new TEditor();
            x.edit(-100);
        });

        System.out.println();
    }

    private static void runLab3Tests() {
        System.out.println("===== LAB 3: TMemory =====");

        TPNumber zero = new TPNumber("0", 10, 2);
        TMemory<TPNumber> memory = new TMemory<>(zero);

        test("Initial state", memory.getState(), TMemoryState.OFF);
        test("Initial state string", memory.getStateString(), "Off");
        test("Initial value", memory.get().getPString(), "0,00");

        TPNumber a = new TPNumber("5", 10, 2);
        memory.store(a);
        test("State after store", memory.getState(), TMemoryState.ON);
        test("State string after store", memory.getStateString(), "On");
        test("Value after store", memory.get().getPString(), "5,00");

        TPNumber fromMemory = memory.get();
        test("Get returns stored value", fromMemory.getPString(), "5,00");

        fromMemory.setPrecisionNumber(0);
        test("Copy from memory can change independently", fromMemory.getPString(), "5");
        test("Memory unchanged after external copy modification", memory.get().getPString(), "5,00");

        TPNumber b = new TPNumber("2,5", 10, 2);
        memory.add(b);
        test("Value after add", memory.get().getPString(), "7,50");
        test("State after add", memory.getState(), TMemoryState.ON);

        memory.clear();
        test("State after clear", memory.getState(), TMemoryState.OFF);
        test("State string after clear", memory.getStateString(), "Off");
        test("Value after clear", memory.get().getPString(), "0,00");

        testThrows("Store null", () -> memory.store(null));
        testThrows("Add null", () -> memory.add(null));

        TMemory<TPNumber> memory2 = new TMemory<>(new TPNumber("0", 2, 3));
        memory2.store(new TPNumber("1,1", 2, 3));
        memory2.add(new TPNumber("10,1", 2, 3));
        test("Binary memory add", memory2.get().getPString(), "100,000");

        System.out.println();
    }

    private static void runLab4Tests() {
        System.out.println("===== LAB 4: TProc =====");

        TProc<TPNumber> proc = new TProc<>(new TPNumber("0", 10, 2));

        test("Initial left operand", proc.readLeftOperand().getPString(), "0,00");
        test("Initial right operand", proc.readRightOperand().getPString(), "0,00");
        test("Initial operation", proc.readOperation(), TOperation.NONE);

        proc.writeLeftOperand(new TPNumber("5", 10, 2));
        proc.writeRightOperand(new TPNumber("2", 10, 2));
        proc.writeOperation(TOperation.ADD);
        proc.executeOperation();
        test("Add operation", proc.readLeftOperand().getPString(), "7,00");

        proc.writeLeftOperand(new TPNumber("5", 10, 2));
        proc.writeRightOperand(new TPNumber("2", 10, 2));
        proc.writeOperation(TOperation.SUB);
        proc.executeOperation();
        test("Sub operation", proc.readLeftOperand().getPString(), "3,00");

        proc.writeLeftOperand(new TPNumber("5", 10, 2));
        proc.writeRightOperand(new TPNumber("2", 10, 2));
        proc.writeOperation(TOperation.MUL);
        proc.executeOperation();
        test("Mul operation", proc.readLeftOperand().getPString(), "10,00");

        proc.writeLeftOperand(new TPNumber("5", 10, 2));
        proc.writeRightOperand(new TPNumber("2", 10, 2));
        proc.writeOperation(TOperation.DIV);
        proc.executeOperation();
        test("Div operation", proc.readLeftOperand().getPString(), "2,50");

        proc.writeLeftOperand(new TPNumber("9", 10, 2));
        proc.writeRightOperand(new TPNumber("4", 10, 2));
        proc.writeOperation(TOperation.NONE);
        proc.executeOperation();
        test("None operation does nothing", proc.readLeftOperand().getPString(), "9,00");

        proc.writeRightOperand(new TPNumber("5", 10, 2));
        proc.executeFunction(TFunction.SQR);
        test("Sqr function", proc.readRightOperand().getPString(), "25,00");

        proc.writeRightOperand(new TPNumber("5", 10, 2));
        proc.executeFunction(TFunction.REV);
        test("Rev function", proc.readRightOperand().getPString(), "0,20");

        proc.resetOperation();
        test("Reset operation", proc.readOperation(), TOperation.NONE);

        proc.writeLeftOperand(new TPNumber("8", 10, 2));
        proc.writeRightOperand(new TPNumber("3", 10, 2));
        proc.writeOperation(TOperation.ADD);
        proc.resetProcessor();
        test("Reset processor left", proc.readLeftOperand().getPString(), "0,00");
        test("Reset processor right", proc.readRightOperand().getPString(), "0,00");
        test("Reset processor operation", proc.readOperation(), TOperation.NONE);

        TPNumber leftCopy = proc.readLeftOperand();
        leftCopy.setPrecisionNumber(0);
        test("Read left returns copy", leftCopy.getPString(), "0");
        test("Stored left unchanged", proc.readLeftOperand().getPString(), "0,00");

        testThrows("Write null left operand", () -> proc.writeLeftOperand(null));
        testThrows("Write null right operand", () -> proc.writeRightOperand(null));
        testThrows("Write null operation", () -> proc.writeOperation(null));
        testThrows("Execute null function", () -> proc.executeFunction(null));

        proc.writeLeftOperand(new TPNumber("10", 10, 2));
        proc.writeRightOperand(new TPNumber("0", 10, 2));
        proc.writeOperation(TOperation.DIV);
        testThrows("Division by zero in processor", proc::executeOperation);

        proc.writeRightOperand(new TPNumber("0", 10, 2));
        testThrows("Reverse zero in processor", () -> proc.executeFunction(TFunction.REV));

        TProc<TPNumber> proc2 = new TProc<>(new TPNumber("0", 2, 3));
        proc2.writeLeftOperand(new TPNumber("10,1", 2, 3));
        proc2.writeRightOperand(new TPNumber("1,1", 2, 3));
        proc2.writeOperation(TOperation.ADD);
        proc2.executeOperation();
        test("Binary processor add", proc2.readLeftOperand().getPString(), "100,000");

        System.out.println();
    }

    private static void runLab5Tests() {
        System.out.println("===== LAB 5: TCtrl =====");

        TCtrl ctrl = new TCtrl(10, 2, false);
        StringBuilder clipboard = new StringBuilder();
        StringBuilder memoryState = new StringBuilder();

        test("Initial state", ctrl.getState(), TCtrlState.START);
        test("Initial display", ctrl.getDisplay(), "0");
        test("Initial memory state", ctrl.getMemoryState(), "Off");

        ctrl.executeEditorCommand(5);
        test("Editor command 5", ctrl.getDisplay(), "5");
        test("State after editor", ctrl.getState(), TCtrlState.EDITING);

        ctrl.executeFunction(TFunction.SQR);
        test("Function sqr", ctrl.getDisplay(), "25,00");
        test("State after function", ctrl.getState(), TCtrlState.FUN_DONE);

        ctrl.executeOperation(TOperation.ADD);
        test("Display after operation", ctrl.getDisplay(), "0");
        test("State after operation", ctrl.getState(), TCtrlState.OP_CHANGE);

        ctrl.executeEditorCommand(2);
        ctrl.executeEditorCommand(TEditor.CMD_ADD_ZERO);
        test("Second operand", ctrl.getDisplay(), "20");

        ctrl.calculateExpression();
        test("Expression result", ctrl.getDisplay(), "45,00");
        test("State after expression", ctrl.getState(), TCtrlState.EXP_DONE);

        ctrl.executeMemoryCommand(TMemoryCommand.STORE, memoryState);
        test("Memory state after store", memoryState.toString(), "On");

        ctrl.setStartState(0);
        test("After reset display", ctrl.getDisplay(), "0");
        test("After reset state", ctrl.getState(), TCtrlState.START);
        test("After reset memory", ctrl.getMemoryState(), "Off");

        ctrl.executeEditorCommand(7);
        ctrl.executeClipboardCommand(TClipboardCommand.COPY, clipboard);
        test("Clipboard after copy", clipboard.toString(), "7");

        ctrl.executeEditorCommand(TEditor.CMD_CLEAR);
        test("After clear editor", ctrl.getDisplay(), "0");

        ctrl.executeClipboardCommand(TClipboardCommand.PASTE, clipboard);
        test("After paste", ctrl.getDisplay(), "7");
        test("State after paste", ctrl.getState(), TCtrlState.VAL_DONE);

        ctrl.executeMemoryCommand(TMemoryCommand.STORE, memoryState);
        test("Memory state after second store", memoryState.toString(), "On");

        ctrl.executeEditorCommand(3);
        ctrl.executeMemoryCommand(TMemoryCommand.ADD, memoryState);
        test("Memory still on after M+", memoryState.toString(), "On");

        ctrl.executeEditorCommand(TEditor.CMD_CLEAR);
        ctrl.executeMemoryCommand(TMemoryCommand.LOAD, memoryState);
        test("Load from memory", ctrl.getDisplay(), "10,00");
        test("State after memory load", ctrl.getState(), TCtrlState.VAL_DONE);

        ctrl.executeMemoryCommand(TMemoryCommand.CLEAR, memoryState);
        test("Memory state after clear", memoryState.toString(), "Off");

        ctrl.executeEditorCommand(8);
        ctrl.executeOperation(TOperation.MUL);
        ctrl.executeOperation(TOperation.ADD);
        test("Operation change keeps state", ctrl.getState(), TCtrlState.OP_CHANGE);

        ctrl.setStartState(0);
        ctrl.executeEditorCommand(1);
        ctrl.executeEditorCommand(TEditor.CMD_ADD_DIVIDER);
        ctrl.executeEditorCommand(5);
        test("Fractional input", ctrl.getDisplay(), "1,5");

        ctrl.executeCalculatorCommand(2, clipboard, memoryState);
        test("Unified calculator command", ctrl.getDisplay(), "1,52");
        test("Clipboard reflected", clipboard.toString(), "");
        test("Memory reflected", memoryState.toString(), "Off");

        ctrl.executeClipboardCommand(TClipboardCommand.CLEAR, clipboard);
        test("Clipboard clear", clipboard.toString(), "");

        ctrl.setStartState(0);
        ctrl.executeEditorCommand(5);
        ctrl.executeOperation(TOperation.DIV);
        ctrl.executeEditorCommand(TEditor.CMD_CLEAR);
        String errorResult = ctrl.calculateExpression();
        test("Division by zero result", errorResult, "Error");
        test("State after error", ctrl.getState(), TCtrlState.ERROR);

        ctrl.setStartState(0);
        ctrl.executeEditorCommand(5);
        ctrl.executeOperation(TOperation.MUL);
        ctrl.calculateExpression();
        test("Single operand operation 5 *=", ctrl.getDisplay(), "25,00");

        ctrl.setStartState(0);
        ctrl.executeEditorCommand(5);
        ctrl.executeOperation(TOperation.ADD);
        ctrl.executeEditorCommand(4);
        ctrl.calculateExpression();
        test("First repeated equal result", ctrl.getDisplay(), "9,00");
        ctrl.calculateExpression();
        test("Second repeated equal result", ctrl.getDisplay(), "13,00");
        ctrl.calculateExpression();
        test("Third repeated equal result", ctrl.getDisplay(), "17,00");

        ctrl.setStartState(0);
        ctrl.executeEditorCommand(2);
        ctrl.executeOperation(TOperation.ADD);
        ctrl.executeEditorCommand(3);
        ctrl.calculateExpression();
        ctrl.executeOperation(TOperation.ADD);
        ctrl.calculateExpression();
        test("Displayed value as both operands", ctrl.getDisplay(), "10,00");

        ctrl.setStartState(0);
        ctrl.executeEditorCommand(7);
        ctrl.executeOperation(TOperation.ADD);
        ctrl.executeEditorCommand(3);
        ctrl.calculateExpression();
        ctrl.executeEditorCommand(5);
        test("New input after expression", ctrl.getDisplay(), "5");

        System.out.println();
    }

    public static void main(String[] args) {
        runLab1Tests();
        runLab2Tests();
        runLab3Tests();
        runLab4Tests();
        runLab5Tests();
    }
}