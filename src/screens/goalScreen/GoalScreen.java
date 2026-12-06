package screens.goalScreen;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;
import java.time.LocalDateTime;
import models.Goal;
import models.Task;
import models.TaskStatus;
import screens.AppHeader;
import screens.BackButton;
import screens.Navigator;
import screens.Sidebar;
import screens.StudySessionDialog;
import static screens.Theme.AMBER;
import static screens.Theme.BANNER;
import static screens.Theme.BG;
import static screens.Theme.GREEN;
import static screens.Theme.INNER;
import static screens.Theme.MUTED;
import static screens.Theme.PRIMARY;
import static screens.Theme.RED;
import static screens.Theme.TEXT;
import screens.ThemedDialog;
import screens.Ui;
import static screens.Ui.label;
import services.GoalService;
import services.ProgressService;
import services.TaskService;
import utils.DateUtils;

// Hedef listesi ve seçili hedefin görev tablosu.
// Veri ekranda saklanmaz: her çizimde servisten okunur, böylece gösterilen hep gerçek kayıttır.
// Liste ve tablo VBox / GridPane ile elle çizilir.
public class GoalScreen extends BorderPane {

    private static final String HEADER = "#232F5A";
    private static final String[] COLUMNS = {"Görev", "Öncelik", "Son Tarih", "Süre", "Durum"};
    private static final double[] COLUMN_WIDTHS = {27, 18, 18, 14, 23};

    private Goal selected;

    private final VBox goalListBox = new VBox(6);
    private final GridPane taskGrid = new GridPane();
    private final Label tasksTitle = label("Görevler", 17, true, TEXT);
    private final Label tasksSubtitle = label("", 12, false, MUTED);

    private final Label messageLabel = label("", 12, true, MUTED);

    private Runnable onAddGoalRequested;

    // selected null ise ilk hedef seçilir
    public GoalScreen(Goal selected) {
        setStyle("-fx-background-color: " + BG + "; -fx-font-family: 'Segoe UI';");
        setLeft(new Sidebar("goals"));

        GridPane body = createBody();
        HBox backRow = new HBox(new BackButton());
        backRow.setAlignment(Pos.CENTER_LEFT);
        VBox main = new VBox(16, new AppHeader(), backRow, createBanner(), body);
        VBox.setVgrow(body, Priority.ALWAYS);
        main.setPadding(new Insets(18, 22, 22, 22));

        ScrollPane scroll = new ScrollPane(main);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        setCenter(scroll);

        this.selected = selected;
        selectFirstIfMissing();
        renderGoals();
        renderTasks();
    }

    // "Hedef Ekle"ye basınca açılacak form ekranını Navigator bağlar
    public void setOnAddGoalRequested(Runnable action) {
        this.onAddGoalRequested = action;
    }

    // Formdan dönünce aynı hedef açık kalsın diye Navigator okur
    public Goal getSelected() {
        return selected;
    }

    // Seçili hedef silinmişse ekran boşta kalmasın
    private void selectFirstIfMissing() {
        if (!GoalService.getInstance().listGoals().contains(selected)) {
            selected = GoalService.getInstance().listGoals().isEmpty()
                    ? null : GoalService.getInstance().listGoals().get(0);
        }
    }

    // ---------- İSKELET ----------
    private VBox createBanner() {
        VBox banner = new VBox(5,
                label("Hedeflerin.", 26, true, TEXT),
                label("\"Büyük hedefler küçük görevlerle biter.\"", 13, false, "#FFE9D6"));
        banner.setPadding(new Insets(20, 26, 20, 26));
        banner.setStyle("-fx-background-color: " + BANNER + "; -fx-background-radius: 18;");
        return banner;
    }

    private GridPane createBody() {
        GridPane body = new GridPane();
        body.setHgap(16);
        ColumnConstraints left = new ColumnConstraints();
        left.setPercentWidth(33);
        ColumnConstraints right = new ColumnConstraints();
        right.setPercentWidth(67);
        body.getColumnConstraints().addAll(left, right);
        RowConstraints row = new RowConstraints();
        row.setVgrow(Priority.ALWAYS);
        body.getRowConstraints().add(row);

        body.add(createLeftCard(), 0, 0);
        body.add(createRightCard(), 1, 0);
        return body;
    }

