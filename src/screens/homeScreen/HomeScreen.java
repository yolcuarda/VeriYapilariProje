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
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.StrokeLineCap;
import javafx.stage.Stage;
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

public class HomeScreen extends BorderPane {

    // Ekran geçişleri için dışarıdan bağlanabilen olay dinleyicileri
    private Runnable onGoToUrgentTask;
    private Runnable onNewGoal;
    private Runnable onAddTask;
    private Runnable onOpenTimer;

    private Button urgentTaskButton;
    private Button newGoalButton;
    private Button addTaskButton;
    private Button timerButton;

    public HomeScreen() {

        setStyle("-fx-background-color: " + BG + "; -fx-font-family: 'Segoe UI';");
        setPadding(new Insets(20));
        setTop(createBanner());

        ScrollPane scroll = new ScrollPane(createBody());
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        setCenter(scroll);
        BorderPane.setMargin(scroll, new Insets(15, 0, 0, 0));

        setupButtonActions();
    }

    // Dış sınıflardan (Main / Navbar) ekran yönlendirmesi bağlamak için setter metotları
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

    private void setupButtonActions() {
        urgentTaskButton.setOnAction(e -> {
            if (onGoToUrgentTask != null) {
                onGoToUrgentTask.run();
            } else {
                System.out.println("Göreve Git tıklandı -> İlgili görev ekranına yönlendiriliyor.");
            }
        });

        newGoalButton.setOnAction(e -> {
            if (onNewGoal != null) {
                onNewGoal.run();
            } else {
                System.out.println("Yeni Hedef tıklandı -> GoalScreen açılıyor.");
            }
        });

        addTaskButton.setOnAction(e -> {
            if (onAddTask != null) {
                onAddTask.run();
            } else {
                System.out.println("Görev Ekle tıklandı -> TaskAddScreen açılıyor.");
            }
        });

        timerButton.setOnAction(e -> {
            if (onOpenTimer != null) {
                onOpenTimer.run();
            } else {
                System.out.println("Zamanlayıcı tıklandı -> Zamanlayıcı açılıyor.");
            }
        });
    }

    private VBox createBanner() {

        VBox banner = new VBox(
                4,
                label("Hedeflerine giden yol planla başla.", 24, true, TEXT),
                label("\"Küçük adımlar, büyük sonuçlar doğurur.\"", 13, false, TEXT)
        );

        banner.setPadding(new Insets(18, 24, 18, 24));
        banner.setStyle("-fx-background-color: " + BANNER + "; -fx-background-radius: 14;");

        return banner;
    }

