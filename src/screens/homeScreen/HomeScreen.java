package screens.homeScreen;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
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

public class HomeScreen extends BorderPane {

    // Renk paleti (tasarımdan)
    private static final String BG = "#0F172A";
    private static final String CARD = "#1E293B";
    private static final String PRIMARY = "#6366F1";
    private static final String TEXT = "#E2E8F0";
    private static final String MUTED = "#94A3B8";
    private static final String RED = "#EF4444";
    private static final String AMBER = "#F59E0B";
    private static final String GREEN = "#10B981";

    public HomeScreen() {
        setStyle("-fx-background-color: " + BG + "; -fx-font-family: 'Segoe UI';");
        setPadding(new Insets(20));

        setTop(createBanner());
        setCenter(createBody());
        BorderPane.setMargin(getCenter(), new Insets(15, 0, 0, 0));
    }

    // ---------- ÜST BANT: motivasyon yazısı ----------
    private VBox createBanner() {
        VBox banner = new VBox(6);
        banner.setPadding(new Insets(25));
        banner.setStyle("-fx-background-color: linear-gradient(to right, #1E1B4B, #9A4A3A);"
                + "-fx-background-radius: 10;");
        banner.getChildren().addAll(
                label("Hedeflerine giden yol planla başla.", 26, true, "#FFFFFF"),
                label("\"Küçük adımlar, büyük sonuçlar doğurur.\"", 15, false, TEXT));
        return banner;
    }

    // ---------- ORTA ALAN: 3 sütun ----------
    private GridPane createBody() {
        GridPane body = new GridPane();
        body.setHgap(15);

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(42);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(29);
        ColumnConstraints c3 = new ColumnConstraints();
        c3.setPercentWidth(29);
        body.getColumnConstraints().addAll(c1, c2, c3);

        RowConstraints r = new RowConstraints();
        r.setVgrow(Priority.ALWAYS);
        body.getRowConstraints().add(r);

        body.add(createPlanCard(), 0, 0);
        body.add(createMiddleColumn(), 1, 0);
        body.add(createRightColumn(), 2, 0);
        return body;
    }

    // Bugünün Planı
    // GEÇİCİ: örnek veriler. Servisler hazır olunca StudyPlanService'ten gelecek.
    private VBox createPlanCard() {
        VBox card = createCard("Bugünün Planı");
        card.getChildren().addAll(
                createTaskRow("Veri Yapıları - Bağlı Liste çalışması", "09:00 - 10:30", "Yüksek", RED, true),
                createTaskRow("Yığın ve Kuyruk örnekleri", "11:00 - 12:30", "Orta", AMBER, false),
                createTaskRow("Kütüphane ödevi (rapor taslağı)", "14:00 - 16:00", "Orta", AMBER, false),
                createTaskRow("Günlük değerlendirme", "16:30 - 17:00", "Düşük", GREEN, false));
        return card;
    }

    // Orta sütun: En Acil Görev + Hızlı Erişim
    private VBox createMiddleColumn() {
        VBox col = new VBox(15);

        // GEÇİCİ örnek veri; TaskService'ten gelecek
        VBox urgent = createCard("En Acil Görev");
        VBox inner = new VBox(10);
        inner.setPadding(new Insets(12));
        inner.setStyle("-fx-background-color: " + BG + "; -fx-background-radius: 8;");
        HBox top = new HBox(10);
        top.setAlignment(Pos.CENTER_LEFT);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        top.getChildren().addAll(label("Yığın ve Kuyruk örnekleri", 15, true, TEXT), spacer,
                createBadge("Orta", AMBER));
        Button goButton = createButton("Göreve Git");
        goButton.setMaxWidth(Double.MAX_VALUE);
        inner.getChildren().addAll(top, label("Bugün • 11:00 - 12:30", 12, false, MUTED), goButton);
        urgent.getChildren().add(inner);

        VBox quick = createCard("Hızlı Erişim");
        HBox buttons = new HBox(10);
        buttons.getChildren().addAll(createButton("Yeni Hedef"), createButton("Görev Ekle"),
                createButton("Zamanlayıcı"));
        quick.getChildren().add(buttons);

        VBox.setVgrow(urgent, Priority.ALWAYS);
        VBox.setVgrow(quick, Priority.ALWAYS);
        col.getChildren().addAll(urgent, quick);
        return col;
    }

