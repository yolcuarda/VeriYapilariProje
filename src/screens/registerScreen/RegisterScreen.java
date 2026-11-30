package screens.registerScreen;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import screens.Theme;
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
    }

    @FXML
    private void onRegister() {

        UserService.Result result = UserService.getInstance().register(
                usernameField.getText(), fullNameField.getText(), emailField.getText(),
                departmentField.getText(), passwordField.getText(), passwordAgainField.getText());

        boolean success = result == UserService.Result.SUCCESS;
        messageLabel.setText(result.getMessage());
        messageLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " + (success ? Theme.GREEN : Theme.RED) + ";");

        if (success) {
            passwordField.clear();
            passwordAgainField.clear();
        }
    }

    @FXML
    private void onBack() {
        try {
            root.getScene().setRoot(FXMLLoader.load(getClass().getResource("/screens/loginScreen/LoginScreen.fxml")));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
