package screens.registerScreen;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import screens.InputFormat;
import screens.Theme;
import screens.loginScreen.LoginScreen;
import services.UserService;

import java.io.IOException;
import java.io.UncheckedIOException;

public class RegisterScreen {
    @FXML private Parent root;
    @FXML private TextField usernameField;
    @FXML private TextField fullNameField;
    @FXML private TextField emailField;
    @FXML private TextField departmentField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField passwordAgainField;
    @FXML private Label messageLabel;

    @FXML
    private void initialize() {
        Theme.apply(root);
        InputFormat.name(fullNameField);
    }

    @FXML
    private void onRegister() {

        UserService.Result result = UserService.getInstance().register(
                usernameField.getText(), fullNameField.getText(), emailField.getText(),
                departmentField.getText(), passwordField.getText(), passwordAgainField.getText());

        if (result == UserService.Result.SUCCESS) {
            openLogin().showRegistered(result.getMessage());
            return;
        }
        messageLabel.setText(result.getMessage());
    }

    @FXML
    private void onBack() {
        openLogin();
    }

    private LoginScreen openLogin() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/screens/loginScreen/LoginScreen.fxml"));
        try {
            root.getScene().setRoot(loader.load());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return loader.getController();
    }
}
