package screens;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import models.User;
import services.UserService;

// Sol menü: logo, ekran bağlantıları ve altta kullanıcı kartı + Çıkış Yap.
// active: "home", "goals", "taskAdd", "progress" veya "profile" (o madde vurgulanır)
public class Sidebar extends VBox {

    public Sidebar(String active) {
        super(6);
        setPadding(new Insets(20, 14, 18, 14));
        setPrefWidth(214);
        setMinWidth(214);
        setMaxWidth(214);
        setStyle("-fx-background-color: rgba(8,12,40,0.30);"
                + " -fx-border-color: rgba(255,255,255,0.10); -fx-border-width: 0 1 0 0;");

        getChildren().add(createLogo());

        Region gap = new Region();
        gap.setMinHeight(16);
        getChildren().add(gap);

        getChildren().add(item("Ana Sayfa", "home".equals(active), () -> Navigator.goHome(getScene())));
        getChildren().add(item("Hedefler", "goals".equals(active), () -> Navigator.openGoals(getScene())));
        getChildren().add(item("Görev Ekle", "taskAdd".equals(active), () -> Navigator.openTaskAdd(getScene())));
        getChildren().add(item("İlerleme", "progress".equals(active), () -> Navigator.openProgress(getScene())));
        getChildren().add(item("Profil", "profile".equals(active), () -> Navigator.openProfile(getScene())));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        getChildren().add(spacer);

        getChildren().add(createUserCard());
    }

    private HBox createLogo() {
        Polygon mountain = new Polygon(0, 24, 11, 6, 17, 15, 23, 2, 34, 24);
        mountain.setFill(Color.web("#8B5CF6"));
        Label name = new Label("Hedefim");
        name.setStyle("-fx-text-fill: " + Theme.TEXT + "; -fx-font-size: 21px; -fx-font-weight: bold;");
        HBox logo = new HBox(10, mountain, name);
        logo.setAlignment(Pos.CENTER_LEFT);
        logo.setPadding(new Insets(0, 0, 0, 6));
        return logo;
    }

    private Button item(String text, boolean selected, Runnable action) {
        Button b = new Button(text);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setAlignment(Pos.CENTER_LEFT);
        b.setFocusTraversable(false);
        b.setCursor(Cursor.HAND);
        String base = " -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 12; -fx-padding: 12 16;";
        if (selected) {
            b.setStyle("-fx-background-color: " + Theme.PRIMARY + "; -fx-font-weight: bold;" + base);
        } else {
            Ui.hover(b,
                    "-fx-background-color: transparent;" + base,
                    "-fx-background-color: rgba(255,255,255,0.14);" + base);
            b.setOnAction(e -> action.run());
        }
        return b;
    }

    private VBox createUserCard() {
        String name = currentName();

        StackPane avatar = new StackPane(new Circle(19, Color.web(Theme.PRIMARY)), avatarText());
        Label nameLabel = new Label(name);
        nameLabel.setWrapText(true);
        nameLabel.setStyle("-fx-text-fill: " + Theme.TEXT + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        Label role = new Label("Öğrenci");
        role.setStyle("-fx-text-fill: " + Theme.MUTED + "; -fx-font-size: 11px;");
        HBox info = new HBox(10, avatar, new VBox(2, nameLabel, role));
        info.setAlignment(Pos.CENTER_LEFT);

        Button logout = Ui.button("Çıkış Yap", "#E5484D");
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setOnAction(e -> confirmLogout());

        VBox card = new VBox(10, info, logout);
        card.setPadding(new Insets(12));
        card.setStyle("-fx-background-color: rgba(255,255,255,0.10); -fx-background-radius: 14;");
        return card;
    }

    private Label avatarText() {
        Label l = new Label(currentInitials());
        l.setStyle("-fx-text-fill: white; -fx-font-size: 12px; -fx-font-weight: bold;");
        return l;
    }

    private void confirmLogout() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Çıkış Yap");
        confirm.setHeaderText(null);
        confirm.setContentText("Hesabından çıkış yapmak istiyor musun?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                Navigator.logout(getScene());
            }
        });
    }

    // Uygulama içinde görünen ad kullanıcı adıdır; giriş yoksa "Misafir"
    public static String currentName() {
        User user = UserService.getInstance().getCurrentUser();
        return user == null ? "Misafir" : user.getUsername();
    }

    // Avatar harfleri ad soyaddan gelir ki Profil ekranındaki avatarla aynı olsun
    public static String currentInitials() {
        User user = UserService.getInstance().getCurrentUser();
        return initials(user == null ? "Misafir" : user.getFullName());
    }

    // Her kelimenin ilk harfi (en fazla 2 harf): "Yusuf Bozdal" -> "YB"
    public static String initials(String name) {
        if (name == null) {
            return "?";
        }
        String result = "";
        boolean newWord = true;
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (c == ' ') {
                newWord = true;
            } else {
                if (newWord && result.length() < 2) {
                    result = result + Character.toUpperCase(c);
                }
                newWord = false;
            }
        }
        return result.isEmpty() ? "?" : result;
    }
}
