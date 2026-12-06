package screens.homeScreen;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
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
import javafx.scene.text.TextAlignment;
import models.Goal;
import models.StudySession;
import models.Task;
import models.TaskStatus;
import screens.AppHeader;
import screens.Sidebar;
import screens.StudySessionDialog;
import screens.ThemedDialog;
import static screens.Theme.AMBER;
import static screens.Theme.BANNER;
import static screens.Theme.BG;
import static screens.Theme.GREEN;
import static screens.Theme.INNER;
import static screens.Theme.MUTED;
import static screens.Theme.PRIMARY;
import static screens.Theme.TEXT;
import screens.Ui;
import static screens.Ui.label;
import services.GoalService;
import services.ProgressService;
import services.StudyPlanService;
import services.TaskService;
import utils.DateUtils;

import java.time.LocalDate;

// Ana sayfa: karşılama bandı, bugünün planı, en acil görev, hızlı erişim,
// güncellenebilir genel ilerleme ve son aktiviteler. Renkler Theme'den gelir.
// Hesap ve sıralama servislerdedir, ekran sadece gösterir. Hazır koleksiyon ve Math kullanılmaz.
public class HomeScreen extends BorderPane {

    private interface ActionSource {
        Runnable current();
    }

    private static final double PI = 3.141592653589793;
    private static final int MAX_ACTIVITIES = 4;
    private static final String[] GOAL_COLORS = {PRIMARY, GREEN, AMBER};

    private final VBox planBox = new VBox(12);
    private final VBox urgentBox = new VBox(12);
    private final VBox progressBody = new VBox(12);
    private final VBox activityBox = new VBox(10);

    private Runnable onGoToUrgentTask;
    private Runnable onNewGoal;
    private Runnable onAddTask;
    private Runnable onOpenProgress;

    private final Button urgentTaskButton = Ui.button("Göreve Git", PRIMARY);
    private Button newGoalButton;
    private Button addTaskButton;
    private Button studyButton;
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

        refresh();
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

    public void setOnOpenProgress(Runnable action) {
        this.onOpenProgress = action;
    }

    // ---------- GÜNCELLENEBİLEN KISIMLAR ----------
    // Bir görev işaretlenince plan, acil görev ve ilerleme birlikte değişir; bu yüzden hepsi yeniden çizilir
    private void refresh() {
        renderPlan();
        renderUrgentTask();
        renderProgress();
        renderActivities();
    }

    private void renderPlan() {
        planBox.getChildren().clear();
        // Kuyruk görevleri saat sırasıyla verir
        var plan = StudyPlanService.getInstance().getDailyPlan(LocalDate.now());
        if (plan.isEmpty()) {
            planBox.getChildren().add(label("Bugün için görev yok.", 13, false, MUTED));
        }
        while (!plan.isEmpty()) {
            planBox.getChildren().add(createTaskRow(plan.dequeue()));
        }
    }

    private void renderUrgentTask() {
        urgentBox.getChildren().clear();
        Task task = TaskService.getInstance().getMostUrgent();
        if (task == null) {
            urgentBox.getChildren().add(label("Bekleyen görev yok.", 13, false, MUTED));
            return;
        }
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label name = label(task.getTitle(), 15, true, TEXT);
        name.setWrapText(true);
        HBox top = new HBox(10, name, spacer, priorityBadge(task));
        top.setAlignment(Pos.CENTER_LEFT);

        String day = task.getDueDate().equals(LocalDate.now()) ? "Bugün" : DateUtils.format(task.getDueDate());
        boolean overdue = task.getStatus() != TaskStatus.TAMAMLANDI
                && DateUtils.isOverdue(task.getDueDate(), LocalDate.now());
        String late = overdue ? " • Gecikti" : "";
        urgentBox.getChildren().addAll(top, label(day + " • " + timeRange(task) + late, 12, false, MUTED),
                urgentTaskButton);
    }

    private void renderProgress() {
        ProgressService service = ProgressService.getInstance();
        progressBody.getChildren().clear();
        progressBody.getChildren().add(createRing(service.getOverallPercent()));

        int shown = 0;
        var goals = GoalService.getInstance().listGoals();
        for (Goal goal : goals) {
            // Kart taşmasın diye ilk üç hedef gösterilir, tamamı İlerleme ekranındadır
            if (shown == GOAL_COLORS.length) {
                break;
            }
            progressBody.getChildren().add(createProgressItem(
                    goal.getTitle(), service.getCompletionPercent(goal), GOAL_COLORS[shown]));
            shown++;
        }
        if (goals.size() > GOAL_COLORS.length) {
            progressBody.getChildren().add(
                    label("+" + (goals.size() - GOAL_COLORS.length) + " hedef daha", 11, false, MUTED));
        }
    }