    private GridPane createBody() {

        GridPane body = new GridPane();
        body.setHgap(15);

        double[] widths = {42, 29, 29};

        for (double w : widths) {
            ColumnConstraints c = new ColumnConstraints();
            c.setPercentWidth(w);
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

    // BUGÜNÜN PLANI
    private VBox createPlanCard() {

        VBox card = createCard("Bugünün Planı");

        card.getChildren().addAll(
                createTaskRow("Veri Yapıları - Bağlı Liste çalışması", "09:00 - 10:30", "Yüksek", RED, true),
                createTaskRow("Yığın ve Kuyruk örnekleri", "11:00 - 12:30", "Orta", AMBER, false),
                createTaskRow("Kütüphane ödevi (rapor taslağı)", "14:00 - 16:00", "Orta", AMBER, false),
                createTaskRow("Günlük değerlendirme", "16:30 - 17:00", "Düşük", GREEN, false)
        );

        return card;
    }

    // ORTA SÜTUN
    private VBox createMiddleColumn() {

        VBox col = new VBox(15);

        VBox urgent = createCard("En Acil Görev");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox top = new HBox(
                10,
                label("Yığın ve Kuyruk örnekleri", 15, true, TEXT),
                spacer,
                createBadge("Orta", AMBER)
        );

        top.setAlignment(Pos.CENTER_LEFT);

        urgentTaskButton = createButton("Göreve Git");
        urgentTaskButton.setMaxWidth(Double.MAX_VALUE);

        VBox inner = new VBox(
                10,
                top,
                label("Bugün • 11:00 - 12:30", 12, false, MUTED),
                urgentTaskButton
        );

        inner.setPadding(new Insets(12));
        inner.setStyle("-fx-background-color: " + INNER + "; -fx-background-radius: 10;");

        urgent.getChildren().add(inner);

        VBox quick = createCard("Hızlı Erişim");

        newGoalButton = createButton("Yeni Hedef");
        addTaskButton = createButton("Görev Ekle");
        timerButton = createButton("Zamanlayıcı");

        quick.getChildren().add(
                new HBox(
                        10,
                        newGoalButton,
                        addTaskButton,
                        timerButton
                )
        );

        VBox.setVgrow(urgent, Priority.ALWAYS);
        VBox.setVgrow(quick, Priority.ALWAYS);

        col.getChildren().addAll(urgent, quick);

        return col;
    }

    // SAĞ SÜTUN
    private VBox createRightColumn() {

        VBox col = new VBox(15);

        VBox progress = createCard("Genel İlerleme");

        progress.getChildren().addAll(
                createRing(42),
                createProgressItem("Veri Yapıları", 60),
                createProgressItem("Proje Geliştirme", 30),
                createProgressItem("Diğer", 20)
        );

        VBox activity = createCard("Son Aktiviteler");

        activity.getChildren().addAll(
                createActivity("Yığın ve Kuyruk görevi eklendi", "2 saat önce"),
                createActivity("Hedef oluşturuldu: Veri Yapıları", "5 saat önce"),
                createActivity("Profil güncellendi", "1 gün önce")
        );

        VBox.setVgrow(progress, Priority.ALWAYS);

        col.getChildren().addAll(progress, activity);

        return col;
    }

    // YARDIMCI METOTLAR
    private Label label(String text, int size, boolean bold, String color) {

        Label l = new Label(text);

        l.setStyle(
                "-fx-text-fill: " + color +
                "; -fx-font-size: " + size + "px;" +
                (bold ? "-fx-font-weight: bold;" : "")
        );

        return l;
    }

    private VBox createCard(String title) {

        VBox card = new VBox(10);

        card.setPadding(new Insets(16));
        card.setStyle("-fx-background-color: " + CARD + "; -fx-background-radius: 14;");

        card.getChildren().add(label(title, 17, true, TEXT));

        return card;
    }

    private Button createButton(String text) {

        Button b = new Button(text);
        b.setCursor(Cursor.HAND);

        String baseStyle =
                "-fx-background-color: " + PRIMARY +
                "; -fx-text-fill: white;" +
                "-fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 9 16;";

        b.setStyle(baseStyle);

        b.setOnMouseEntered(e -> b.setOpacity(0.88));
        b.setOnMouseExited(e -> b.setOpacity(1.0));

        return b;
    }

    private Label createBadge(String text, String color) {

        Label b = new Label(text);

        b.setMinWidth(70);
        b.setAlignment(Pos.CENTER);

        b.setStyle(
                "-fx-background-color: " + color +
                "; -fx-text-fill: white;" +
                "-fx-font-weight: bold; -fx-font-size: 12px;" +
                "-fx-background-radius: 6; -fx-padding: 4 8;"
        );

        return b;
    }

    private HBox createTaskRow(
            String name,
            String time,
            String priority,
            String color,
            boolean done
    ) {

        CheckBox check = new CheckBox();
        check.setSelected(done);
        check.setCursor(Cursor.HAND);

        Label titleLabel = label(name, 13, true, done ? MUTED : TEXT);
        VBox texts = new VBox(
                2,
                titleLabel,
                label(time, 12, false, MUTED)
        );

        // Görev işaretlendiğinde görsel durumunu güncelle
        check.selectedProperty().addListener((obs, wasSelected, isSelected) -> {
            titleLabel.setStyle(
                    "-fx-text-fill: " + (isSelected ? MUTED : TEXT) +
                    "; -fx-font-size: 13px; -fx-font-weight: bold;"
            );
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox row = new HBox(
                10,
                check,
                texts,
                spacer,
                createBadge(priority, color)
        );

        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 12, 8, 10));

        row.setStyle(
                "-fx-background-color: " + INNER +
                "; -fx-background-radius: 10;"
        );

        return row;
    }

    // İLERLEME ÇUBUĞU
    private VBox createProgressItem(String name, int percent) {

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox head = new HBox(
                label(name, 12, false, TEXT),
                spacer,
                label("%" + percent, 12, false, MUTED)
        );

        Region track = new Region();
        track.setMinHeight(10);
        track.setPrefHeight(10);
        track.setMaxHeight(10);

        track.setStyle(
                "-fx-background-color: " + INNER +
                "; -fx-background-radius: 5;"
        );

        Region fill = new Region();
        fill.setMinHeight(10);
        fill.setPrefHeight(10);
        fill.setMaxHeight(10);

        fill.setStyle(
                "-fx-background-color: " + GREEN +
                "; -fx-background-radius: 5;"
        );

        fill.maxWidthProperty().bind(
                track.widthProperty().multiply(percent / 100.0)
        );

        StackPane bar = new StackPane(track, fill);
        StackPane.setAlignment(fill, Pos.CENTER_LEFT);

        return new VBox(4, head, bar);
    }

    private VBox createActivity(String text, String time) {

        return new VBox(
                2,
                label(text, 12, false, TEXT),
                label(time, 11, false, MUTED)
        );
    }

    // DÜZELTİLMİŞ İLERLEME HALKASI
    private StackPane createRing(int percent) {

        int safePercent = Math.max(0, Math.min(percent, 100));

        double radius = 45;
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

        double circumference = 2 * Math.PI * radius;
        double progressLength = circumference * safePercent / 100.0;

        progress.getStrokeDashArray().addAll(
                progressLength,
                circumference - progressLength
        );

        progress.setRotate(-90);

        VBox texts = new VBox(
                label("%" + safePercent, 20, true, TEXT),
                label("Tamamlandı", 11, false, MUTED)
        );

        texts.setAlignment(Pos.CENTER);

        StackPane ring = new StackPane(
                track,
                progress,
                texts
        );

        ring.setPadding(new Insets(4));

        return ring;
    }

    // ÖNİZLEME
    public static class Preview extends Application {

        @Override
        public void start(Stage stage) {

            stage.setTitle("HomeScreen deneme");

            stage.setScene(
                    new Scene(new HomeScreen(), 1000, 650)
            );

            stage.show();
        }
    }
}