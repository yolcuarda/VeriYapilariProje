package screens;

import datastructures.MyHashMap;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;
import models.Goal;
import models.StudySession;
import models.Task;
import services.GoalService;
import services.ProgressService;
import utils.DateUtils;

// "Bugün şu göreve 45 dakika çalıştım" penceresi.
// Üç alanlık kısa bir form olduğu için ayrı ekran yerine pencere tercih edildi.
public class StudySessionDialog extends ThemedDialog {

    private final ComboBox<Task> taskBox = new ComboBox<>();
    private final MyHashMap<Task, String> taskLabels = new MyHashMap<>();
    private final TextField minutesField = styled(new TextField());
    private final TextField noteField = styled(new TextField());
    private final Label errorLabel = Ui.label("", 12, true, Theme.RED);
    private final Label successLabel = Ui.label("", 12, true, Theme.GREEN);

    public StudySessionDialog() {
        super("Çalışma Kaydet", "Çalışma süresi ekle.", "Bugünkü emeğini kaydet, ilerlemeni gör.");

        for (Goal goal : GoalService.getInstance().listGoals()) {
            for (Task task : goal.getTasks()) {
                taskBox.getItems().add(task);
                taskLabels.put(task, task.getTitle() + " (" + goal.getTitle() + " • " + task.getStartTime() + ")");
            }
        }
        // İki görevin adı aynı olabilir; kutu yazı değil görevin kendisini tutar, hedef ve saatle ayırt edilir
        taskBox.setConverter(new StringConverter<Task>() {
            @Override
            public String toString(Task task) {
                if (task == null) {
                    return "";
                }
                String label = taskLabels.get(task);
                return label == null ? task.getTitle() : label;
            }

            @Override
            public Task fromString(String text) {
                return null;
            }
        });
        taskBox.getSelectionModel().selectFirst();
        taskBox.setMaxWidth(Double.MAX_VALUE);
        taskBox.setStyle(FIELD_STYLE + " -fx-padding: 3 4;");
        InputFormat.integer(minutesField, 4);
        minutesField.setPromptText("Örn. 45");
        noteField.setPromptText("Örn. 3. bölüm tekrarı");
        errorLabel.setWrapText(true);
        getCard().getChildren().addAll(group("Görev", taskBox), group("Süre (dakika)", minutesField),
                group("Not (isteğe bağlı)", noteField), errorLabel, successLabel);

        Button delete = addButton("Son kaydı sil", ButtonBar.ButtonData.LEFT, Theme.RED);
        delete.addEventFilter(ActionEvent.ACTION, e -> {
            deleteLast();
            e.consume();
        });
        Button save = addButton("Kaydet", ButtonBar.ButtonData.OK_DONE, Theme.PRIMARY);
        save.setDefaultButton(true);
        addButton("İptal", ButtonBar.ButtonData.CANCEL_CLOSE, Theme.INNER);
        // Hatalı girişte pencere kapanmaz, yazılanlar kaybolmaz
        save.addEventFilter(ActionEvent.ACTION, e -> {
            if (!save()) {
                e.consume();
            }
        });
    }

    private void deleteLast() {
        errorLabel.setText("");
        successLabel.setText("");
        Task task = taskBox.getValue();
        if (task == null) {
            errorLabel.setText("Önce bir görev eklemelisin.");
            return;
        }
        if (!task.getSessions().isEmpty()) {
            StudySession last = task.getSessions().get(task.getSessions().size() - 1);
            String question = DateUtils.format(last.getDate()) + " tarihli " + Ui.duration(last.getMinutes())
                    + " kaydı silinsin mi?";
            if (!ThemedDialog.confirm("Kaydı Sil", question, "Sil", Theme.RED)) {
                return;
            }
        }
        ProgressService.Result result = ProgressService.getInstance().removeLastSession(task);
        if (result == ProgressService.Result.SESSION_DELETED) {
            successLabel.setText(result.getMessage());
        } else {
            errorLabel.setText(result.getMessage());
        }
    }

    private boolean save() {
        successLabel.setText("");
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
        Task task = taskBox.getValue();
        ProgressService progress = ProgressService.getInstance();
        int remaining = progress.getRemainingMinutes(task);
        if (minutes > remaining && minutes <= ProgressService.MAX_DAILY_MINUTES
                && !ThemedDialog.confirm("Süre aşılıyor", "Bu görevin planlanan süresi "
                        + Ui.duration(task.getEstimatedMinutes()) + ", kalan " + Ui.duration(remaining)
                        + ". Planlanandan fazla çalışmış olarak kaydedilsin mi?", "Kaydet", Theme.AMBER)) {
            return false;
        }
        ProgressService.Result result = progress.recordSession(task, minutes, noteField.getText());
        if (result != ProgressService.Result.SUCCESS) {
            errorLabel.setText(result.getMessage());
            return false;
        }
        return true;
    }
}
