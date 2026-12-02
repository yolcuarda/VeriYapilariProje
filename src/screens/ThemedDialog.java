package screens;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.StageStyle;
import javafx.stage.Window;

// Temalı pencerelerin ortak görünümü: üstte başlık, ortada kart, altta butonlar.
// Pencere ayrı bir sahne olduğu için ana ekranın temasını kendiliğinden almaz.
public class ThemedDialog extends Dialog<ButtonType> {

    protected static final String FIELD_STYLE = "-fx-background-color: " + Theme.INNER + "; -fx-text-fill: white;"
            + " -fx-prompt-text-fill: " + Theme.MUTED + "; -fx-background-radius: 10; -fx-font-size: 13px;";

    private final VBox card = Ui.card(null);

    private double dragX;
    private double dragY;

    // subtitle null ise yalnızca başlık gösterilir
    public ThemedDialog(String windowTitle, String title, String subtitle, Node... body) {
        setTitle(windowTitle);
        setHeaderText(null);

        VBox banner = new VBox(4, Ui.label(title, 20, true, Theme.TEXT));
        if (subtitle != null) {
            banner.getChildren().add(Ui.label(subtitle, 12, false, "#FFE9D6"));
        }
        banner.setStyle("-fx-background-color: " + Theme.BANNER + "; -fx-background-radius: 14; -fx-padding: 16 20;");

        card.getChildren().addAll(body);

        VBox content = new VBox(14, banner, card);
        content.setPrefWidth(400);
        content.setStyle("-fx-padding: 0;");

        DialogPane pane = getDialogPane();
        Theme.apply(pane);
        pane.setContent(content);
        removeSystemFrame(banner);
    }

    // Evet/hayır sorusu; kullanıcı onaylarsa true döner
    public static boolean confirm(String title, String message, String yes, String color) {
        ThemedDialog dialog = new ThemedDialog(title, title, null, text(message));
        dialog.addButton(yes, ButtonBar.ButtonData.OK_DONE, color);
        dialog.addButton("Vazgeç", ButtonBar.ButtonData.CANCEL_CLOSE, Theme.INNER);
        ButtonType answer = dialog.showAndWait().orElse(null);
        return answer != null && answer.getButtonData() == ButtonBar.ButtonData.OK_DONE;
    }

    public static void warn(String message) {
        ThemedDialog dialog = new ThemedDialog("Uyarı", "Uyarı", null, text(message));
        dialog.addButton("Tamam", ButtonBar.ButtonData.CANCEL_CLOSE, Theme.PRIMARY).setDefaultButton(true);
        dialog.showAndWait();
    }

    private static Label text(String message) {
        Label label = Ui.label(message, 13, false, Theme.TEXT);
        label.setWrapText(true);
        // Genişlik sabit olmazsa uzun hedef adı alt satıra inmek yerine kesilir
        label.setPrefWidth(360);
        label.setMinHeight(Region.USE_PREF_SIZE);
        return label;
    }

    // Windows'un beyaz çerçevesi kalkar; pencere başlığından tutulup taşınır
    private void removeSystemFrame(Node handle) {
        initStyle(StageStyle.TRANSPARENT);
        // Sahibi olan pencere ana ekranın ortasında açılır ve onunla birlikte küçülür
        if (!Window.getWindows().isEmpty()) {
            initOwner(Window.getWindows().get(0));
        }
        DialogPane pane = getDialogPane();
        pane.setStyle(pane.getStyle() + " -fx-background-radius: 18; -fx-border-radius: 18;"
                + " -fx-border-color: rgba(255,255,255,0.18);");
        pane.getScene().setFill(Color.TRANSPARENT);

        handle.setOnMousePressed(e -> {
            dragX = e.getScreenX() - getX();
            dragY = e.getScreenY() - getY();
        });
        handle.setOnMouseDragged(e -> {
            setX(e.getScreenX() - dragX);
            setY(e.getScreenY() - dragY);
        });
    }

    protected VBox getCard() {
        return card;
    }

    public Button addButton(String text, ButtonBar.ButtonData role, String color) {
        ButtonType type = new ButtonType(text, role);
        getDialogPane().getButtonTypes().add(type);
        Button button = (Button) getDialogPane().lookupButton(type);
        button.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white;"
                + " -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 9 20; -fx-cursor: hand;");
        return button;
    }

    public static VBox group(String title, Node input) {
        return new VBox(6, Ui.label(title, 12, true, Theme.MUTED), input);
    }

    public static <T extends TextField> T styled(T field) {
        field.setStyle(FIELD_STYLE + " -fx-padding: 10 12;");
        return field;
    }
}
