package screens.progressScreen;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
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
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.StrokeLineCap;
import models.Goal;
import screens.AppHeader;
import screens.BackButton;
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
import screens.Ui;
import static screens.Ui.label;
import services.GoalService;
import services.ProgressService;

// Özet kartları, genel ilerleme halkası ve hedef bazlı ilerleme çubukları.
// Hesap yapmaz: değerleri ProgressService verir, ekran sadece gösterir.
public class ProgressScreen extends BorderPane {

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
        Button addStudy = Ui.button("+ Süre Ekle", PRIMARY);
        addStudy.setOnAction(e -> {
            new StudySessionDialog().showAndWait();
            refresh();
        });
        Region backSpacer = new Region();
        HBox.setHgrow(backSpacer, Priority.ALWAYS);
        HBox backRow = new HBox(new BackButton(), backSpacer, addStudy);
        backRow.setAlignment(Pos.CENTER_LEFT);
        VBox main = new VBox(16, new AppHeader(), backRow, createBanner(), createStatRow(), bottom);
        VBox.setVgrow(bottom, Priority.ALWAYS);
        main.setPadding(new Insets(18, 22, 22, 22));

        ScrollPane scroll = new ScrollPane(main);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        setCenter(scroll);
        refresh();
    }

    private void refresh() {
        ProgressService service = ProgressService.getInstance();
        int overdueTasks = service.getOverdueTasks().size();
        totalGoalsValue.setText("" + GoalService.getInstance().listGoals().size());
        completedTasksValue.setText("" + service.getCompletedTaskCount());
        studyTimeValue.setText(Ui.duration(service.getTotalMinutes()));
        overdueTasksValue.setText("" + overdueTasks);
        overdueTasksValue.setStyle(valueStyle(overdueTasks > 0 ? RED : GREEN));
        ringHolder.getChildren().setAll(createRing(service.getOverallPercent()));

        goalListContainer.getChildren().clear();
        int index = 0;
        for (Goal goal : GoalService.getInstance().listGoals()) {
            String detail = "Çalışılan: " + Ui.duration(service.getStudiedMinutes(goal))
                    + " / " + Ui.duration(goal.getTargetMinutes());
            goalListContainer.getChildren().add(createGoalItem(goal.getTitle(),
                    service.getCompletionPercent(goal), detail, GOAL_COLORS[index % GOAL_COLORS.length]));
            index++;
        }
        if (index == 0) {
            goalListContainer.getChildren().add(label("Henüz hedef yok.", 13, false, MUTED));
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
        totalGoalsValue = label("", 28, true, PRIMARY);
        completedTasksValue = label("", 28, true, GREEN);
        studyTimeValue = label("", 28, true, AMBER);
        overdueTasksValue = label("", 28, true, GREEN);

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
        ringHolder = new VBox();
        ringHolder.setAlignment(Pos.CENTER);
        VBox.setVgrow(ringHolder, Priority.ALWAYS);
        leftCard.getChildren().add(ringHolder);

        VBox rightCard = Ui.card("Hedef Bazlı İlerleme");
        goalListContainer = new VBox(22);
        goalListContainer.setPadding(new Insets(10, 0, 0, 0));
        rightCard.getChildren().add(goalListContainer);

        bottom.add(leftCard, 0, 0);
        bottom.add(rightCard, 1, 0);
        return bottom;
    }

    // Renkli nokta + hedef adı + yüzde, altında ilerleme çubuğu ve çalışılan süre
    private VBox createGoalItem(String name, int percent, String detail, String color) {
        int safePercent = Ui.clamp(percent);

        Circle dot = new Circle(5, Color.web(color));
        Label nameLabel = label(name, 14, false, TEXT);
        nameLabel.setWrapText(true);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox head = new HBox(10, dot, nameLabel, spacer, label("%" + safePercent, 14, true, MUTED));
        head.setAlignment(Pos.CENTER_LEFT);

        return new VBox(6, head, label(detail, 11, false, MUTED), Ui.bar(safePercent, color, 12));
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
        arc.setVisible(safePercent > 0);

        VBox texts = new VBox(label("%" + safePercent, 28, true, TEXT), label("Tamamlandı", 13, false, MUTED));
        texts.setAlignment(Pos.CENTER);
        // Group ikisini aynı merkezde tutar; StackPane yayı kendi sınırına göre ortalayıp kaydırıyordu
        return new StackPane(new Group(track, arc), texts);
    }

    private String valueStyle(String color) {
        return "-fx-text-fill: " + color + "; -fx-font-size: 28px; -fx-font-weight: bold;";
    }
}
