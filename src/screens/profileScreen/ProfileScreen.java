package screens.profileScreen;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import models.User;
import screens.Sidebar;
import screens.Theme;
import services.UserService;
import utils.Validator;

import java.io.IOException;
import java.io.UncheckedIOException;

public class ProfileScreen {
    @FXML private BorderPane root;
    @FXML private Label avatarLabel;
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private TextField departmentField;
    @FXML private Label messageLabel;
    @FXML private Label completedLabel;
    @FXML private Label streakLabel;
    @FXML private Label overallLabel;
    @FXML private Label dsPercent, projectPercent, otherPercent;
    @FXML private ProgressBar dsBar, projectBar, otherBar;

    @FXML
    private  void initialize(){
        Theme.apply(root);

        root.setStyle(root.getStyle() + " -fx-padding: 0;");
        root.setLeft(new Sidebar("profile"));

        setProgress(dsBar, dsPercent,60);
        setProgress(projectBar,projectPercent,30);
        setProgress(otherBar,otherPercent,20);
        nameField.textProperty().addListener((obs, old, name) -> avatarLabel.setText(initials(name)));


        User user = UserService.getInstance().getCurrentUser();
        if (user != null) {
            nameField.setText(user.getFullName());
            emailField.setText(user.getEmail());
            departmentField.setText(user.getDepartment());
        }
    }
    @FXML
    private void onSave(){
        if(!Validator.isNotBlank(nameField.getText())){
            showMessage("Ad Soyad boş olamaz. ", false);
        } else if (!emailField.getText().contains("@")) {
            showMessage("Geçerli bir e-posta gir. ", false);
        }else {
            showMessage("Profil güncellendi ", true);
        }
    }
    @FXML
    private  void  onNewTask(){
        openScreen("/screens/taskAddScreen/TaskAddScreen.fxml");
    }
    @FXML
    private void onLogout(){
        // Oturumu kapat, giriş ekranına dön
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
    private void setProgress(ProgressBar bar,Label label,int percent){
        bar.setProgress((percent / 100.0));
        label.setText("%" + percent);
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