    private VBox createLeftCard() {
        VBox card = Ui.card("Hedeflerim");

        goalListBox.setPadding(new Insets(8));
        ScrollPane scroll = new ScrollPane(goalListBox);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: " + INNER + "; -fx-background-color: " + INNER
                + "; -fx-background-radius: 12;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        Button add = Ui.button("+ Hedef Ekle", PRIMARY);
        Button edit = Ui.button("Düzenle", "#2F4A7A");
        Button delete = Ui.button("Hedef Sil", "#F97316");
        add.setMaxWidth(Double.MAX_VALUE);
        edit.setMaxWidth(Double.MAX_VALUE);
        delete.setMaxWidth(Double.MAX_VALUE);
        add.setOnAction(e -> {
            if (onAddGoalRequested != null) {
                onAddGoalRequested.run();
            }
        });
        edit.setOnAction(e -> handleEditGoal());
        delete.setOnAction(e -> handleDeleteGoal());
        HBox.setHgrow(edit, Priority.ALWAYS);
        HBox.setHgrow(delete, Priority.ALWAYS);

        card.getChildren().addAll(scroll, add, new HBox(10, edit, delete));
        return card;
    }

    private VBox createRightCard() {
        VBox card = Ui.card(null);
        tasksTitle.setWrapText(true);
        card.getChildren().add(new VBox(2, tasksTitle, tasksSubtitle,
                label("Düzenlemek için göreve, ilerletmek için duruma tıkla.", 12, false, MUTED)));

        taskGrid.setHgap(2);
        taskGrid.setVgap(2);
        for (int i = 0; i < COLUMN_WIDTHS.length; i++) {
            ColumnConstraints c = new ColumnConstraints();
            c.setPercentWidth(COLUMN_WIDTHS[i]);
            taskGrid.getColumnConstraints().add(c);
        }

        ScrollPane scroll = new ScrollPane(taskGrid);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: " + INNER + "; -fx-background-color: " + INNER
                + "; -fx-background-radius: 12;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        Button add = Ui.button("+ Görev Ekle", PRIMARY);
        add.setOnAction(e -> {
            if (GoalService.getInstance().listGoals().isEmpty()) {
                ThemedDialog.warn("Önce bir hedef eklemelisin.");
                return;
            }
            Navigator.openTaskAdd(getScene(), selected);
        });
        Button addStudy = Ui.button("+ Süre Ekle", "#2F4A7A");
        addStudy.setOnAction(e -> {
            if (GoalService.getInstance().listGoals().isEmpty()) {
                ThemedDialog.warn("Önce bir hedef eklemelisin.");
                return;
            }
            new StudySessionDialog().showAndWait();
            renderTasks();
        });
        Button undo = Ui.button("↶ Geri Al", "#F97316");
        undo.setOnAction(e -> showResult(TaskService.getInstance().undo()));
        HBox actions = new HBox(10, add, addStudy, undo, messageLabel);
        actions.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(scroll, actions);
        return card;
    }

    // ---------- ÇİZİM ----------
    private void renderGoals() {
        goalListBox.getChildren().clear();
        for (Goal goal : GoalService.getInstance().listGoals()) {
            goalListBox.getChildren().add(createGoalRow(goal));
        }
        if (goalListBox.getChildren().isEmpty()) {
            goalListBox.getChildren().add(label("Henüz hedef yok. \"Hedef Ekle\" ile başla.", 13, false, MUTED));
        }
    }

    private Label createGoalRow(Goal goal) {
        Label row = new Label(goal.getTitle());
        row.setWrapText(true);
        row.setMaxWidth(Double.MAX_VALUE);
        row.setCursor(Cursor.HAND);

        String base = "-fx-text-fill: white; -fx-font-size: 14px;"
                + "-fx-background-radius: 10; -fx-padding: 11 12;";
        if (goal == selected) {
            row.setStyle("-fx-background-color: " + PRIMARY + "; -fx-font-weight: bold;" + base);
        } else {
            Ui.hover(row,
                    "-fx-background-color: transparent;" + base,
                    "-fx-background-color: rgba(255,255,255,0.12);" + base);
        }
        row.setOnMouseClicked(e -> selectGoal(goal));
        return row;
    }

    private void selectGoal(Goal goal) {
        selected = goal;
        renderGoals();
        renderTasks();
    }

