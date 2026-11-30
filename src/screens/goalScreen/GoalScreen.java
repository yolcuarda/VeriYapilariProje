package screens.goalScreen;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import screens.AppHeader;
import screens.BackButton;
import screens.Sidebar;
import static screens.Theme.AMBER;
import static screens.Theme.BANNER;
import static screens.Theme.BG;
import static screens.Theme.GREEN;
import static screens.Theme.INNER;
import static screens.Theme.MUTED;
import static screens.Theme.PRIMARY;
import static screens.Theme.RED;
import static screens.Theme.TEXT;
import screens.Ui;
import static screens.Ui.label;

// Hedef listesi ve seçili hedefin görev tablosu.
// Hazır koleksiyon (ArrayList, ObservableList...) kullanılmaz: veri düz dizilerde tutulur,
// liste ve tablo VBox / GridPane ile elle çizilir.
public class GoalScreen extends BorderPane {

    // İleride GoalService bağlamak için dinleyici arayüzü
    public interface GoalListener {
        void onGoal(String goalName);
    }

    private static final String HEADER = "#232F5A";
    private static final int MAX_GOAL_LENGTH = 60;
    private static final String[] COLUMNS = {"Görev", "Öncelik", "Son Tarih", "Süre", "Durum"};
    private static final double[] COLUMN_WIDTHS = {34, 14, 18, 14, 20};

    // GEÇİCİ örnek veri: GoalService ve TaskService'ten gelecek
    private String[] goals = {
            "Finale kadar 40 saat Veri Yapıları çalışmak",
            "Java Projesi Geliştirmek",
            "Kişisel Gelişim"
    };

    // tasks[hedef][görev][sütun]
    private String[][][] tasks = {
            {
                    {"Bağlı Liste çalışması", "Yüksek", "20.11.2026", "90 dk", "Bekliyor"},
                    {"Yığın ve Kuyruk örnekleri", "Orta", "22.11.2026", "90 dk", "Devam Ediyor"},
                    {"Hash tablosu tekrarı", "Orta", "25.11.2026", "60 dk", "Bekliyor"},
                    {"İkili arama ağacı", "Acil", "27.11.2026", "120 dk", "Bekliyor"}
            },
            {
                    {"Ekran taslaklarını çizmek", "Yüksek", "30.10.2026", "60 dk", "Tamamlandı"},
                    {"HomeScreen yazmak", "Yüksek", "01.11.2026", "180 dk", "Tamamlandı"},
                    {"GoalScreen yazmak", "Orta", "05.11.2026", "120 dk", "Devam Ediyor"}
            },
            {
                    {"Günlük kitap okuma", "Düşük", "15.11.2026", "30 dk", "Bekliyor"},
                    {"Haftalık değerlendirme", "Düşük", "20.11.2026", "30 dk", "Bekliyor"}
            }
    };

    private int selectedIndex = -1;

    private final VBox goalListBox = new VBox(6);
    private final GridPane taskGrid = new GridPane();
    private final Label tasksTitle = label("Görevler", 17, true, TEXT);
    private final Label tasksSubtitle = label("", 12, false, MUTED);

    private GoalListener onGoalAdded;
    private GoalListener onGoalDeleted;
    private Runnable onAddGoalRequested;

    public GoalScreen() {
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

        if (goals.length > 0) {
            selectedIndex = 0;
        }
        renderGoals();
        renderTasks();
    }

    public void setOnGoalAdded(GoalListener listener) {
        this.onGoalAdded = listener;
    }

    public void setOnGoalDeleted(GoalListener listener) {
        this.onGoalDeleted = listener;
    }

    // "Hedef Ekle"ye basınca açılacak form ekranını Navigator bağlar
    public void setOnAddGoalRequested(Runnable action) {
        this.onAddGoalRequested = action;
    }

