package screens.goalScreen;

import javafx.application.Application;
import javafx.geometry.Insets;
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
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import screens.BackButton;
import static screens.Theme.AMBER;
import static screens.Theme.BANNER;
import static screens.Theme.BG;
import static screens.Theme.CARD;
import static screens.Theme.GREEN;
import static screens.Theme.INNER;
import static screens.Theme.MUTED;
import static screens.Theme.PRIMARY;
import static screens.Theme.RED;
import static screens.Theme.TEXT;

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

    private GoalListener onGoalAdded;
    private GoalListener onGoalDeleted;

    public GoalScreen() {
        setStyle("-fx-background-color: " + BG + "; -fx-font-family: 'Segoe UI';");
        setPadding(new Insets(20));
        setTop(new VBox(10, new BackButton(), createBanner()));
        setCenter(createBody());
        BorderPane.setMargin(getCenter(), new Insets(15, 0, 0, 0));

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

    // ---------- İSKELET ----------
    private VBox createBanner() {
        VBox banner = new VBox(4,
                label("Hedeflerin.", 24, true, TEXT),
                label("\"Büyük hedefler küçük görevlerle biter.\"", 13, false, TEXT));
        banner.setPadding(new Insets(18, 24, 18, 24));
        banner.setStyle("-fx-background-color: " + BANNER + "; -fx-background-radius: 14;");
        return banner;
    }

    private GridPane createBody() {
        GridPane body = new GridPane();
        body.setHgap(15);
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
        VBox card = createCard();
        card.getChildren().add(label("Hedeflerim", 17, true, TEXT));

        goalListBox.setPadding(new Insets(8));
        ScrollPane scroll = new ScrollPane(goalListBox);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: " + INNER + "; -fx-background-color: " + INNER
                + "; -fx-background-radius: 10;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        Button add = createButton("Hedef Ekle", PRIMARY);
        Button delete = createButton("Hedef Sil", "#F97316");
        add.setOnAction(e -> handleAddGoal());
        delete.setOnAction(e -> handleDeleteGoal());
        HBox.setHgrow(add, Priority.ALWAYS);
        HBox.setHgrow(delete, Priority.ALWAYS);

        card.getChildren().addAll(scroll, new HBox(10, add, delete));
        return card;
    }

    private VBox createRightCard() {
        VBox card = createCard();
        card.getChildren().add(tasksTitle);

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
                + "; -fx-background-radius: 10;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        card.getChildren().add(scroll);
        return card;
    }

    // ---------- ÇİZİM ----------
    // Sol taraftaki hedef listesini baştan çizer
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
        row.setStyle("-fx-background-color: " + (selected ? PRIMARY : "transparent") + ";"
                + "-fx-text-fill: white; -fx-font-size: 14px;"
                + "-fx-background-radius: 8; -fx-padding: 10;");
        row.setOnMouseClicked(e -> selectGoal(rowIndex));
        return row;
    }

    private void selectGoal(int index) {
        selectedIndex = index;
        renderGoals();
        renderTasks();
    }

    // Sağ taraftaki görev tablosunu baştan çizer
    private void renderTasks() {
        taskGrid.getChildren().clear();
        if (selectedIndex < 0 || selectedIndex >= goals.length) {
            tasksTitle.setText("Görevler");
            Label empty = label("Bir hedef seç.", 13, false, MUTED);
            empty.setPadding(new Insets(10));
            taskGrid.add(empty, 0, 0, COLUMNS.length, 1);
            return;
        }

        tasksTitle.setText("Görevler: " + goals[selectedIndex]);

        for (int c = 0; c < COLUMNS.length; c++) {
            taskGrid.add(createCell(COLUMNS[c], HEADER, MUTED, true), c, 0);
        }

        String[][] list = tasks[selectedIndex];
        if (list.length == 0) {
            Label empty = label("Bu hedefte görev yok.", 13, false, MUTED);
            empty.setPadding(new Insets(10));
            taskGrid.add(empty, 0, 1, COLUMNS.length, 1);
            return;
        }

        for (int r = 0; r < list.length; r++) {
            for (int c = 0; c < COLUMNS.length; c++) {
                String textColor = "white";
                boolean bold = false;
                if (c == 1) {
                    textColor = priorityColor(list[r][c]);
                    bold = true;
                }
                taskGrid.add(createCell(list[r][c], INNER, textColor, bold), c, r + 1);
            }
        }
    }

    private Label createCell(String text, String background, String textColor, boolean bold) {
        Label cell = new Label(text);
        cell.setWrapText(true);
        cell.setMaxWidth(Double.MAX_VALUE);
        cell.setMaxHeight(Double.MAX_VALUE);
        cell.setStyle("-fx-background-color: " + background + ";"
                + "-fx-text-fill: " + textColor + ";"
                + "-fx-font-size: 13px; -fx-padding: 9;"
                + (bold ? "-fx-font-weight: bold;" : ""));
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

    // ---------- YARDIMCI METOTLAR ----------
    private Label label(String text, int size, boolean bold, String color) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: " + color + "; -fx-font-size: " + size + "px;"
                + (bold ? "-fx-font-weight: bold;" : ""));
        return l;
    }

    private VBox createCard() {
        VBox card = new VBox(10);
        card.setPadding(new Insets(16));
        card.setStyle("-fx-background-color: " + CARD + "; -fx-background-radius: 14;");
        return card;
    }

    private Button createButton(String text, String color) {
        Button b = new Button(text);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setCursor(Cursor.HAND);
        b.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white;"
                + "-fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 9 16;");
        b.setOnMouseEntered(e -> b.setOpacity(0.88));
        b.setOnMouseExited(e -> b.setOpacity(1.0));
        return b;
    }

    // GEÇİCİ: ekranı tek başına denemek için. Main hazır olunca sileceğiz.
    public static class Preview extends Application {
        @Override
        public void start(Stage stage) {
            stage.setTitle("GoalScreen deneme");
            stage.setScene(new Scene(new GoalScreen(), 1000, 650));
            stage.show();
        }
    }
}