    // Sağ sütun: Genel İlerleme + Son Aktiviteler
    private VBox createRightColumn() {
        VBox col = new VBox(15);

        // GEÇİCİ örnek veri; ProgressService'ten gelecek
        VBox progress = createCard("Genel İlerleme");
        progress.getChildren().addAll(
                createRing(42),
                createProgressItem("Veri Yapıları", 60, PRIMARY),
                createProgressItem("Proje Geliştirme", 30, PRIMARY),
                createProgressItem("Diğer", 20, GREEN));

        // GEÇİCİ örnek veri
        VBox activity = createCard("Son Aktiviteler");
        activity.getChildren().addAll(
                createActivity("Yığın ve Kuyruk görevi eklendi", "2 saat önce"),
                createActivity("Hedef oluşturuldu: Veri Yapıları", "5 saat önce"),
                createActivity("Profil güncellendi", "1 gün önce"));

        VBox.setVgrow(progress, Priority.ALWAYS);
        col.getChildren().addAll(progress, activity);
        return col;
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

    private Button createButton(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: " + PRIMARY + "; -fx-text-fill: white;"
                + "-fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 9 16;");
        return b;
    }

    private Label createBadge(String text, String color) {
        Label b = new Label(text);
        b.setMinWidth(70);
        b.setAlignment(Pos.CENTER);
        b.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white;"
                + "-fx-font-weight: bold; -fx-font-size: 12px;"
                + "-fx-background-radius: 5; -fx-padding: 4 8;");
        return b;
    }

    private HBox createTaskRow(String name, String time, String priority, String color, boolean done) {
        CheckBox check = new CheckBox();
        check.setSelected(done);

        VBox texts = new VBox(2, label(name, 13, true, TEXT), label(time, 12, false, MUTED));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox row = new HBox(10, check, texts, spacer, createBadge(priority, color));
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 12, 8, 10));
        row.setStyle("-fx-background-color: " + BG + "; -fx-background-radius: 8;");
        return row;
    }

    private VBox createProgressItem(String name, int percent, String color) {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox head = new HBox(label(name, 12, false, TEXT), spacer, label("%" + percent, 12, false, MUTED));

        ProgressBar bar = new ProgressBar(percent / 100.0);
        bar.setMaxWidth(Double.MAX_VALUE);
        bar.setStyle("-fx-accent: " + color + "; -fx-control-inner-background: " + BG + ";");
        return new VBox(3, head, bar);
    }

    private VBox createActivity(String text, String time) {
        return new VBox(2, label(text, 12, false, TEXT), label(time, 11, false, MUTED));
    }

    // Yuvarlak ilerleme halkası (ortada %42 gibi)
    private StackPane createRing(int percent) {
        Circle track = new Circle(55);
        track.setFill(Color.TRANSPARENT);
        track.setStroke(Color.web(BG));
        track.setStrokeWidth(10);

        Arc arc = new Arc(0, 0, 55, 55, 90, -360.0 * percent / 100);
        arc.setType(ArcType.OPEN);
        arc.setFill(Color.TRANSPARENT);
        arc.setStroke(Color.web(GREEN));
        arc.setStrokeWidth(10);
        arc.setStrokeLineCap(StrokeLineCap.ROUND);

        VBox texts = new VBox(label("%" + percent, 22, true, TEXT), label("Tamamlandı", 11, false, MUTED));
        texts.setAlignment(Pos.CENTER);

        StackPane ring = new StackPane(track, arc, texts);
        ring.setPadding(new Insets(8));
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