    private void renderTasks() {
        taskGrid.getChildren().clear();
        if (selected == null) {
            tasksTitle.setText("Görevler");
            tasksSubtitle.setText("");
            Label empty = label("Bir hedef seç.", 13, false, MUTED);
            empty.setPadding(new Insets(10));
            taskGrid.add(empty, 0, 0, COLUMNS.length, 1);
            return;
        }

        ProgressService progress = ProgressService.getInstance();
        tasksTitle.setText(selected.getTitle());
        tasksSubtitle.setText(selected.getTasks().size() + " görev  •  %" + progress.getCompletionPercent(selected)
                + "  •  Çalışılan: " + Ui.duration(progress.getStudiedMinutes(selected))
                + " / " + Ui.duration(selected.getTargetMinutes()));

        for (int c = 0; c < COLUMNS.length; c++) {
            taskGrid.add(createHeaderCell(COLUMNS[c]), c, 0);
        }

        if (selected.getTasks().isEmpty()) {
            Label empty = label("Bu hedefte görev yok.", 13, false, MUTED);
            empty.setPadding(new Insets(10));
            taskGrid.add(empty, 0, 1, COLUMNS.length, 1);
            return;
        }

        int row = 1;
        LocalDateTime now = LocalDateTime.now();
        for (Task task : selected.getTasks()) {
            String status = task.getStatus().getLabel();
            if (task.getStatus() == TaskStatus.DEVAM_EDIYOR && task.isOverdue(now)) {
                status += " (Gecikti)";
            }
            String[] cells = {task.getTitle(), task.getPriority().getLabel(), DateUtils.format(task.getDueDate()),
                    Ui.duration(task.getEstimatedMinutes()), status};
            for (int c = 0; c < cells.length; c++) {
                Region cell = createCell(cells[c], c);
                cell.setCursor(Cursor.HAND);
                boolean statusCell = c == cells.length - 1;
                cell.setOnMouseClicked(e -> {
                    if (statusCell) {
                        showResult(TaskService.getInstance().setStatus(task, nextStatus(task.getStatus())));
                    } else {
                        Navigator.openTaskEdit(getScene(), task);
                    }
                });
                taskGrid.add(cell, c, row);
            }
            row++;
        }
    }

    // Tek tıkla ilerlesin diye durumlar sırayla döner. Geciken görev doğrudan tamamlanabilir.
    private static TaskStatus nextStatus(TaskStatus status) {
        if (status == TaskStatus.BEKLIYOR || status == TaskStatus.GECIKTI) {
            return TaskStatus.DEVAM_EDIYOR;
        }
        return status == TaskStatus.TAMAMLANDI ? TaskStatus.BEKLIYOR : TaskStatus.TAMAMLANDI;
    }

    private void showResult(TaskService.Result result) {
        messageLabel.setText(result.getMessage());
        selectFirstIfMissing();
        renderGoals();
        renderTasks();
    }

    private Label createHeaderCell(String text) {
        Label header = new Label(text);
        header.setMaxWidth(Double.MAX_VALUE);
        header.setStyle("-fx-background-color: " + HEADER + "; -fx-text-fill: " + MUTED + ";"
                + "-fx-font-size: 12px; -fx-font-weight: bold; -fx-padding: 10 9;");
        return header;
    }

    // Öncelik sütunu rozet, durum sütunu renkli noktalı yazı, diğerleri düz yazı
    private Region createCell(String text, int column) {
        if (column == 1) {
            HBox box = new HBox(Ui.badge(text, Ui.priorityColor(text)));
            box.setAlignment(Pos.CENTER_LEFT);
            box.setPadding(new Insets(7, 9, 7, 9));
            box.setMaxWidth(Double.MAX_VALUE);
            box.setMaxHeight(Double.MAX_VALUE);
            box.setStyle("-fx-background-color: " + INNER + ";");
            return box;
        }

        String shown = text;
        String color = "white";
        if (column == 4) {
            shown = "● " + text;
            color = statusColor(text);
        }
        Label cell = new Label(shown);
        cell.setWrapText(true);
        cell.setMaxWidth(Double.MAX_VALUE);
        cell.setMaxHeight(Double.MAX_VALUE);
        cell.setStyle("-fx-background-color: " + INNER + "; -fx-text-fill: " + color + ";"
                + "-fx-font-size: 13px; -fx-padding: 9;");
        return cell;
    }

    private String statusColor(String status) {
        if ("Tamamlandı".equals(status)) {
            return GREEN;
        }
        if (status.contains("Gecikti")) {
            return RED;
        }
        if ("Devam Ediyor".equals(status)) {
            return AMBER;
        }
        return MUTED;
    }

    private void handleEditGoal() {
        if (selected == null) {
            ThemedDialog.warn("Lütfen düzenlemek için listeden bir hedef seçin.");
            return;
        }
        Navigator.openGoalEdit(getScene(), selected);
    }

    // ---------- HEDEF SİL ----------
    private void handleDeleteGoal() {
        if (selected == null) {
            ThemedDialog.warn("Lütfen silmek için listeden bir hedef seçin.");
            return;
        }

        if (!ThemedDialog.confirm("Hedefi sil.", "\"" + selected.getTitle()
                + "\" hedefi ve bütün görevleri silinsin mi? Bu işlem geri alınamaz.", "Sil", RED)) {
            return;
        }
        GoalService.Result result = GoalService.getInstance().deleteGoal(selected);
        if (result != GoalService.Result.DELETED) {
            ThemedDialog.warn(result.getMessage());
            return;
        }
        selectFirstIfMissing();
        renderGoals();
        renderTasks();
    }
}
