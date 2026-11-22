package screens.loginScreen;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import screens.Theme;
import utils.Validator;

public class LoginScreen {
    @FXML private  Parent root;
    @FXML private  TextField usernameField;
    @FXML private  PasswordField passwordField;
    @FXML private  Label messageLabel;

    @FXML
    private void initialize() {
        Theme.apply(root);
    }

    @FXML
    private void onLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (!Validator.isNotBlank(username) || !Validator.isNotBlank(password)){
            messageLabel.setText("Kullanıcı adı ve şifre boş olamaz. ");
        } else if (!Validator.isValidPassword(password)) {
            messageLabel.setText("Şifre en az " + Validator.MIN_PASSWORD_LENGTH + " karakter olmalı. ");
        }
        else {
            messageLabel.setText("");
            // TODO (bağlantı): UserService ile giriş yap, başarılıysa HomeScreen'e geç.
        }
    }

    @FXML
    private void onRegister() {
        // TODO (bağlantı): Kayıt ekranı eklenince ona geç. Şimdilik bilgi veriyoruz.
        Alert info = new Alert(Alert.AlertType.INFORMATION, "Kayıt ekranı henüz eklenmedi.");
        info.setTitle("Kayıt ol");
        info.setHeaderText(null);
        info.show();
    }
}