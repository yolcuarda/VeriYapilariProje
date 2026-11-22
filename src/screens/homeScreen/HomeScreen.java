package screens.homeScreen;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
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

public class HomeScreen extends BorderPane {

    // RENKLER
    private static final String BG =
            "linear-gradient(to bottom right, #34478A, #4A62AE)";
    private static final String BANNER =
            "linear-gradient(to right, #5B6EE1, #FF6A00)";
    private static final String CARD = "rgba(255,255,255,0.10)";
    private static final String INNER = "#2A3868";
    private static final String TEXT = "#FFFFFF";
    private static final String MUTED = "#C7D2F0";
    private static final String PRIMARY = "#5BB8F5";
    private static final String RED = "#EF4444";
    private static final String AMBER = "#F59E0B";
    private static final String GREEN = "#10B981";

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

        Button go = createButton("Göreve Git");
        go.setMaxWidth(Double.MAX_VALUE);

        VBox inner = new VBox(
                10,
                top,
                label("Bugün • 11:00 - 12:30", 12, false, MUTED),
                go
        );

        inner.setPadding(new Insets(12));
        inner.setStyle("-fx-background-color: " + INNER + "; -fx-background-radius: 10;");

        urgent.getChildren().add(inner);

        VBox quick = createCard("Hızlı Erişim");

        quick.getChildren().add(
                new HBox(
                        10,
                        createButton("Yeni Hedef"),
                        createButton("Görev Ekle"),
                        createButton("Zamanlayıcı")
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

        b.setStyle(
                "-fx-background-color: " + PRIMARY +
                "; -fx-text-fill: white;" +
                "-fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 9 16;"
        );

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

        VBox texts = new VBox(
                2,
                label(name, 13, true, TEXT),
                label(time, 12, false, MUTED)
        );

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

        // Arka plan halkası
        Circle track = new Circle(radius);

        track.setFill(Color.TRANSPARENT);
        track.setStroke(Color.web(INNER));
        track.setStrokeWidth(strokeWidth);

        // Yeşil ilerleme halkası
        Circle progress = new Circle(radius);

        progress.setFill(Color.TRANSPARENT);
        progress.setStroke(Color.web(GREEN));
        progress.setStrokeWidth(strokeWidth);

        // Yuvarlak uçlar
        progress.setStrokeLineCap(StrokeLineCap.ROUND);

        // Çemberin çevresi
        double circumference = 2 * Math.PI * radius;

        // Yüzdeye göre yeşil dolgu uzunluğu
        double progressLength = circumference * safePercent / 100.0;

        // Yeşil dolgu ve boşluk uzunluğu
        progress.getStrokeDashArray().addAll(
                progressLength,
                circumference - progressLength
        );

        // Başlangıç noktasını saat 12 yönüne getir
        progress.setRotate(-90);

        // Ortadaki yazılar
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