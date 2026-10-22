import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        Parent loginScreen = FXMLLoader.load(App.class.getResource("/screens/loginScreen/LoginScreen.fxml"));

        stage.setTitle("VY-005 · Bireysel Çalışma Planı ve Hedef Takip Sistemi");
        stage.setScene(new Scene(loginScreen, 900, 600));
        stage.show();
    }
}