    // Yeni hedef formundan dönünce hedefi listeye ekler. Boş veya aynı isimliyse eklemez.
    public boolean addGoal(String name) {
        String clean = name == null ? "" : name.trim();
        if (clean.isEmpty() || goalExists(clean)) {
            return false;
        }
        goals = appendGoal(goals, clean);
        tasks = appendTaskList(tasks, new String[0][]);
        selectGoal(goals.length - 1);
        if (onGoalAdded != null) {
            onGoalAdded.onGoal(clean);
        }
        return true;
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
        Button delete = Ui.button("Hedef Sil", "#F97316");
        add.setMaxWidth(Double.MAX_VALUE);
        delete.setMaxWidth(Double.MAX_VALUE);
        add.setOnAction(e -> {
            if (onAddGoalRequested != null) {
                onAddGoalRequested.run();
            } else {
                handleAddGoal();
            }
        });
        delete.setOnAction(e -> handleDeleteGoal());
        HBox.setHgrow(add, Priority.ALWAYS);
        HBox.setHgrow(delete, Priority.ALWAYS);

        card.getChildren().addAll(scroll, new HBox(10, add, delete));
        return card;
    }

    private VBox createRightCard() {
        VBox card = Ui.card(null);
        card.getChildren().add(new VBox(2, tasksTitle, tasksSubtitle));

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

        card.getChildren().add(scroll);
        return card;
    }

    // ---------- ÇİZİM ----------
    private void renderGoals() {
        goalListBox.getChildren().clear();
        if (goals.length == 0) {
            goalListBox.getChildren().add(label("Henüz hedef yok. \"Hedef Ekle\" ile başla.", 13, false, MUTED));
            return;
        }
        for (int i = 0; i < goals.length; i++) {
            goalListBox.getChildren().add(createGoalRow(i));
        }
    }

    private Label createGoalRow(int index) {
        final int rowIndex = index;
        boolean selected = rowIndex == selectedIndex;
        Label row = new Label(goals[rowIndex]);
        row.setWrapText(true);
        row.setMaxWidth(Double.MAX_VALUE);
        row.setCursor(Cursor.HAND);

        String base = "-fx-text-fill: white; -fx-font-size: 14px;"
                + "-fx-background-radius: 10; -fx-padding: 11 12;";
        if (selected) {
            row.setStyle("-fx-background-color: " + PRIMARY + "; -fx-font-weight: bold;" + base);
        } else {
            Ui.hover(row,
                    "-fx-background-color: transparent;" + base,
                    "-fx-background-color: rgba(255,255,255,0.12);" + base);
        }
        row.setOnMouseClicked(e -> selectGoal(rowIndex));
        return row;
    }

    private void selectGoal(int index) {
        selectedIndex = index;
        renderGoals();
        renderTasks();
    }

    private void renderTasks() {
        taskGrid.getChildren().clear();
        if (selectedIndex < 0 || selectedIndex >= goals.length) {
            tasksTitle.setText("Görevler");
            tasksSubtitle.setText("");
            Label empty = label("Bir hedef seç.", 13, false, MUTED);
            empty.setPadding(new Insets(10));
            taskGrid.add(empty, 0, 0, COLUMNS.length, 1);
            return;
        }

        String[][] list = tasks[selectedIndex];
        tasksTitle.setText(goals[selectedIndex]);
        tasksSubtitle.setText(list.length + " görev");

        for (int c = 0; c < COLUMNS.length; c++) {
            taskGrid.add(createHeaderCell(COLUMNS[c]), c, 0);
        }

        if (list.length == 0) {
            Label empty = label("Bu hedefte görev yok.", 13, false, MUTED);
            empty.setPadding(new Insets(10));
            taskGrid.add(empty, 0, 1, COLUMNS.length, 1);
            return;
        }

        for (int r = 0; r < list.length; r++) {
            for (int c = 0; c < COLUMNS.length; c++) {
                taskGrid.add(createCell(list[r][c], c), c, r + 1);
            }
        }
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
            HBox box = new HBox(Ui.badge(text, priorityColor(text)));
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

    private String priorityColor(String priority) {
        if ("Acil".equals(priority) || "Yüksek".equals(priority)) {
            return RED;
        }
        if ("Orta".equals(priority)) {
            return AMBER;
        }
        return GREEN;
    }

    private String statusColor(String status) {
        if ("Tamamlandı".equals(status)) {
            return GREEN;
        }
        if ("Devam Ediyor".equals(status)) {
            return AMBER;
        }
        return MUTED;
    }

    // ---------- HEDEF EKLE / SİL ----------
    private void handleAddGoal() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Yeni Hedef");
        dialog.setHeaderText("Yeni bir hedef oluştur");
        dialog.setContentText("Hedef adı:");

        dialog.showAndWait().ifPresent(input -> {
            String name = input.trim();
            if (name.isEmpty()) {
                showWarning("Hedef adı boş olamaz.");
                return;
            }
            if (name.length() > MAX_GOAL_LENGTH) {
                showWarning("Hedef adı en fazla " + MAX_GOAL_LENGTH + " karakter olabilir.");
                return;
            }
            if (goalExists(name)) {
                showWarning("Bu isimde bir hedef zaten var.");
                return;
            }

            goals = appendGoal(goals, name);
            tasks = appendTaskList(tasks, new String[0][]);
            selectGoal(goals.length - 1);
            if (onGoalAdded != null) {
                onGoalAdded.onGoal(name);
            }
        });
    }

