package screens.registerScreen;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import screens.InputFormat;
import screens.Navigator;
import screens.RecoveryCodeDialog;
import screens.Theme;
import services.UserService;

public class RegisterScreen {
    @FXML private Parent root;
    @FXML private TextField usernameField;
    @FXML private TextField fullNameField;
    @FXML private TextField emailField;
    @FXML private TextField bigGoalField;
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
                bigGoalField.getText(), passwordField.getText(), passwordAgainField.getText());

        if (result == UserService.Result.SUCCESS) {
            RecoveryCodeDialog.showNewCode();
            Navigator.openLogin(root.getScene()).showSuccess(result.getMessage());
            return;
        }
        messageLabel.setText(result.getMessage());
    }

    @FXML
    private void onBack() {
        Navigator.openLogin(root.getScene());
    }
}
