package screens.taskAddScreen;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.*;
import screens.Theme;
import utils.Validator;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;


public class TaskAddScreen {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    @FXML private Parent root;
    @FXML private TextField titleField;
    @FXML private TextArea descriptionArea;
    @FXML private DatePicker datePicker;
    @FXML private TextField startField;
    @FXML private TextField endField;
    @FXML private ComboBox<String> categoryBox;
    @FXML private ToggleGroup priorityGroup;
    @FXML private Label messageLabel;

    @FXML private Label previewTitle;
    @FXML private Label previewTime;
    @FXML private Label previewBadge;
    @FXML private Label previewCategory;

    @FXML
    private void initialize() {
        Theme.apply(root);
        categoryBox.getItems().setAll("Veri Yapıları", "Proje Geliştirme", "Diğer");
        categoryBox.getSelectionModel().selectFirst();
        datePicker.setValue(LocalDate.now());


        priorityGroup.selectedToggleProperty().addListener((obs, old, now) -> {
            if (now == null) old.setSelected(true);
            else updatePreview();
        });
        titleField.textProperty().addListener(o -> updatePreview());
        startField.textProperty().addListener(o -> updatePreview());
        endField.textProperty().addListener(o -> updatePreview());
        datePicker.valueProperty().addListener(o -> updatePreview());
        categoryBox.valueProperty().addListener(o -> updatePreview());
        updatePreview();
    }

    @FXML
    private void onSave() {
        if (!Validator.isNotBlank(titleField.getText())) {
            showMessage("Başlık boş olamaz.", false);
            return;
        }
        if (datePicker.getValue() == null) {
            showMessage("Tarih seç.", false);
            return;
        }
        LocalTime start, end;
        try {
            start = LocalTime.parse(startField.getText().trim());
            end = LocalTime.parse(endField.getText().trim());
        } catch (DateTimeParseException e) {
            showMessage("Saatleri SS:dd biçiminde gir (örn. 09:00).", false);
            return;
        }
        if (!end.isAfter(start)) {
            showMessage("Bitiş saati başlangıçtan sonra olmalı.", false);
            return;
        }

        showMessage("Görev eklendi: " + titleField.getText().trim(), true);
    }

    @FXML
    private void onCancel() {
        titleField.clear();
        descriptionArea.clear();
        startField.clear();
        endField.clear();
        datePicker.setValue(LocalDate.now());
        categoryBox.getSelectionModel().selectFirst();
        messageLabel.setText("");
    }

    private void showMessage(String text, boolean success) {
        messageLabel.setText(text);
        messageLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " + (success ? Theme.GREEN : Theme.RED) + ";");
    }

    private String getPriority() {
        return ((ToggleButton) priorityGroup.getSelectedToggle()).getText();
    }


    private static String priorityColor(String priority) {
        if (priority.equals("Yüksek")) return Theme.RED;
        if (priority.equals("Düşük")) return Theme.GREEN;
        return Theme.AMBER;
    }
    private void updatePreview() {
        String title = titleField.getText().trim();
        previewTitle.setText(title.isEmpty() ? "Görev başlığı" : title);

        String date = datePicker.getValue() == null ? "" : DATE.format(datePicker.getValue());
        previewTime.setText(date + " • " + startField.getText().trim() + " - " + endField.getText().trim());


        for (Toggle t : priorityGroup.getToggles()) {
            ToggleButton b = (ToggleButton) t;
            String bg = b.isSelected() ? priorityColor(b.getText()) : Theme.INNER;
            b.setStyle("-fx-background-color: " + bg + "; -fx-text-fill: white; -fx-font-weight: bold;"
                    + " -fx-background-radius: 6; -fx-padding: 7 16; -fx-cursor: hand;");
        }

        String priority = getPriority();
        previewBadge.setText(priority);
        previewBadge.setStyle("-fx-background-color: " + priorityColor(priority) + "; -fx-text-fill: white;"
                + " -fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 4 12; -fx-background-radius: 6;");

        previewCategory.setText("Kategori: " + categoryBox.getValue());
    }
}
