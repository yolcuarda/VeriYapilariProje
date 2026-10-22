package screens.loginScreen;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

// LoginScreen.fxml'in controller'ı. Alan adları FXML'deki fx:id değerleriyle aynı olmalı.
public class LoginScreen {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label messageLabel;

    @FXML
    private void onLogin() {
        // TODO: Validator ile kontrol et, UserService ile giriş yap, başarılıysa HomeScreen'e geç.
        if (usernameField.getText().isBlank() || passwordField.getText().isBlank()) {
            messageLabel.setText("Kullanıcı adı ve şifre boş olamaz.");
        } else {
            messageLabel.setText("");
        }
    }
}
