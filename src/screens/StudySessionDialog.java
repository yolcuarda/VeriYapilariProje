package screens;

import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import models.Goal;
import models.Task;
import services.GoalService;
import services.ProgressService;

// "Bugün şu göreve 45 dakika çalıştım" penceresi.
// Üç alanlık kısa bir form olduğu için ayrı ekran yerine pencere tercih edildi.
public class StudySessionDialog extends Dialog<ButtonType> {

    private static final int MAX_MINUTES = 1440;

    private static final String FIELD_STYLE = "-fx-background-color: " + Theme.INNER + "; -fx-text-fill: white;"
            + " -fx-prompt-text-fill: " + Theme.MUTED + "; -fx-background-radius: 10; -fx-font-size: 13px;";

    private final ComboBox<Task> taskBox = new ComboBox<>();
    private final TextField minutesField = new TextField();
    private final TextField noteField = new TextField();
    private final Label errorLabel = new Label();

    public StudySessionDialog() {
        setTitle("Çalışma Kaydet");
        setHeaderText(null);

        for (Goal goal : GoalService.getInstance().listGoals()) {
            for (Task task : goal.getTasks()) {
                taskBox.getItems().add(task);
            }
        }
        // İki görevin adı aynı olabilir; kutu yazı değil görevin kendisini tutar, sadece adını gösterir
        taskBox.setConverter(new StringConverter<Task>() {
            @Override
            public String toString(Task task) {
                return task == null ? "" : task.getTitle();
            }

            @Override
            public Task fromString(String text) {
                return null;
            }
        });
        taskBox.getSelectionModel().selectFirst();
        taskBox.setMaxWidth(Double.MAX_VALUE);
        minutesField.setPromptText("Örn. 45");
        noteField.setPromptText("Örn. 3. bölüm tekrarı");
        taskBox.setStyle(FIELD_STYLE + " -fx-padding: 3 4;");
        minutesField.setStyle(FIELD_STYLE + " -fx-padding: 10 12;");
        noteField.setStyle(FIELD_STYLE + " -fx-padding: 10 12;");
        errorLabel.setStyle("-fx-text-fill: " + Theme.RED + "; -fx-font-size: 12px; -fx-font-weight: bold;");

        VBox banner = new VBox(4,
                Ui.label("Çalışma süresi ekle.", 20, true, Theme.TEXT),
                Ui.label("Bugünkü emeğini kaydet, ilerlemeni gör.", 12, false, "#FFE9D6"));
        banner.setStyle("-fx-background-color: " + Theme.BANNER + "; -fx-background-radius: 14; -fx-padding: 16 20;");

        VBox form = Ui.card(null);
        form.getChildren().addAll(group("Görev", taskBox), group("Süre (dakika)", minutesField),
                group("Not (isteğe bağlı)", noteField), errorLabel);

        VBox content = new VBox(14, banner, form);
        content.setPrefWidth(400);
        content.setStyle("-fx-padding: 0;");

        // Pencere ayrı bir sahne olduğu için ana ekranın temasını kendiliğinden almaz
        DialogPane pane = getDialogPane();
        Theme.apply(pane);
        pane.setContent(content);
        ButtonType save = new ButtonType("Kaydet", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancel = new ButtonType("İptal", ButtonBar.ButtonData.CANCEL_CLOSE);
        pane.getButtonTypes().addAll(save, cancel);
        styleButton(save, Theme.PRIMARY);
        styleButton(cancel, Theme.INNER);

        // Hatalı girişte pencere kapanmaz, yazılanlar kaybolmaz
        Button ok = (Button) getDialogPane().lookupButton(save);
        ok.addEventFilter(ActionEvent.ACTION, e -> {
            if (!save()) {
                e.consume();
            }
        });
    }

    private VBox group(String title, Node input) {
        return new VBox(6, Ui.label(title, 12, true, Theme.MUTED), input);
    }

    private void styleButton(ButtonType type, String color) {
        getDialogPane().lookupButton(type).setStyle("-fx-background-color: " + color + "; -fx-text-fill: white;"
                + " -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 9 20; -fx-cursor: hand;");
    }

    private boolean save() {
        if (taskBox.getValue() == null) {
            errorLabel.setText("Önce bir görev eklemelisin.");
            return false;
        }
        int minutes;
        try {
            minutes = Integer.parseInt(minutesField.getText().trim());
        } catch (NumberFormatException e) {
            minutes = 0;
        }
        if (minutes < 1 || minutes > MAX_MINUTES) {
            errorLabel.setText("Süre 1 ile " + MAX_MINUTES + " arasında bir sayı olmalı.");
            return false;
        }
        if (!ProgressService.getInstance().addSession(taskBox.getValue(), minutes, noteField.getText())) {
            errorLabel.setText("Kaydedilemedi. Notta ; karakteri kullanma.");
            return false;
        }
        return true;
    }
}
