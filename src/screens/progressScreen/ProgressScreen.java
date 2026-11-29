package screens.progressScreen;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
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
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.StrokeLineCap;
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

// Özet kartları, genel ilerleme halkası ve hedef bazlı ilerleme çubukları.
// Hesap yapmaz: değerleri servis verecek, ekran sadece gösterir.
public class ProgressScreen extends BorderPane {

    // GEÇİCİ örnek veri: ProgressService'ten gelecek
    private static final int DEFAULT_TOTAL_GOALS = 3;
    private static final int DEFAULT_COMPLETED_TASKS = 5;
    private static final String DEFAULT_STUDY_TIME = "12.5 saat";
    private static final int DEFAULT_OVERDUE_TASKS = 0;
    private static final int DEFAULT_OVERALL_PERCENT = 42;

    private static final String[] DEFAULT_GOAL_NAMES = {
            "Finale kadar 40 saat Veri Yapıları çalışmak",
            "Java Projesi Geliştirmek",
            "Kişisel Gelişim"
    };
    private static final int[] DEFAULT_GOAL_PERCENTS = {60, 30, 20};
    private static final String[] GOAL_COLORS = {PRIMARY, "#06B6D4", AMBER, GREEN};

    private Label totalGoalsValue;
    private Label completedTasksValue;
    private Label studyTimeValue;
    private Label overdueTasksValue;

    private VBox ringHolder;
    private VBox goalListContainer;

    public ProgressScreen() {
        setStyle("-fx-background-color: " + BG + "; -fx-font-family: 'Segoe UI';");
        setPadding(new Insets(20));
        setTop(new VBox(10, new BackButton(), createBanner()));

        VBox content = new VBox(15, createStatRow(), createBottom());
        VBox.setVgrow(content.getChildren().get(1), Priority.ALWAYS);
        setCenter(content);
        BorderPane.setMargin(content, new Insets(15, 0, 0, 0));
    }

    // İleride ProgressService'ten gelen verilerle ekranı güncellemek için
    public void updateStats(int totalGoals, int completedTasks, String studyTime,
                            int overdueTasks, int overallPercent) {
        totalGoalsValue.setText("" + totalGoals);
        completedTasksValue.setText("" + completedTasks);
        studyTimeValue.setText(studyTime);
        overdueTasksValue.setText("" + overdueTasks);
        overdueTasksValue.setStyle(valueStyle(overdueTasks > 0 ? RED : GREEN));
        ringHolder.getChildren().setAll(createRing(overallPercent));
    }

    // İki dizinin kısa olanı kadar hedef çizilir (uzunlukları farklıysa taşma olmaz)
    public void updateGoalProgress(String[] goalNames, int[] percents) {
        goalListContainer.getChildren().clear();
        int count = goalNames.length;
        if (percents.length < count) {
            count = percents.length;
        }
        for (int i = 0; i < count; i++) {
            String color = GOAL_COLORS[i % GOAL_COLORS.length];
            goalListContainer.getChildren().add(createGoalItem(goalNames[i], percents[i], color));
        }
    }

    // ---------- İSKELET ----------
    private VBox createBanner() {
        VBox banner = new VBox(4,
                label("İlerlemen.", 24, true, TEXT),
                label("\"Her gün biraz daha iyi.\"", 13, false, TEXT));
        banner.setPadding(new Insets(18, 24, 18, 24));
        banner.setStyle("-fx-background-color: " + BANNER + "; -fx-background-radius: 14;");
        return banner;
    }

    private HBox createStatRow() {
        totalGoalsValue = label("" + DEFAULT_TOTAL_GOALS, 28, true, PRIMARY);
        completedTasksValue = label("" + DEFAULT_COMPLETED_TASKS, 28, true, GREEN);
        studyTimeValue = label(DEFAULT_STUDY_TIME, 28, true, AMBER);
        overdueTasksValue = label("" + DEFAULT_OVERDUE_TASKS, 28, true,
                DEFAULT_OVERDUE_TASKS > 0 ? RED : GREEN);

        return new HBox(15,
                createStatCard("Toplam Hedef", totalGoalsValue),
                createStatCard("Tamamlanan Görev", completedTasksValue),
                createStatCard("Toplam Çalışma Süresi", studyTimeValue),
                createStatCard("Geciken Görev", overdueTasksValue));
    }

    private VBox createStatCard(String name, Label valueLabel) {
        VBox card = new VBox(4, label(name, 13, false, MUTED), valueLabel);
        card.setPadding(new Insets(15, 18, 15, 18));
        card.setStyle("-fx-background-color: " + CARD + "; -fx-background-radius: 14;");
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setMinWidth(0);
        card.setPrefWidth(1);
        return card;
    }

