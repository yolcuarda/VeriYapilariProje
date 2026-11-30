package screens.homeScreen;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;
import javafx.stage.Stage;
import screens.AppHeader;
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

// Ana sayfa: karşılama bandı, bugünün planı, en acil görev, hızlı erişim,
// güncellenebilir genel ilerleme ve son aktiviteler. Renkler Theme'den gelir.
// Veriler GEÇİCİ örnek; servisler hazır olunca StudyPlanService, TaskService ve
// ProgressService'ten gelecek. Hazır koleksiyon ve Math kullanılmaz.
public class HomeScreen extends BorderPane {

    // Bir görev işaretlenince servise haber vermek için (servis bağlanınca kullanılır)
    public interface TaskToggleListener {
        void onToggle(int taskIndex, boolean done);
    }

    private interface ActionSource {
        Runnable current();
    }

    private static final double PI = 3.141592653589793;
    private static final int MAX_ACTIVITIES = 4;
    private static final String[] GOAL_COLORS = {PRIMARY, GREEN, AMBER};

    // GEÇİCİ örnek veri: StudyPlanService'ten gelecek
    private static final String[] PLAN_NAMES = {
            "Veri Yapıları - Bağlı Liste çalışması",
            "Yığın ve Kuyruk örnekleri",
            "Kütüphane ödevi (rapor taslağı)",
            "Günlük değerlendirme"
    };
    private static final String[] PLAN_TIMES = {"09:00 - 10:30", "11:00 - 12:30", "14:00 - 16:00", "16:30 - 17:00"};
    private static final String[] PLAN_PRIORITIES = {"Yüksek", "Orta", "Orta", "Düşük"};

    private final boolean[] planDone = {true, false, false, false};

    // GEÇİCİ örnek veri: ProgressService'ten gelecek
    private final String[] progressNames = {"Veri Yapıları", "Proje Geliştirme", "Diğer"};
    private final int[] progressPercents = {60, 30, 20};

    private final VBox progressBody = new VBox(12);
    private final VBox activityBox = new VBox(10);

    private Runnable onGoToUrgentTask;
    private Runnable onNewGoal;
    private Runnable onAddTask;
    private Runnable onOpenTimer;
    private Runnable onOpenProgress;
    private TaskToggleListener taskToggleListener;

    private Button urgentTaskButton;
    private Button newGoalButton;
    private Button addTaskButton;
    private Button timerButton;
    private Button progressButton;

    public HomeScreen() {
        setStyle("-fx-background-color: " + BG + "; -fx-font-family: 'Segoe UI';");
        setLeft(new Sidebar("home"));

        GridPane body = createBody();
        VBox main = new VBox(16, new AppHeader(), createBanner(), body);
        VBox.setVgrow(body, Priority.ALWAYS);
        main.setPadding(new Insets(18, 22, 22, 22));

        ScrollPane scroll = new ScrollPane(main);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        setCenter(scroll);

        addActivity("Profil güncellendi", "1 gün önce");
        addActivity("Hedef oluşturuldu: Veri Yapıları", "5 saat önce");
        addActivity("Yığın ve Kuyruk görevi eklendi", "2 saat önce");
        refreshDemoProgress();
        setupButtonActions();
    }

    // ---------- DIŞARIDAN BAĞLANAN EYLEMLER ----------
    public void setOnGoToUrgentTask(Runnable action) {
        this.onGoToUrgentTask = action;
    }

    public void setOnNewGoal(Runnable action) {
        this.onNewGoal = action;
    }

    public void setOnAddTask(Runnable action) {
        this.onAddTask = action;
    }

    public void setOnOpenTimer(Runnable action) {
        this.onOpenTimer = action;
    }

    public void setOnOpenProgress(Runnable action) {
        this.onOpenProgress = action;
    }

    public void setOnTaskToggled(TaskToggleListener listener) {
        this.taskToggleListener = listener;
    }

