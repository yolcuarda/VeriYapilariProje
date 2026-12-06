package screens.loginScreen;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import screens.Navigator;
import screens.Theme;
import screens.ThemedDialog;
import services.UserService;
import utils.Validator;

import java.io.IOException;
import java.io.UncheckedIOException;

public class LoginScreen {
    @FXML private  Parent root;
    @FXML private  TextField usernameField;
    @FXML private  PasswordField passwordField;
    @FXML private  CheckBox rememberCheckBox;
    @FXML private  Label messageLabel;

    @FXML
    private void initialize() {
        Theme.apply(root);
    }

    // Kayıt ve şifre yenileme ekranından dönen kullanıcı sonucu burada görür
    public void showSuccess(String message) {
        messageLabel.setText(message);
        messageLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " + Theme.GREEN + ";");
    }

    @FXML
    private void onLogin() {
        messageLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " + Theme.RED + ";");
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (!Validator.isNotBlank(username) || !Validator.isNotBlank(password)){
            messageLabel.setText("Kullanıcı adı ve şifre boş olamaz.");
        } else if (UserService.getInstance().login(username, password, rememberCheckBox.isSelected()) == null) {

            messageLabel.setText("Kullanıcı adı veya şifre hatalı.");
            passwordField.clear();
        }
        else {

            messageLabel.setText("");
            if (UserService.getInstance().isRememberFailed()) {
                ThemedDialog.warn("Beni hatırla kaydedilemedi; bir sonraki açılışta yeniden giriş yapman gerekecek.");
            }
            Navigator.goHome(root.getScene());
        }
    }

    @FXML
    private void onForgotPassword() {
        Navigator.openForgotPassword(root.getScene());
    }

    @FXML
    private void onRegister() {

        try {
            root.getScene().setRoot(FXMLLoader.load(getClass().getResource("/screens/registerScreen/RegisterScreen.fxml")));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
