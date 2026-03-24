package calculator.ui;

import calculator.model.control.TClipboardCommand;
import calculator.model.control.TCtrl;
import calculator.model.editor.TEditor;
import calculator.model.processor.TFunction;
import calculator.model.memory.TMemoryCommand;
import calculator.model.processor.TOperation;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.LinkedHashMap;
import java.util.Map;

public class CalculatorPane extends BorderPane {
    private final TCtrl ctrl;

    private final TextField displayField = new TextField();
    private final Label memoryLabel = new Label("Memory: Off");
    private final Label clipboardLabel = new Label("Clipboard: ");
    //private final Label stateLabel = new Label("State: START");

    private final StringBuilder clipboardBuffer = new StringBuilder();
    private final StringBuilder memoryBuffer = new StringBuilder();
    private final ComboBox<Integer> baseSelector = new ComboBox<>();
    private final Map<Integer, Button> digitButtons = new LinkedHashMap<>();

    public CalculatorPane() {
        this.ctrl = new TCtrl(10, 2, false);

        setPadding(new Insets(12));
        setTop(createTopContainer());
        setCenter(createMainPanel());
        setBottom(createBottomPanel());

        refreshView();
        setupKeyboardHandlers();
        setFocusTraversable(true);
    }

    public void requestFocusForKeyboard() {
        requestFocus();
    }

    private VBox createTopContainer() {
        VBox top = new VBox(8, createMenuBar(), createTopPanel());
        top.setPadding(new Insets(0, 0, 12, 0));
        return top;
    }

    private MenuBar createMenuBar() {
        Menu editMenu = new Menu("Правка");
        MenuItem copyItem = new MenuItem("Копировать");
        copyItem.setAccelerator(new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_DOWN));
        copyItem.setOnAction(event -> copyValue());

        MenuItem pasteItem = new MenuItem("Вставить");
        pasteItem.setAccelerator(new KeyCodeCombination(KeyCode.V, KeyCombination.CONTROL_DOWN));
        pasteItem.setOnAction(event -> pasteValue());
        editMenu.getItems().addAll(copyItem, pasteItem);

        Menu settingsMenu = new Menu("Настройка");
        Menu baseMenu = new Menu("Основание системы счисления");
        for (int base = 2; base <= 16; base++) {
            final int selectedBase = base;
            MenuItem item = new MenuItem(Integer.toString(base));
            item.setOnAction(event -> {
                baseSelector.setValue(selectedBase);
                ctrl.setBase(selectedBase);
                refreshView();
                requestFocus();
            });
            baseMenu.getItems().add(item);
        }
        settingsMenu.getItems().add(baseMenu);

        Menu helpMenu = new Menu("Справка");
        MenuItem aboutItem = new MenuItem("О программе");
        aboutItem.setOnAction(event -> showAboutDialog());
        helpMenu.getItems().add(aboutItem);