    // ---------- GÜNCELLENEBİLEN KISIMLAR ----------
    // Genel ilerleme halkasını ve hedef çubuklarını yeniden çizer (servis çağırır)
    public void updateProgress(int overallPercent, String[] names, int[] percents) {
        progressBody.getChildren().clear();
        progressBody.getChildren().add(createRing(overallPercent));

        int count = names.length;
        if (percents.length < count) {
            count = percents.length;
        }
        for (int i = 0; i < count; i++) {
            progressBody.getChildren().add(
                    createProgressItem(names[i], percents[i], GOAL_COLORS[i % GOAL_COLORS.length]));
        }
    }

    // Son aktiviteler listesinin başına yeni satır ekler, en fazla 4 satır tutar
    public void addActivity(String text, String time) {
        activityBox.getChildren().add(0, createActivity(text, time));
        while (activityBox.getChildren().size() > MAX_ACTIVITIES) {
            activityBox.getChildren().remove(activityBox.getChildren().size() - 1);
        }
    }

    // Bir görev işaretlenince çalışır
    private void taskToggled(int index, boolean done) {
        planDone[index] = done;
        if (taskToggleListener != null) {
            taskToggleListener.onToggle(index, done);
            return;
        }
        // GEÇİCİ gösterim: ProgressService bağlanana kadar bugünün tamamlanma oranı gösterilir
        refreshDemoProgress();
        addActivity((done ? "Görev tamamlandı: " : "Görev geri alındı: ") + PLAN_NAMES[index], "şimdi");
    }

    // GEÇİCİ: ekran hesap yapmamalı; bu oran servis hazır olunca ProgressService'ten gelecek
    private void refreshDemoProgress() {
        int completed = 0;
        for (int i = 0; i < planDone.length; i++) {
            if (planDone[i]) {
                completed++;
            }
        }
        updateProgress(completed * 100 / planDone.length, progressNames, progressPercents);
    }

    // Bağlanmamış butonlar hata vermez, sadece konsola yazar
    private void setupButtonActions() {
        bind(urgentTaskButton, () -> onGoToUrgentTask, "Göreve Git");
        bind(newGoalButton, () -> onNewGoal, "Yeni Hedef");
        bind(addTaskButton, () -> onAddTask, "Görev Ekle");
        bind(timerButton, () -> onOpenTimer, "Zamanlayıcı");
        bind(progressButton, () -> onOpenProgress, "Detaylı İlerleme");
    }

    private void bind(Button button, ActionSource action, String name) {
        button.setOnAction(e -> {
            Runnable r = action.current();
            if (r != null) {
                r.run();
            } else {
                System.out.println(name + " tıklandı -> yönlendirme henüz bağlanmadı.");
            }
        });
    }

    // ---------- BANNER ----------
    private StackPane createBanner() {
        Region background = new Region();
        background.setStyle("-fx-background-color: " + BANNER + ";");

        Pane scenery = createScenery();
        StackPane.setAlignment(scenery, Pos.BOTTOM_RIGHT);

        VBox texts = new VBox(6,
                label(greeting(), 13, false, "#FFE9D6"),
                label("Hedeflerine giden yol", 28, true, TEXT),
                label("planla başla.", 28, true, TEXT),
                label("\"Küçük adımlar, büyük sonuçlar doğurur.\"", 13, false, "#FFE9D6"));
        texts.setPadding(new Insets(22, 28, 22, 28));
        texts.setAlignment(Pos.CENTER_LEFT);

        StackPane banner = new StackPane(background, scenery, texts);
        StackPane.setAlignment(texts, Pos.CENTER_LEFT);
        banner.setMinHeight(170);
        banner.setPrefHeight(170);

        Rectangle clip = new Rectangle();
        clip.setArcWidth(36);
        clip.setArcHeight(36);
        clip.widthProperty().bind(banner.widthProperty());
        clip.heightProperty().bind(banner.heightProperty());
        banner.setClip(clip);
        return banner;
    }

