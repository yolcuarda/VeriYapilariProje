package screens;

import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import services.UserService;

// Kurtarma kodu pencereleri. Kod dosyada açık durmadığı için yalnızca bir kez gösterilebilir.
public final class RecoveryCodeDialog {

    private RecoveryCodeDialog() {
    }

    // Serviste bekleyen yeni kodu gösterir
    public static void showNewCode() {
        String code = UserService.getInstance().takeRecoveryCode();
        if (code == null) {
            return;
        }
        TextField codeField = ThemedDialog.styled(new TextField(code));
        codeField.setEditable(false);
        codeField.setId("codeField");
        codeField.setStyle(codeField.getStyle() + " -fx-font-size: 18px; -fx-font-weight: bold; -fx-alignment: center;");

        Label info = Ui.label("Şifreni unutursan hesabına bu kodla girersin. Kod bir daha gösterilmez; "
                + "güvenli bir yere kaydet. Eski kodun varsa artık geçersizdir.", 12, false, Theme.MUTED);
        info.setWrapText(true);
        info.setMinHeight(54);

        ThemedDialog dialog = new ThemedDialog("Kurtarma Kodu", "Kurtarma kodun.",
                "Bu kodu kimseyle paylaşma.", codeField, info);
        Button copy = dialog.addButton("Kopyala", ButtonBar.ButtonData.LEFT, Theme.INNER);
        // Kopyalayınca pencere kapanmasın, kullanıcı kodu görmeye devam etsin
        copy.addEventFilter(ActionEvent.ACTION, e -> {
            ClipboardContent content = new ClipboardContent();
            content.putString(code);
            Clipboard.getSystemClipboard().setContent(content);
            copy.setText("Kopyalandı");
            e.consume();
        });
        dialog.addButton("Kaydettim", ButtonBar.ButtonData.CANCEL_CLOSE, Theme.PRIMARY);
        dialog.showAndWait();
    }

    // Giriş yapmış kullanıcıya şifresini sorup yeni kod verir
    public static void askPasswordAndCreate() {
        PasswordField passwordField = ThemedDialog.styled(new PasswordField());
        passwordField.setPromptText("Şu anki şifren");
        Label error = Ui.label("", 12, true, Theme.RED);

        ThemedDialog dialog = new ThemedDialog("Kurtarma Kodu", "Yeni kurtarma kodu al.",
                "Devam etmek için şifreni gir.", ThemedDialog.group("Şifre", passwordField), error);
        Button create = dialog.addButton("Kodu Oluştur", ButtonBar.ButtonData.OK_DONE, Theme.PRIMARY);
        dialog.addButton("İptal", ButtonBar.ButtonData.CANCEL_CLOSE, Theme.INNER);
        boolean[] created = {false};
        create.addEventFilter(ActionEvent.ACTION, e -> {
            UserService.Result result = UserService.getInstance().createRecoveryCode(passwordField.getText());
            if (result != UserService.Result.RECOVERY_CREATED) {
                error.setText(result.getMessage());
                passwordField.clear();
                e.consume();
            } else {
                created[0] = true;
            }
        });
        dialog.showAndWait();
        if (created[0]) {
            showNewCode();
        }
    }
}