    private void handleDeleteGoal() {
        if (selectedIndex < 0 || selectedIndex >= goals.length) {
            showWarning("Lütfen silmek için listeden bir hedef seçin.");
            return;
        }

        final int removeIndex = selectedIndex;
        final String removedGoal = goals[removeIndex];

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Hedefi Sil");
        confirm.setHeaderText(null);
        confirm.setContentText("\"" + removedGoal + "\" hedefini ve görevlerini silmek istediğinize emin misiniz?");

        confirm.showAndWait().ifPresent(response -> {
            if (response != ButtonType.OK) {
                return;
            }
            goals = removeGoal(goals, removeIndex);
            tasks = removeTaskList(tasks, removeIndex);

            if (goals.length == 0) {
                selectedIndex = -1;
            } else if (removeIndex < goals.length) {
                selectedIndex = removeIndex;
            } else {
                selectedIndex = goals.length - 1;
            }
            renderGoals();
            renderTasks();

            if (onGoalDeleted != null) {
                onGoalDeleted.onGoal(removedGoal);
            }
        });
    }

    private boolean goalExists(String name) {
        for (int i = 0; i < goals.length; i++) {
            if (goals[i].equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    private void showWarning(String message) {
        Alert warning = new Alert(Alert.AlertType.WARNING);
        warning.setTitle("Uyarı");
        warning.setHeaderText(null);
        warning.setContentText(message);
        warning.showAndWait();
    }

    // ---------- DİZİ YARDIMCILARI (hazır koleksiyon yerine) ----------
    private String[] appendGoal(String[] source, String value) {
        String[] result = new String[source.length + 1];
        for (int i = 0; i < source.length; i++) {
            result[i] = source[i];
        }
        result[source.length] = value;
        return result;
    }

    private String[] removeGoal(String[] source, int index) {
        String[] result = new String[source.length - 1];
        int next = 0;
        for (int i = 0; i < source.length; i++) {
            if (i != index) {
                result[next] = source[i];
                next++;
            }
        }
        return result;
    }

    private String[][][] appendTaskList(String[][][] source, String[][] value) {
        String[][][] result = new String[source.length + 1][][];
        for (int i = 0; i < source.length; i++) {
            result[i] = source[i];
        }
        result[source.length] = value;
        return result;
    }

    private String[][][] removeTaskList(String[][][] source, int index) {
        String[][][] result = new String[source.length - 1][][];
        int next = 0;
        for (int i = 0; i < source.length; i++) {
            if (i != index) {
                result[next] = source[i];
                next++;
            }
        }
        return result;
    }

    // GEÇİCİ: ekranı tek başına denemek için. Main hazır olunca sileceğiz.
    public static class Preview extends Application {
        @Override
        public void start(Stage stage) {
            stage.setTitle("GoalScreen deneme");
            stage.setScene(new Scene(new GoalScreen(), 1150, 720));
            stage.show();
        }
    }
}