    // Sade dağ manzarası: iki dağ sırası, güneş ve tepede küçük bir yürüyüşçü
    private Pane createScenery() {
        Pane scenery = new Pane();
        scenery.setPrefSize(430, 170);
        scenery.setMinSize(430, 170);
        scenery.setMaxSize(430, 170);
        scenery.setMouseTransparent(true);

        Circle sun = new Circle(330, 62, 20, Color.web("#FFC38A", 0.85));

        Polygon far = new Polygon(0, 170, 60, 84, 112, 116, 184, 46, 256, 108, 326, 72, 430, 124, 430, 170);
        far.setFill(Color.web("#1E1B4B", 0.45));

        Polygon near = new Polygon(0, 170, 92, 120, 162, 142, 244, 98, 336, 140, 430, 112, 430, 170);
        near.setFill(Color.web("#0F172A", 0.55));

        Circle head = new Circle(184, 34, 4.5, Color.web("#0F172A", 0.9));
        Rectangle body = new Rectangle(180.5, 39, 7, 14);
        body.setFill(Color.web("#0F172A", 0.9));

        scenery.getChildren().addAll(sun, far, near, head, body);
        return scenery;
    }

    private String greeting() {
        String name = Sidebar.currentName();
        return "Misafir".equals(name) ? "Hoş geldin!" : "Merhaba, " + name + "!";
    }

    // ---------- GÖVDE ----------
    private GridPane createBody() {
        GridPane body = new GridPane();
        body.setHgap(16);

        double[] widths = {38, 31, 31};
        for (int i = 0; i < widths.length; i++) {
            ColumnConstraints c = new ColumnConstraints();
            c.setPercentWidth(widths[i]);
            body.getColumnConstraints().add(c);
        }

        RowConstraints r = new RowConstraints();
        r.setVgrow(Priority.ALWAYS);
        body.getRowConstraints().add(r);

        body.add(createPlanCard(), 0, 0);
        body.add(createMiddleColumn(), 1, 0);
        body.add(createRightColumn(), 2, 0);
        return body;
    }

    private VBox createPlanCard() {
        VBox card = Ui.card(null);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox head = new HBox(10, label("Bugünün Planı", 17, true, TEXT), spacer,
                label(AppHeader.todayText(), 12, false, MUTED));
        head.setAlignment(Pos.CENTER_LEFT);
        card.getChildren().add(head);

        for (int i = 0; i < PLAN_NAMES.length; i++) {
            card.getChildren().add(createTaskRow(i));
        }
        return card;
    }

    private VBox createMiddleColumn() {
        VBox col = new VBox(16);

        // GEÇİCİ örnek veri: TaskService'ten gelecek
        VBox urgent = Ui.card("En Acil Görev");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label urgentName = label("Yığın ve Kuyruk örnekleri", 15, true, TEXT);
        urgentName.setWrapText(true);
        HBox top = new HBox(10, urgentName, spacer, Ui.badge("Orta", AMBER));
        top.setAlignment(Pos.CENTER_LEFT);

        urgentTaskButton = Ui.button("Göreve Git", PRIMARY);
        urgentTaskButton.setMaxWidth(Double.MAX_VALUE);

        VBox inner = new VBox(12, top, label("Bugün • 11:00 - 12:30", 12, false, MUTED), urgentTaskButton);
        inner.setPadding(new Insets(14));
        inner.setStyle("-fx-background-color: " + INNER + "; -fx-background-radius: 12;");
        urgent.getChildren().add(inner);

        VBox quick = Ui.card("Hızlı Erişim");
        newGoalButton = createTile("+", "Yeni Hedef");
        addTaskButton = createTile("✓", "Görev Ekle");
        timerButton = createTile("◷", "Zamanlayıcı");
        quick.getChildren().add(new HBox(10, newGoalButton, addTaskButton, timerButton));

        VBox.setVgrow(urgent, Priority.ALWAYS);
        VBox.setVgrow(quick, Priority.ALWAYS);
        col.getChildren().addAll(urgent, quick);
        return col;
    }

    private VBox createRightColumn() {
        VBox col = new VBox(16);

        VBox progress = Ui.card("Genel İlerleme");
        progressButton = Ui.button("Detaylı İlerleme  →", "#F97316");
        progressButton.setMaxWidth(Double.MAX_VALUE);
        progress.getChildren().addAll(progressBody, progressButton);

        VBox activity = Ui.card("Son Aktiviteler");
        activity.getChildren().add(activityBox);

        VBox.setVgrow(progress, Priority.ALWAYS);
        col.getChildren().addAll(progress, activity);
        return col;
    }