    private GridPane createBottom() {
        GridPane bottom = new GridPane();
        bottom.setHgap(15);
        ColumnConstraints left = new ColumnConstraints();
        left.setPercentWidth(33);
        ColumnConstraints right = new ColumnConstraints();
        right.setPercentWidth(67);
        bottom.getColumnConstraints().addAll(left, right);
        RowConstraints row = new RowConstraints();
        row.setVgrow(Priority.ALWAYS);
        bottom.getRowConstraints().add(row);

        VBox leftCard = createCard("Genel İlerleme");
        ringHolder = new VBox(createRing(DEFAULT_OVERALL_PERCENT));
        ringHolder.setAlignment(Pos.CENTER);
        VBox.setVgrow(ringHolder, Priority.ALWAYS);
        leftCard.getChildren().add(ringHolder);

        VBox rightCard = createCard("Hedef Bazlı İlerleme");
        goalListContainer = new VBox(22);
        goalListContainer.setPadding(new Insets(10, 0, 0, 0));
        for (int i = 0; i < DEFAULT_GOAL_NAMES.length; i++) {
            goalListContainer.getChildren().add(
                    createGoalItem(DEFAULT_GOAL_NAMES[i], DEFAULT_GOAL_PERCENTS[i], GOAL_COLORS[i]));
        }
        rightCard.getChildren().add(goalListContainer);

        bottom.add(leftCard, 0, 0);
        bottom.add(rightCard, 1, 0);
        return bottom;
    }

    // Yuvarlak köşeli özel ilerleme çubuğu (iz + dolgu)
    private VBox createGoalItem(String name, int percent, String color) {
        int safePercent = clamp(percent);

        Label nameLabel = label(name, 14, false, TEXT);
        nameLabel.setWrapText(true);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox head = new HBox(10, nameLabel, spacer, label("%" + safePercent, 14, true, MUTED));

        Region track = new Region();
        track.setMinHeight(12);
        track.setPrefHeight(12);
        track.setMaxHeight(12);
        track.setStyle("-fx-background-color: " + INNER + "; -fx-background-radius: 6;");

        Region fill = new Region();
        fill.setMinHeight(12);
        fill.setPrefHeight(12);
        fill.setMaxHeight(12);
        fill.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 6;");
        fill.maxWidthProperty().bind(track.widthProperty().multiply(safePercent / 100.0));

        StackPane bar = new StackPane(track, fill);
        StackPane.setAlignment(fill, Pos.CENTER_LEFT);
        return new VBox(6, head, bar);
    }

    private StackPane createRing(int percent) {
        int safePercent = clamp(percent);

        Circle track = new Circle(80);
        track.setFill(Color.TRANSPARENT);
        track.setStroke(Color.web(INNER));
        track.setStrokeWidth(14);

        Arc arc = new Arc(0, 0, 80, 80, 90, -360.0 * safePercent / 100.0);
        arc.setType(ArcType.OPEN);
        arc.setFill(Color.TRANSPARENT);
        arc.setStroke(Color.web(GREEN));
        arc.setStrokeWidth(14);
        arc.setStrokeLineCap(StrokeLineCap.ROUND);

        VBox texts = new VBox(label("%" + safePercent, 28, true, TEXT), label("Tamamlandı", 13, false, MUTED));
        texts.setAlignment(Pos.CENTER);
        return new StackPane(track, arc, texts);
    }

    // ---------- YARDIMCI METOTLAR ----------
    // Yüzdeyi 0-100 aralığında tutar (Math.min/max yerine)
    private int clamp(int percent) {
        if (percent < 0) {
            return 0;
        }
        if (percent > 100) {
            return 100;
        }
        return percent;
    }

    private String valueStyle(String color) {
        return "-fx-text-fill: " + color + "; -fx-font-size: 28px; -fx-font-weight: bold;";
    }

    private Label label(String text, int size, boolean bold, String color) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: " + color + "; -fx-font-size: " + size + "px;"
                + (bold ? "-fx-font-weight: bold;" : ""));
        return l;
    }

    private VBox createCard(String title) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(16));
        card.setStyle("-fx-background-color: " + CARD + "; -fx-background-radius: 14;");
        card.getChildren().add(label(title, 17, true, TEXT));
        return card;
    }

    // GEÇİCİ: ekranı tek başına denemek için. Main hazır olunca sileceğiz.
    public static class Preview extends Application {
        @Override
        public void start(Stage stage) {
            stage.setTitle("ProgressScreen deneme");
            stage.setScene(new Scene(new ProgressScreen(), 1000, 650));
            stage.show();
        }
    }
}
