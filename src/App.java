import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        // Geçici içerik: ekranlar hazır olunca burada LoginScreen gösterilecek.
        Label label = new Label("VY-005 · JavaFX hazır");

        stage.setTitle("VY-005 · Bireysel Çalışma Planı ve Hedef Takip Sistemi");
        stage.setScene(new Scene(new StackPane(label), 900, 600));
        stage.show();
    }
}