    // ---------- PARÇALAR ----------
    private Button createTile(String symbol, String text) {
        VBox box = new VBox(6, label(symbol, 24, true, PRIMARY), label(text, 12, true, TEXT));
        box.setAlignment(Pos.CENTER);

        Button tile = new Button();
        tile.setGraphic(box);
        tile.setCursor(Cursor.HAND);
        tile.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(tile, Priority.ALWAYS);
        String base = " -fx-background-radius: 14; -fx-padding: 16 6;";
        Ui.hover(tile,
                "-fx-background-color: " + INNER + ";" + base,
                "-fx-background-color: #3A4A82;" + base);
        return tile;
    }

    private HBox createTaskRow(int index) {
        final int taskIndex = index;
        boolean done = planDone[taskIndex];

        CheckBox check = new CheckBox();
        check.setSelected(done);
        check.setCursor(Cursor.HAND);

        Label titleLabel = label(PLAN_NAMES[taskIndex], 13, true, done ? MUTED : TEXT);
        titleLabel.setWrapText(true);
        VBox texts = new VBox(2, titleLabel, label(PLAN_TIMES[taskIndex], 12, false, MUTED));

        check.selectedProperty().addListener((obs, wasSelected, isSelected) -> {
            titleLabel.setStyle("-fx-text-fill: " + (isSelected ? MUTED : TEXT)
                    + "; -fx-font-size: 13px; -fx-font-weight: bold;");
            taskToggled(taskIndex, isSelected);
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox row = new HBox(10, check, texts, spacer, Ui.badge(PLAN_PRIORITIES[taskIndex],
                priorityColor(PLAN_PRIORITIES[taskIndex])));
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(11, 12, 11, 10));
        Ui.hover(row,
                "-fx-background-color: " + INNER + "; -fx-background-radius: 12;",
                "-fx-background-color: #34437A; -fx-background-radius: 12;");
        return row;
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

    private VBox createProgressItem(String name, int percent, String color) {
        int safePercent = Ui.clamp(percent);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox head = new HBox(label(name, 12, false, TEXT), spacer, label("%" + safePercent, 12, true, MUTED));
        return new VBox(4, head, Ui.bar(safePercent, color, 10));
    }

    private HBox createActivity(String text, String time) {
        Circle dot = new Circle(4, Color.web(PRIMARY));
        VBox texts = new VBox(2, label(text, 12, false, TEXT), label(time, 11, false, MUTED));
        HBox row = new HBox(10, dot, texts);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    // Yuvarlak ilerleme halkası: kesikli çizgi uzunluğu = çevre x yüzde
    private StackPane createRing(int percent) {
        int safePercent = Ui.clamp(percent);

        double radius = 48;
        double strokeWidth = 10;

        Circle track = new Circle(radius);
        track.setFill(Color.TRANSPARENT);
        track.setStroke(Color.web(INNER));
        track.setStrokeWidth(strokeWidth);

        Circle progress = new Circle(radius);
        progress.setFill(Color.TRANSPARENT);
        progress.setStroke(Color.web(GREEN));
        progress.setStrokeWidth(strokeWidth);
        progress.setStrokeLineCap(StrokeLineCap.ROUND);

        double circumference = 2 * PI * radius;
        double progressLength = circumference * safePercent / 100.0;
        progress.getStrokeDashArray().addAll(progressLength, circumference - progressLength);
        progress.setRotate(-90);

        VBox texts = new VBox(label("%" + safePercent, 22, true, TEXT), label("Tamamlandı", 11, false, MUTED));
        texts.setAlignment(Pos.CENTER);

        StackPane ring = new StackPane(track, progress, texts);
        ring.setPadding(new Insets(4));
        return ring;
    }

    // GEÇİCİ: ekranı tek başına denemek için. Main hazır olunca sileceğiz.
    public static class Preview extends Application {
        @Override
        public void start(Stage stage) {
            stage.setTitle("HomeScreen deneme");
            stage.setScene(new Scene(new HomeScreen(), 1150, 720));
            stage.show();
        }
    }
}
