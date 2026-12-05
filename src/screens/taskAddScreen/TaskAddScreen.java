package screens.taskAddScreen;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import models.Goal;
import models.Priority;
import models.Task;
import screens.InputFormat;
import screens.Navigator;
import screens.Sidebar;
import screens.Theme;
import screens.ThemedDialog;
import screens.Ui;
import services.GoalService;
import services.TaskService;
import utils.DateUtils;
import utils.Validator;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;


public class TaskAddScreen {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    @FXML private BorderPane root;
    @FXML private TextField titleField;
    @FXML private TextArea descriptionArea;
    @FXML private DatePicker datePicker;
    @FXML private TextField startField;
    @FXML private TextField endField;
    @FXML private ComboBox<String> goalBox;
    @FXML private ToggleGroup priorityGroup;
    @FXML private Label messageLabel;
    @FXML private Label headerLabel;
    @FXML private Button saveButton;
    @FXML private Button deleteButton;


    // null ise yeni görev ekleniyor, doluysa o görev düzenleniyor
    private Task editedTask;
    private Runnable onSaved;

    @FXML private Label previewTitle;
    @FXML private Label previewTime;
    @FXML private Label previewBadge;
    @FXML private Label previewGoal;

    @FXML
    private void initialize() {
        Theme.apply(root);

        root.setStyle(root.getStyle() + " -fx-padding: 0;");
        root.setLeft(new Sidebar("taskAdd"));
        // Görev her zaman bir hedefe bağlı olduğu için kullanıcının kendi hedefleri listelenir
        for (Goal goal : GoalService.getInstance().listGoals()) {
            goalBox.getItems().add(goal.getTitle());
        }
        goalBox.getSelectionModel().selectFirst();
        InputFormat.date(datePicker);
        InputFormat.time(startField);
        InputFormat.time(endField);
        datePicker.setValue(LocalDate.now());
        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (!empty && item != null && item.isBefore(LocalDate.now())) {
                    setDisable(true);
                    setStyle("-fx-opacity: 0.35;");
                }
            }
        });
        if (goalBox.getItems().isEmpty()) {
            showMessage("Önce Hedefler ekranından bir hedef eklemelisin.", false);
        }


        priorityGroup.selectedToggleProperty().addListener((obs, old, now) -> {
            if (now == null) old.setSelected(true);
            else updatePreview();
        });
        titleField.textProperty().addListener(o -> updatePreview());
        startField.textProperty().addListener(o -> updatePreview());
        endField.textProperty().addListener(o -> updatePreview());
        datePicker.valueProperty().addListener(o -> updatePreview());
        datePicker.getEditor().textProperty().addListener(o -> updatePreview());
        goalBox.valueProperty().addListener(o -> updatePreview());
        updatePreview();
    }

    @FXML
    private void onSave() {
        if (!Validator.isNotBlank(titleField.getText())) {
            showMessage("Başlık boş olamaz.", false);
            return;
        }
        Goal goal = GoalService.getInstance().findByTitle(goalBox.getValue());
        if (goal == null) {
            showMessage("Görev bir hedefe bağlı olmalı. Önce Hedefler ekranından hedef ekle.", false);
            return;
        }
        // Elle yazılan tarih, kutudan çıkılmadan kaydete basılsa da geçerli olsun
        datePicker.setValue(datePicker.getConverter().fromString(datePicker.getEditor().getText()));
        if (datePicker.getValue() == null) {
            showMessage("Geçerli bir tarih gir: gg.aa.yy (örn. 20.11.26).", false);
            return;
        }
        LocalTime start, end;
        try {
            start = LocalTime.parse(startField.getText().trim());
            String endText = endField.getText().trim();
            end = "24:00".equals(endText) ? LocalTime.MIDNIGHT : LocalTime.parse(endText);
        } catch (DateTimeParseException e) {
            showMessage("Saatleri SS:dd biçiminde gir (örn. 09:00).", false);
            return;
        }
        if (!Validator.isValidTimeRange(start, end)) {
            showMessage("Bitiş saati başlangıçtan sonra olmalı (gün sonu için 00:00 veya 24:00 yazabilirsin).", false);
            return;
        }

        TaskService service = TaskService.getInstance();
        Priority priority = Priority.fromLabel(getPriority());
        TaskService.Result result = editedTask == null
                ? service.addTask(goal, titleField.getText(), descriptionArea.getText(), priority,
                        datePicker.getValue(), start, end)
                : service.updateTask(editedTask, goal, titleField.getText(), descriptionArea.getText(), priority,
                        datePicker.getValue(), start, end);
        if (result == TaskService.Result.SUCCESS && onSaved != null) {
            onSaved.run();
            return;
        }
        String message = result.getMessage();
        if (result == TaskService.Result.OUT_OF_GOAL_RANGE) {
            // Kullanıcı doğru tarihi bulmak için hedef ekranına dönmesin
            message += " (" + DateUtils.format(goal.getStartDate()) + " - " + DateUtils.format(goal.getEndDate()) + ")";
        }
        showMessage(message, result == TaskService.Result.SUCCESS);
    }

    // Kayıttan sonra dönülecek sayfayı Navigator bağlar
    public void setOnSaved(Runnable action) {
        this.onSaved = action;
    }

    public static TaskAddScreen open(Scene scene) {
        FXMLLoader loader = new FXMLLoader(TaskAddScreen.class.getResource("/screens/taskAddScreen/TaskAddScreen.fxml"));
        try {
            scene.setRoot(loader.load());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return loader.getController();
    }



    public void selectGoal(Goal goal) {
        goalBox.setValue(goal.getTitle());
    }

    public void editTask(Task task) {
        titleField.setText(task.getTitle());
        descriptionArea.setText(task.getDescription());
        datePicker.setValue(task.getDueDate());
        startField.setText(task.getStartTime().toString());
        endField.setText(task.getEndTime().toString());
        Goal goal = TaskService.getInstance().findGoalOf(task);
        if (goal != null) {
            selectGoal(goal);
        }
        for (Toggle t : priorityGroup.getToggles()) {
            if (((ToggleButton) t).getText().equals(task.getPriority().getLabel())) t.setSelected(true);
        }

        editedTask = task;
        headerLabel.setText("Görevi düzenle.");
        saveButton.setText("Değişiklikleri Kaydet");
        deleteButton.setVisible(true);
        deleteButton.setManaged(true);
        updatePreview();
    }

    @FXML
    private void onDelete() {
        if (editedTask == null) {
            return;
        }
        if (ThemedDialog.confirm("Görevi sil.", "\"" + editedTask.getTitle() + "\" görevi silinsin mi?",
                "Sil", Theme.RED)) {
            Goal goal = TaskService.getInstance().findGoalOf(editedTask);
            TaskService.Result result = TaskService.getInstance().deleteTask(editedTask);
            if (result == TaskService.Result.DELETED) {
                // "Geri Al" butonu hedef ekranında olduğu için oraya dönülür
                Navigator.openGoals(root.getScene(), goal);
            } else {
                showMessage(result.getMessage(), false);
            }
        }
    }

    @FXML
    private void onCancel() {
        if (editedTask != null) {
            editTask(editedTask);
            messageLabel.setText("");
            return;
        }
        titleField.clear();
        descriptionArea.clear();
        startField.clear();
        endField.clear();
        datePicker.setValue(LocalDate.now());
        goalBox.getSelectionModel().selectFirst();
        for (Toggle t : priorityGroup.getToggles()) {
            if ("Orta".equals(((ToggleButton) t).getText())) {
                t.setSelected(true);
                break;
            }
        }
        messageLabel.setText("");
        updatePreview();
    }

    private void showMessage(String text, boolean success) {
        messageLabel.setText(text);
        messageLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " + (success ? Theme.GREEN : Theme.RED) + ";");
    }

    private String getPriority() {
        return ((ToggleButton) priorityGroup.getSelectedToggle()).getText();
    }


    private void updatePreview() {
        String title = titleField.getText().trim();
        previewTitle.setText(title.isEmpty() ? "Görev başlığı" : title);

        String editorDate = datePicker.getEditor().getText() == null ? "" : datePicker.getEditor().getText().trim();
        String date = !editorDate.isEmpty() ? editorDate : (datePicker.getValue() == null ? "" : DATE.format(datePicker.getValue()));
        previewTime.setText(date + " • " + startField.getText().trim() + " - " + endField.getText().trim());


        for (Toggle t : priorityGroup.getToggles()) {
            ToggleButton b = (ToggleButton) t;
            String bg = b.isSelected() ? Ui.priorityColor(b.getText()) : Theme.INNER;
            b.setStyle("-fx-background-color: " + bg + "; -fx-text-fill: white; -fx-font-weight: bold;"
                    + " -fx-background-radius: 6; -fx-padding: 7 16; -fx-cursor: hand;");
        }

        String priority = getPriority();
        previewBadge.setText(priority);
        previewBadge.setStyle("-fx-background-color: " + Ui.priorityColor(priority) + "; -fx-text-fill: white;"
                + " -fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 4 12; -fx-background-radius: 6;");

        previewGoal.setText("Hedef: " + (goalBox.getValue() == null ? "-" : goalBox.getValue()));
    }
}
