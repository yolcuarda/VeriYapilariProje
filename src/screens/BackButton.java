package screens;

import javafx.scene.Cursor;
import javafx.scene.control.Button;

// Ana ekrana dönen ortak geri butonu (FXML'de <BackButton/> olarak da kullanılır)
public class BackButton extends Button {

    private static final String STYLE =
            "-fx-background-color: " + Theme.CARD + "; -fx-text-fill: " + Theme.TEXT + ";"
                    + " -fx-font-family: 'Segoe UI'; -fx-font-size: 13px; -fx-font-weight: bold;"
                    + " -fx-background-radius: 8; -fx-padding: 7 14;";

    public BackButton() {
        super("← Ana Sayfa");
        setCursor(Cursor.HAND);
        setFocusTraversable(false);
        setStyle(STYLE);
        setOnMouseEntered(e -> setOpacity(0.85));
        setOnMouseExited(e -> setOpacity(1.0));
        setOnAction(e -> Navigator.goHome(getScene()));
    }
}
