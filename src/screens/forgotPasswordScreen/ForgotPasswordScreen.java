package screens.forgotPasswordScreen;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import screens.Navigator;
import screens.RecoveryCodeDialog;
import screens.Theme;
import services.UserService;

// Giriş yapamayan kullanıcı kurtarma koduyla yeni şifre belirler
public class ForgotPasswordScreen {
    @FXML private Parent root;
    @FXML private TextField usernameField;
    @FXML private TextField codeField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField passwordAgainField;
    @FXML private Label messageLabel;

    @FXML
    private void initialize() {
        Theme.apply(root);
    }

    @FXML
    private void onReset() {
        UserService.Result result = UserService.getInstance().resetPassword(usernameField.getText(),
                codeField.getText(), passwordField.getText(), passwordAgainField.getText());
        if (result != UserService.Result.PASSWORD_RESET) {
            messageLabel.setText(result.getMessage());
            return;
        }
        RecoveryCodeDialog.showNewCode();
        Navigator.openLogin(root.getScene()).showSuccess(result.getMessage());
    }

    @FXML
    private void onBack() {
        Navigator.openLogin(root.getScene());
    }
}
