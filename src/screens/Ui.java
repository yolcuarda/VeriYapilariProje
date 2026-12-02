package screens;

import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

// Üç ekranın ortak kullandığı küçük arayüz yardımcıları (kod tekrarını azaltır).
// Hazır koleksiyon veya Math kullanılmaz.
public final class Ui {

    private Ui() {
    }

    public static final String CARD_STYLE =
            "-fx-background-color: " + Theme.CARD + "; -fx-background-radius: 16;"
                    + " -fx-border-color: rgba(255,255,255,0.14); -fx-border-radius: 16; -fx-border-width: 1;";

    // Yüzdeyi 0-100 aralığında tutar
    public static int clamp(int percent) {
        if (percent < 0) {
            return 0;
        }
        if (percent > 100) {
            return 100;
        }
        return percent;
    }

    public static Label label(String text, int size, boolean bold, String color) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: " + color + "; -fx-font-size: " + size + "px;"
                + (bold ? "-fx-font-weight: bold;" : ""));
        return l;
    }

    // Gölgeli, ince kenarlıklı kart. title null ise başlık eklenmez.
    public static VBox card(String title) {
        VBox card = new VBox(12);
        card.setPadding(new javafx.geometry.Insets(18));
        card.setStyle(CARD_STYLE);
        card.setEffect(new DropShadow(18, Color.rgb(0, 0, 0, 0.25)));
        if (title != null) {
            card.getChildren().add(label(title, 17, true, Theme.TEXT));
        }
        return card;
    }

    // Öncelik rengi tek yerde durur ki aynı öncelik her ekranda aynı renkte görünsün
    public static String priorityColor(String priority) {
        if ("Acil".equals(priority) || "Yüksek".equals(priority)) {
            return Theme.RED;
        }
        return "Orta".equals(priority) ? Theme.AMBER : Theme.GREEN;
    }

    // 90 -> "1 sa 30 dk"
    public static String duration(int minutes) {
        if (minutes < 60) {
            return minutes + " dk";
        }
        return minutes / 60 + " sa" + (minutes % 60 == 0 ? "" : " " + minutes % 60 + " dk");
    }

    public static Label badge(String text, String color) {
        Label b = new Label(text);
        b.setMinWidth(70);
        b.setAlignment(Pos.CENTER);
        b.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white;"
                + "-fx-font-weight: bold; -fx-font-size: 12px;"
                + "-fx-background-radius: 999; -fx-padding: 4 12;");
        return b;
    }

    public static Button button(String text, String color) {
        Button b = new Button(text);
        b.setCursor(Cursor.HAND);
        b.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white;"
                + "-fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 9 16;");
        b.setOnMouseEntered(e -> b.setOpacity(0.88));
        b.setOnMouseExited(e -> b.setOpacity(1.0));
        return b;
    }

    // Fare üstüne gelince stil değiştiren bölge (satırlar için)
    public static void hover(Region node, String normalStyle, String hoverStyle) {
        node.setStyle(normalStyle);
        node.setOnMouseEntered(e -> node.setStyle(hoverStyle));
        node.setOnMouseExited(e -> node.setStyle(normalStyle));
    }

    // Yuvarlak köşeli ilerleme çubuğu (iz + dolgu)
    public static StackPane bar(int percent, String color, double height) {
        int safe = clamp(percent);
        String radius = "" + (height / 2);

        Region track = new Region();
        track.setMinHeight(height);
        track.setPrefHeight(height);
        track.setMaxHeight(height);
        track.setStyle("-fx-background-color: " + Theme.INNER + "; -fx-background-radius: " + radius + ";");

        Region fill = new Region();
        fill.setMinHeight(height);
        fill.setPrefHeight(height);
        fill.setMaxHeight(height);
        fill.setStyle("-fx-background-color: " + color + "; -fx-background-radius: " + radius + ";");
        fill.maxWidthProperty().bind(track.widthProperty().multiply(safe / 100.0));

        StackPane bar = new StackPane(track, fill);
        StackPane.setAlignment(fill, Pos.CENTER_LEFT);
        return bar;
    }
}
