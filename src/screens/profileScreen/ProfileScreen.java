package screens.profileScreen;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import models.Goal;
import models.User;
import screens.InputFormat;
import screens.Navigator;
import screens.RecoveryCodeDialog;
import screens.Sidebar;
import screens.Theme;
import screens.Ui;
import services.GoalService;
import services.ProgressService;
import services.UserService;

import java.io.IOException;
import java.io.UncheckedIOException;

public class ProfileScreen {
    @FXML private BorderPane root;
    @FXML private Label avatarLabel;
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private TextField bigGoalField;
    @FXML private Label usernameLabel;
    @FXML private Button editButton;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;
    @FXML private Label messageLabel;
    @FXML private Label completedLabel;
    @FXML private Label streakLabel;
    @FXML private Label overallLabel;
    @FXML private VBox goalBox;

    private Runnable onSaved;

    @FXML
    private  void initialize(){
        Theme.apply(root);

        root.setStyle(root.getStyle() + " -fx-padding: 0;");
        root.setLeft(new Sidebar("profile"));

        showStatistics();
        InputFormat.name(nameField);
        nameField.textProperty().addListener((obs, old, name) -> avatarLabel.setText(initials(name)));


        loadUser();

        setEditing(false);
    }


    private void loadUser() {
        User user = UserService.getInstance().getCurrentUser();
        if (user != null) {
            usernameLabel.setText("@" + user.getUsername());
            nameField.setText(user.getFullName());
            emailField.setText(user.getEmail());
            bigGoalField.setText(user.getBigGoal());
        }
    }


    private void setEditing(boolean editing) {
        for (TextField field : new TextField[]{nameField, emailField, bigGoalField}) {
            field.setEditable(editing);
            field.setFocusTraversable(editing);

            field.setOpacity(editing ? 1.0 : 0.75);
        }
        show(editButton, !editing);
        show(saveButton, editing);
        show(cancelButton, editing);
    }

    private static void show(Button button, boolean visible) {
        button.setVisible(visible);
        button.setManaged(visible);
    }

    @FXML
    private void onEdit() {
        messageLabel.setText("");
        setEditing(true);
        nameField.requestFocus();
    }

    @FXML
    private void onCancel() {

        loadUser();
        messageLabel.setText("");
        setEditing(false);
    }

    @FXML
    private void onSave(){
        UserService.Result result = UserService.getInstance().updateProfile(
                nameField.getText(), emailField.getText(), bigGoalField.getText());
        boolean success = result == UserService.Result.PROFILE_UPDATED;
        if (success) {
            setEditing(false);
        }
        if (success && onSaved != null) {
            onSaved.run();
            return;
        }
        showMessage(result.getMessage(), success);
    }


    public void setOnSaved(Runnable action) {
        this.onSaved = action;
    }

    @FXML
    private void onRecoveryCode() {
        RecoveryCodeDialog.askPasswordAndCreate();
    }
    @FXML
    private  void  onNewTask(){
        Navigator.openTaskAdd(root.getScene());
    }
    @FXML
    private void onLogout(){

        UserService.getInstance().logout();
        openScreen("/screens/loginScreen/LoginScreen.fxml");
    }


    private void openScreen(String fxml) {
        try {
            root.getScene().setRoot(FXMLLoader.load(getClass().getResource(fxml)));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
    private void showStatistics() {
        ProgressService service = ProgressService.getInstance();
        completedLabel.setText("" + service.getCompletedTaskCount());
        streakLabel.setText("" + service.getStreakDays());
        overallLabel.setText("%" + service.getOverallPercent());

        for (Goal goal : GoalService.getInstance().listGoals()) {
            int percent = service.getCompletionPercent(goal);
            goalBox.getChildren().add(new VBox(4,
                    Ui.label(goal.getTitle() + "  %" + percent, 12, false, Theme.TEXT),
                    Ui.bar(percent, Theme.PRIMARY, 10)));
        }
    }
    private void showMessage(String text, boolean success){
        messageLabel.setText(text);
        messageLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " + (success ? Theme.GREEN : Theme.RED) + ";");
    }
    private static String initials(String name) {
        StringBuilder sb = new StringBuilder();
        for (String part : name.trim().split("\\s+")){
            if(!part.isEmpty() && sb.length() < 2) sb.append(Character.toUpperCase(part.charAt(0)));
        }
        return sb.length() == 0 ? "?": sb.toString();
    }
}