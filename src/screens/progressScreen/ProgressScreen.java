package screens.progressScreen;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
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

public class ProgressScreen extends BorderPane {

    // Renk paleti (HomeScreen ve GoalScreen ile aynı)
    private static final String BG = "#0F172A";
    private static final String CARD = "#1E293B";
    private static final String PRIMARY = "#6366F1";
    private static final String TEXT = "#E2E8F0";
    private static final String MUTED = "#94A3B8";
    private static final String RED = "#EF4444";
    private static final String AMBER = "#F59E0B";
    private static final String GREEN = "#10B981";

    // GEÇİCİ: örnek veriler. Servisler hazır olunca ProgressService'ten gelecek.
    private static final int TOTAL_GOALS = 3;
    private static final int COMPLETED_TASKS = 5;
    private static final String TOTAL_STUDY_TIME = "12.5 saat";
    private static final int OVERDUE_TASKS = 0;
    private static final int OVERALL_PERCENT = 42;

    private static final String[] GOAL_NAMES = {
            "Finale kadar 40 saat Veri Yapıları çalışmak",
            "Java Projesi Geliştirmek",
            "Kişisel Gelişim"
    };
    private static final int[] GOAL_PERCENTS = {60, 30, 20};
    private static final String[] GOAL_COLORS = {PRIMARY, "#06B6D4", AMBER};

    public ProgressScreen() {
        setStyle("-fx-background-color: " + BG + "; -fx-font-family: 'Segoe UI';");
        setPadding(new Insets(20));

        setTop(label("İlerleme", 26, true, TEXT));
        BorderPane.setMargin(getTop(), new Insets(0, 0, 15, 0));

        VBox content = new VBox(15, createStatRow(), createBottom());
        VBox.setVgrow(content.getChildren().get(1), Priority.ALWAYS);
        setCenter(content);
    }

    // ---------- ÜST SATIR: 4 özet kartı ----------
    private HBox createStatRow() {
        HBox row = new HBox(15,
                createStatCard("Toplam Hedef", String.valueOf(TOTAL_GOALS), PRIMARY),
                createStatCard("Tamamlanan Görev", String.valueOf(COMPLETED_TASKS), GREEN),
                createStatCard("Toplam Çalışma Süresi", TOTAL_STUDY_TIME, AMBER),
                createStatCard("Geciken Görev", String.valueOf(OVERDUE_TASKS),
                        OVERDUE_TASKS > 0 ? RED : GREEN));
        return row;
    }

    private VBox createStatCard(String name, String value, String valueColor) {
        VBox card = new VBox(4, label(name, 13, false, MUTED), label(value, 28, true, valueColor));
        card.setPadding(new Insets(15, 18, 15, 18));
        card.setStyle("-fx-background-color: " + CARD + "; -fx-background-radius: 10;");
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setMinWidth(0);
        card.setPrefWidth(1);
        return card;
    }

    // ---------- ALT ALAN: halka + hedef bazlı ilerleme ----------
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

        // Sol: genel ilerleme halkası
        VBox leftCard = createCard("Genel İlerleme");
        StackPane ring = createRing(OVERALL_PERCENT);
        VBox.setVgrow(ring, Priority.ALWAYS);
        ring.setAlignment(Pos.CENTER);
        leftCard.getChildren().add(ring);

        // Sağ: her hedefin ilerleme çubuğu
        VBox rightCard = createCard("Hedef Bazlı İlerleme");
        VBox list = new VBox(22);
        list.setPadding(new Insets(10, 0, 0, 0));
        for (int i = 0; i < GOAL_NAMES.length; i++) {
            list.getChildren().add(createGoalItem(GOAL_NAMES[i], GOAL_PERCENTS[i], GOAL_COLORS[i]));
        }
        rightCard.getChildren().add(list);

        bottom.add(leftCard, 0, 0);
        bottom.add(rightCard, 1, 0);
        return bottom;
    }

    // Bir hedefin adı, yüzdesi ve ilerleme çubuğu
    private VBox createGoalItem(String name, int percent, String color) {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox head = new HBox(label(name, 14, false, TEXT), spacer, label("%" + percent, 14, true, MUTED));

        ProgressBar bar = new ProgressBar(percent / 100.0);
        bar.setMaxWidth(Double.MAX_VALUE);
        bar.setPrefHeight(10);
        bar.setStyle("-fx-accent: " + color + "; -fx-control-inner-background: " + BG + ";");
        return new VBox(6, head, bar);
    }

    // Yuvarlak ilerleme halkası (ortada %42 gibi)
    private StackPane createRing(int percent) {
        Circle track = new Circle(90);
        track.setFill(Color.TRANSPARENT);
        track.setStroke(Color.web(BG));
        track.setStrokeWidth(14);

        Arc arc = new Arc(0, 0, 90, 90, 90, -360.0 * percent / 100);
        arc.setType(ArcType.OPEN);
        arc.setFill(Color.TRANSPARENT);
        arc.setStroke(Color.web(GREEN));
        arc.setStrokeWidth(14);
        arc.setStrokeLineCap(StrokeLineCap.ROUND);

        VBox texts = new VBox(label("%" + percent, 32, true, TEXT), label("Tamamlandı", 13, false, MUTED));
        texts.setAlignment(Pos.CENTER);
        return new StackPane(track, arc, texts);
    }

    // ---------- YARDIMCI METOTLAR ----------
    private Label label(String text, int size, boolean bold, String color) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: " + color + "; -fx-font-size: " + size + "px;"
                + (bold ? "-fx-font-weight: bold;" : ""));
        return l;
    }

    private VBox createCard(String title) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: " + CARD + "; -fx-background-radius: 10;");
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