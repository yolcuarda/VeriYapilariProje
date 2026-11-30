package screens.progressScreen;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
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
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.StrokeLineCap;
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
        setLeft(new Sidebar("progress"));

        GridPane bottom = createBottom();
        HBox backRow = new HBox(new BackButton());
        backRow.setAlignment(Pos.CENTER_LEFT);
        VBox main = new VBox(16, new AppHeader(), backRow, createBanner(), createStatRow(), bottom);
        VBox.setVgrow(bottom, Priority.ALWAYS);
        main.setPadding(new Insets(18, 22, 22, 22));

        ScrollPane scroll = new ScrollPane(main);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        setCenter(scroll);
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
        VBox banner = new VBox(5,
                label("İlerlemen.", 26, true, TEXT),
                label("\"Her gün biraz daha iyi.\"", 13, false, "#FFE9D6"));
        banner.setPadding(new Insets(20, 26, 20, 26));
        banner.setStyle("-fx-background-color: " + BANNER + "; -fx-background-radius: 18;");
        return banner;
    }

    private HBox createStatRow() {
        totalGoalsValue = label("" + DEFAULT_TOTAL_GOALS, 28, true, PRIMARY);
        completedTasksValue = label("" + DEFAULT_COMPLETED_TASKS, 28, true, GREEN);
        studyTimeValue = label(DEFAULT_STUDY_TIME, 28, true, AMBER);
        overdueTasksValue = label("" + DEFAULT_OVERDUE_TASKS, 28, true,
                DEFAULT_OVERDUE_TASKS > 0 ? RED : GREEN);

        return new HBox(16,
                createStatCard("Toplam Hedef", totalGoalsValue, PRIMARY),
                createStatCard("Tamamlanan Görev", completedTasksValue, GREEN),
                createStatCard("Toplam Çalışma Süresi", studyTimeValue, AMBER),
                createStatCard("Geciken Görev", overdueTasksValue, RED));
    }

    // Solunda renkli şerit olan özet kartı
    private HBox createStatCard(String name, Label valueLabel, String accent) {
        Region stripe = new Region();
        stripe.setMinWidth(5);
        stripe.setPrefWidth(5);
        stripe.setMaxWidth(5);
        stripe.setStyle("-fx-background-color: " + accent + "; -fx-background-radius: 3;");

        VBox texts = new VBox(4, label(name, 13, false, MUTED), valueLabel);
        HBox card = new HBox(14, stripe, texts);
        card.setPadding(new Insets(16, 18, 16, 16));
        card.setStyle(Ui.CARD_STYLE);
        card.setEffect(new javafx.scene.effect.DropShadow(18, Color.rgb(0, 0, 0, 0.25)));
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setMinWidth(0);
        card.setPrefWidth(1);
        return card;
    }

    private GridPane createBottom() {
        GridPane bottom = new GridPane();
        bottom.setHgap(16);
        ColumnConstraints left = new ColumnConstraints();
        left.setPercentWidth(33);
        ColumnConstraints right = new ColumnConstraints();
        right.setPercentWidth(67);
        bottom.getColumnConstraints().addAll(left, right);
        RowConstraints row = new RowConstraints();
        row.setVgrow(Priority.ALWAYS);
        bottom.getRowConstraints().add(row);

        VBox leftCard = Ui.card("Genel İlerleme");
        ringHolder = new VBox(createRing(DEFAULT_OVERALL_PERCENT));
        ringHolder.setAlignment(Pos.CENTER);
        VBox.setVgrow(ringHolder, Priority.ALWAYS);
        leftCard.getChildren().add(ringHolder);

        VBox rightCard = Ui.card("Hedef Bazlı İlerleme");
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

    // Renkli nokta + hedef adı + yüzde, altında ilerleme çubuğu
    private VBox createGoalItem(String name, int percent, String color) {
        int safePercent = Ui.clamp(percent);

        Circle dot = new Circle(5, Color.web(color));
        Label nameLabel = label(name, 14, false, TEXT);
        nameLabel.setWrapText(true);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox head = new HBox(10, dot, nameLabel, spacer, label("%" + safePercent, 14, true, MUTED));
        head.setAlignment(Pos.CENTER_LEFT);

        return new VBox(8, head, Ui.bar(safePercent, color, 12));
    }

    private StackPane createRing(int percent) {
        int safePercent = Ui.clamp(percent);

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

    private String valueStyle(String color) {
        return "-fx-text-fill: " + color + "; -fx-font-size: 28px; -fx-font-weight: bold;";
    }

    // GEÇİCİ: ekranı tek başına denemek için. Main hazır olunca sileceğiz.
    public static class Preview extends Application {
        @Override
        public void start(Stage stage) {
            stage.setTitle("ProgressScreen deneme");
            stage.setScene(new Scene(new ProgressScreen(), 1150, 720));
            stage.show();
        }
    }
}