        return new MenuBar(editMenu, settingsMenu, helpMenu);
    }

    private VBox createTopPanel() {
        displayField.setEditable(false);
        displayField.setFocusTraversable(false);
        displayField.setPrefHeight(50);
        displayField.setStyle("-fx-font-size: 22px; -fx-alignment: center-right;");
        Tooltip.install(displayField, new Tooltip("Поле отображения текущего числа и результата"));

        memoryLabel.setStyle("-fx-font-size: 14px;");
        clipboardLabel.setStyle("-fx-font-size: 14px;");
        //stateLabel.setStyle("-fx-font-size: 14px;");

        return new VBox(8, displayField, memoryLabel, clipboardLabel);
    }

    private VBox createMainPanel() {
        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);

        for (int i = 0; i < 5; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setHgrow(Priority.ALWAYS);
            cc.setFillWidth(true);
            grid.getColumnConstraints().add(cc);
        }

        grid.add(createActionButton("MC", this::memoryClear, "Очистить память"), 0, 0);
        grid.add(createActionButton("MR", this::memoryLoad, "Загрузить число из памяти"), 1, 0);
        grid.add(createActionButton("MS", this::memoryStore, "Сохранить текущее число в памяти"), 2, 0);
        grid.add(createActionButton("M+", this::memoryAdd, "Добавить текущее число к памяти"), 3, 0);
        grid.add(createActionButton("C", this::resetAll, "Начать вычисление нового выражения"), 4, 0);

        grid.add(createActionButton("Copy", this::copyValue, "Копировать текущее значение в буфер обмена"), 0, 1);
        grid.add(createActionButton("Paste", this::pasteValue, "Вставить число из буфера обмена"), 1, 1);
        grid.add(createActionButton("⌫", () -> editorCommand(TEditor.CMD_BACKSPACE), "Удалить символ справа"), 2, 1);
        grid.add(createActionButton("±", () -> editorCommand(TEditor.CMD_TOGGLE_SIGN), "Изменить знак числа"), 3, 1);
        grid.add(createActionButton("Sqr", () -> functionCommand(TFunction.SQR), "Возвести текущее число в квадрат"), 4, 1);

        grid.add(createDigitButton("A", 10), 0, 2);
        grid.add(createDigitButton("B", 11), 1, 2);
        grid.add(createDigitButton("C", 12), 2, 2);
        grid.add(createActionButton("/", () -> operationCommand(TOperation.DIV), "Деление"), 3, 2);
        grid.add(createActionButton("Rev", () -> functionCommand(TFunction.REV), "Вычислить обратное число 1/x"), 4, 2);

        grid.add(createDigitButton("D", 13), 0, 3);
        grid.add(createDigitButton("E", 14), 1, 3);
        grid.add(createDigitButton("F", 15), 2, 3);
        grid.add(createActionButton("*", () -> operationCommand(TOperation.MUL), "Умножение"), 3, 3);
        grid.add(createActionButton("=", this::calculate, "Выполнить текущую операцию"), 4, 3);

        grid.add(createDigitButton("7", 7), 0, 4);
        grid.add(createDigitButton("8", 8), 1, 4);
        grid.add(createDigitButton("9", 9), 2, 4);
        grid.add(createActionButton("-", () -> operationCommand(TOperation.SUB), "Вычитание"), 3, 4);

        grid.add(createDigitButton("4", 4), 0, 5);
        grid.add(createDigitButton("5", 5), 1, 5);
        grid.add(createDigitButton("6", 6), 2, 5);
        grid.add(createActionButton("+", () -> operationCommand(TOperation.ADD), "Сложение"), 3, 5);

        grid.add(createDigitButton("1", 1), 0, 6);
        grid.add(createDigitButton("2", 2), 1, 6);
        grid.add(createDigitButton("3", 3), 2, 6);

        grid.add(createDigitButton("0", 0), 0, 7);
        grid.add(createActionButton(",", () -> editorCommand(TEditor.CMD_ADD_DIVIDER), "Добавить разделитель целой и дробной частей"), 1, 7);
        grid.add(createActionButton("CE", () -> editorCommand(TEditor.CMD_CLEAR), "Очистить только отображаемое число"), 2, 7);

        VBox wrapper = new VBox(grid);
        VBox.setVgrow(grid, Priority.ALWAYS);
        return wrapper;
    }

    private HBox createBottomPanel() {
        Label help = new Label("Клавиши: 0-9, A-F, Shift+= для +, Enter/= для расчёта, Esc для C, Delete для CE");

        baseSelector.getItems().addAll(2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16);
        baseSelector.setValue(ctrl.getBase());
        baseSelector.setPrefWidth(140);
        baseSelector.setOnAction(event -> {
            Integer selectedBase = baseSelector.getValue();
            if (selectedBase != null) {
                ctrl.setBase(selectedBase);
                refreshView();
                requestFocus();
            }
        });
        Tooltip.install(baseSelector, new Tooltip("Выберите основание системы счисления от 2 до 16"));

        HBox bottom = new HBox(12, help, new Label("Основание:"), baseSelector);
        bottom.setAlignment(Pos.CENTER_LEFT);
        bottom.setPadding(new Insets(12, 0, 0, 0));
        HBox.setHgrow(help, Priority.ALWAYS);
        return bottom;
    }

    private Button createActionButton(String text, Runnable action, String tooltipText) {
        Button btn = createButton(text, action);
        Tooltip.install(btn, new Tooltip(tooltipText));
        return btn;
    }

    private Button createButton(String text, Runnable action) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setPrefHeight(48);
        btn.setOnAction(e -> {
            action.run();
            requestFocus();
        });
        return btn;
    }

    private Button createDigitButton(String text, int digit) {
        Button btn = createButton(text, () -> {
            if (digit == 0) {
                editorCommand(TEditor.CMD_ADD_ZERO);
            } else {
                digitCommand(digit);
            }
        });
        Tooltip.install(btn, new Tooltip("Добавить цифру " + text));
        digitButtons.put(digit, btn);
        return btn;
    }

    private void digitCommand(int digit) {
        ctrl.executeEditorCommand(digit);
        refreshView();
    }

    private boolean isDigitAllowed(int digit) {
        return digit >= 0 && digit < ctrl.getBase();
    }

    private void keyboardDigitCommand(int digit) {
        if (isDigitAllowed(digit)) {
            if (digit == 0) {
                editorCommand(TEditor.CMD_ADD_ZERO);
            } else {
                digitCommand(digit);
            }
        }
    }

    private void editorCommand(int command) {
        ctrl.executeEditorCommand(command);
        refreshView();
    }

    private void operationCommand(TOperation operation) {
        ctrl.executeOperation(operation);
        refreshView();
    }

    private void functionCommand(TFunction function) {
        ctrl.executeFunction(function);
        refreshView();
    }

    private void calculate() {
        ctrl.calculateExpression();
        refreshView();
    }

    private void resetAll() {
        ctrl.setStartState(0);
        refreshView();
    }

    private void memoryStore() {
        ctrl.executeMemoryCommand(TMemoryCommand.STORE, memoryBuffer);
        refreshView();
    }

    private void memoryLoad() {
        ctrl.executeMemoryCommand(TMemoryCommand.LOAD, memoryBuffer);
        refreshView();
    }

    private void memoryAdd() {
        ctrl.executeMemoryCommand(TMemoryCommand.ADD, memoryBuffer);
        refreshView();
    }

    private void memoryClear() {
        ctrl.executeMemoryCommand(TMemoryCommand.CLEAR, memoryBuffer);
        refreshView();
    }

    private void copyValue() {
        ctrl.executeClipboardCommand(TClipboardCommand.COPY, clipboardBuffer);
        refreshView();
    }

    private void pasteValue() {
        ctrl.executeClipboardCommand(TClipboardCommand.PASTE, clipboardBuffer);
        refreshView();
    }

    private void refreshView() {
        displayField.setText(ctrl.getDisplay());
        String memoryState = ctrl.getMemoryState();
        memoryLabel.setText("Memory: " + memoryState + ("On".equals(memoryState) ? " (M)" : ""));
        clipboardLabel.setText("Clipboard: " + ctrl.getClipboardValue());
        //stateLabel.setText("State: " + ctrl.getState());
        baseSelector.setValue(ctrl.getBase());
        updateDigitButtons();
    }

    private void updateDigitButtons() {
        int base = ctrl.getBase();
        for (Map.Entry<Integer, Button> entry : digitButtons.entrySet()) {
            entry.getValue().setDisable(entry.getKey() >= base);
        }
    }

    private void showAboutDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("О программе");
        alert.setHeaderText("Калькулятор p-ичных чисел");
        alert.setContentText("Поддерживаются операции +, -, *, /, Sqr, Rev, память, буфер обмена и выбор основания системы счисления.");
        alert.getDialogPane().setPrefSize(520, 260);
        alert.getDialogPane().setMinSize(520, 260);

        Stage stage = (Stage) alert.getDialogPane().getScene().getWindow();
        stage.setWidth(520);
        stage.setHeight(260);
        alert.showAndWait();
        requestFocus();
    }

    private void setupKeyboardHandlers() {
        setOnKeyPressed(event -> {
            KeyCode code = event.getCode();

            if (event.isControlDown()) {
                switch (code) {
                    case C -> {
                        copyValue();
                        return;
                    }
                    case V -> {
                        pasteValue();
                        return;
                    }
                    default -> {
                    }
                }
            }

            switch (code) {
                case ESCAPE -> resetAll();
                case DELETE -> editorCommand(TEditor.CMD_CLEAR);

                case DIGIT0, NUMPAD0 -> keyboardDigitCommand(0);
                case DIGIT1, NUMPAD1 -> keyboardDigitCommand(1);
                case DIGIT2, NUMPAD2 -> keyboardDigitCommand(2);
                case DIGIT3, NUMPAD3 -> keyboardDigitCommand(3);
                case DIGIT4, NUMPAD4 -> keyboardDigitCommand(4);
                case DIGIT5, NUMPAD5 -> keyboardDigitCommand(5);
                case DIGIT6, NUMPAD6 -> keyboardDigitCommand(6);
                case DIGIT7, NUMPAD7 -> keyboardDigitCommand(7);
                case DIGIT8, NUMPAD8 -> keyboardDigitCommand(8);
                case DIGIT9, NUMPAD9 -> keyboardDigitCommand(9);

                case A -> keyboardDigitCommand(10);
                case B -> keyboardDigitCommand(11);
                case C -> keyboardDigitCommand(12);
                case D -> keyboardDigitCommand(13);
                case E -> keyboardDigitCommand(14);
                case F -> keyboardDigitCommand(15);

                case COMMA, PERIOD, DECIMAL -> editorCommand(TEditor.CMD_ADD_DIVIDER);
                case BACK_SPACE -> editorCommand(TEditor.CMD_BACKSPACE);

                case ADD, PLUS -> operationCommand(TOperation.ADD);
                case SUBTRACT, MINUS -> operationCommand(TOperation.SUB);
                case MULTIPLY -> operationCommand(TOperation.MUL);
                case DIVIDE, SLASH -> operationCommand(TOperation.DIV);

                case EQUALS -> {
                    if (event.isShiftDown()) {
                        operationCommand(TOperation.ADD);
                    } else {
                        calculate();
                    }
                }

                case ENTER -> calculate();

                default -> {
                }
            }
        });
    }
}
