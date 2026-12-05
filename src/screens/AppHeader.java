package screens;

import java.time.LocalDate;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

// Sayfaların üstündeki ince şerit: sağda bugünün tarihi ve kullanıcı avatarı
public class AppHeader extends HBox {

    private static final String[] MONTHS = {"Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran",
            "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık"};
    private static final String[] DAYS = {"Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma",
            "Cumartesi", "Pazar"};

    private final Label initials = new Label(Sidebar.currentInitials());

    public AppHeader() {
        super(14);
        setAlignment(Pos.CENTER_RIGHT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label date = new Label(todayText());
        date.setStyle("-fx-text-fill: " + Theme.TEXT + "; -fx-font-size: 13px;");

        initials.setStyle("-fx-text-fill: white; -fx-font-size: 12px; -fx-font-weight: bold;");
        StackPane avatar = new StackPane(new Circle(18, Color.web("#8B5CF6")), initials);

        getChildren().addAll(spacer, date, avatar);
    }

    public void refresh() {
        initials.setText(Sidebar.currentInitials());
    }

    // Örnek: "19 Ekim 2026, Pazartesi"
    public static String todayText() {
        LocalDate today = LocalDate.now();
        return today.getDayOfMonth() + " " + MONTHS[today.getMonthValue() - 1] + " "
                + today.getYear() + ", " + DAYS[today.getDayOfWeek().getValue() - 1];
    }
}