    private void renderActivities() {
        activityBox.getChildren().clear();
        for (StudySession session : ProgressService.getInstance().getRecentSessions(MAX_ACTIVITIES)) {
            activityBox.getChildren().add(createActivity(
                    session.getTask().getTitle() + ": " + Ui.duration(session.getMinutes()),
                    session.getDate().equals(LocalDate.now()) ? "Bugün" : DateUtils.format(session.getDate())));
        }
        if (activityBox.getChildren().isEmpty()) {
            activityBox.getChildren().add(label("Henüz çalışma kaydı yok.", 12, false, MUTED));
        }
    }

    // Bağlanmamış butonlar hata vermez, sadece konsola yazar
    private void setupButtonActions() {
        bind(urgentTaskButton, () -> onGoToUrgentTask, "Göreve Git");
        bind(newGoalButton, () -> onNewGoal, "Yeni Hedef");
        bind(addTaskButton, () -> onAddTask, "Görev Ekle");
        studyButton.setOnAction(e -> {
            new StudySessionDialog().showAndWait();
            refresh();
        });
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

        card.getChildren().add(planBox);
        return card;
    }

    private VBox createMiddleColumn() {
        VBox col = new VBox(16);

        VBox urgent = Ui.card("En Acil Görev");

        urgentTaskButton.setMaxWidth(Double.MAX_VALUE);
        urgentBox.setPadding(new Insets(14));
        urgentBox.setStyle("-fx-background-color: " + INNER + "; -fx-background-radius: 12;");
        urgent.getChildren().add(urgentBox);

        VBox quick = Ui.card("Hızlı Erişim");
        newGoalButton = createTile("+", "Yeni Hedef");
        addTaskButton = createTile("✓", "Görev Ekle");
        studyButton = createTile("◷", "Süre Ekle");
        quick.getChildren().add(new HBox(10, newGoalButton, addTaskButton, studyButton));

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
        Label textLabel = label(text, 12, true, TEXT);
        textLabel.setWrapText(true);
        textLabel.setTextAlignment(TextAlignment.CENTER);
        VBox box = new VBox(6, label(symbol, 24, true, PRIMARY), textLabel);
        box.setAlignment(Pos.CENTER);

        Button tile = new Button();
        tile.setGraphic(box);
        tile.setCursor(Cursor.HAND);
        tile.setMaxWidth(Double.MAX_VALUE);
        // Dar kartta yazı kesilmek yerine alt satıra geçsin
        tile.setPrefWidth(70);
        tile.setPrefHeight(112);
        HBox.setHgrow(tile, Priority.ALWAYS);
        String base = " -fx-background-radius: 14; -fx-padding: 16 6;";
        Ui.hover(tile,
                "-fx-background-color: " + INNER + ";" + base,
                "-fx-background-color: #3A4A82;" + base);
        return tile;
    }

    private static String timeRange(Task task) {
        return task.getStartTime() + " - " + task.getEndTime();
    }

    private static Label priorityBadge(Task task) {
        String priority = task.getPriority().getLabel();
        return Ui.badge(priority, Ui.priorityColor(priority));
    }

    private HBox createTaskRow(Task task) {
        boolean done = task.getStatus() == TaskStatus.TAMAMLANDI;

        CheckBox check = new CheckBox();
        check.setSelected(done);
        check.setCursor(Cursor.HAND);

        Label titleLabel = label(task.getTitle(), 13, true, done ? MUTED : TEXT);
        titleLabel.setWrapText(true);
        VBox texts = new VBox(2, titleLabel, label(timeRange(task), 12, false, MUTED));

        check.setOnAction(e -> {
            TaskStatus reopened = task.getSessions().isEmpty() ? TaskStatus.BEKLIYOR : TaskStatus.DEVAM_EDIYOR;
            TaskService.Result result = TaskService.getInstance().setStatus(
                    task, check.isSelected() ? TaskStatus.TAMAMLANDI : reopened);
            if (result == TaskService.Result.SAVE_FAILED) {
                ThemedDialog.warn(result.getMessage());
            }
            // Kayıt başarısız olursa yeniden çizim kutuyu gerçek duruma döndürür
            refresh();
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox row = new HBox(10, check, texts, spacer, priorityBadge(task));
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(11, 12, 11, 10));
        Ui.hover(row,
                "-fx-background-color: " + INNER + "; -fx-background-radius: 12;",
                "-fx-background-color: #34437A; -fx-background-radius: 12;");
        return row;
    }

    private VBox createProgressItem(String name, int percent, String color) {
        int safePercent = Ui.clamp(percent);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        // Uzun hedef adı kısalabilir ama yüzde her zaman okunmalı
        Label percentLabel = label("%" + safePercent, 12, true, MUTED);
        percentLabel.setMinWidth(Region.USE_PREF_SIZE);
        HBox head = new HBox(6, label(name, 12, false, TEXT), spacer, percentLabel);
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
        progress.setVisible(safePercent > 0);

        VBox texts = new VBox(label("%" + safePercent, 22, true, TEXT), label("Tamamlandı", 11, false, MUTED));
        texts.setAlignment(Pos.CENTER);

        StackPane ring = new StackPane(track, progress, texts);
        ring.setPadding(new Insets(4));
        return ring;
    }
}
