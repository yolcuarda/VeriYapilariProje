package screens;

import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;
import models.Goal;
import models.Task;
import services.GoalService;
import services.ProgressService;

// "Bugün şu göreve 45 dakika çalıştım" penceresi.
// Üç alanlık kısa bir form olduğu için ayrı ekran yerine pencere tercih edildi.
public class StudySessionDialog extends ThemedDialog {

    private static final int MAX_MINUTES = 1440;

    private final ComboBox<Task> taskBox = new ComboBox<>();
    private final TextField minutesField = styled(new TextField());
    private final TextField noteField = styled(new TextField());
    private final Label errorLabel = Ui.label("", 12, true, Theme.RED);

    public StudySessionDialog() {
        super("Çalışma Kaydet", "Çalışma süresi ekle.", "Bugünkü emeğini kaydet, ilerlemeni gör.");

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
        taskBox.setStyle(FIELD_STYLE + " -fx-padding: 3 4;");
        minutesField.setPromptText("Örn. 45");
        noteField.setPromptText("Örn. 3. bölüm tekrarı");
        getCard().getChildren().addAll(group("Görev", taskBox), group("Süre (dakika)", minutesField),
                group("Not (isteğe bağlı)", noteField), errorLabel);

        Button save = addButton("Kaydet", ButtonBar.ButtonData.OK_DONE, Theme.PRIMARY);
        addButton("İptal", ButtonBar.ButtonData.CANCEL_CLOSE, Theme.INNER);
        // Hatalı girişte pencere kapanmaz, yazılanlar kaybolmaz
        save.addEventFilter(ActionEvent.ACTION, e -> {
            if (!save()) {
                e.consume();
            }
        });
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
