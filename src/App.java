import javafx.application.Application;
import javafx.application.ColorScheme;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import screens.Logo;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        Parent loginScreen = FXMLLoader.load(App.class.getResource("/screens/loginScreen/LoginScreen.fxml"));

        stage.setTitle("VY-005 · Bireysel Çalışma Planı ve Hedef Takip Sistemi");
        // Ana ekran üç sütunlu olduğu için daha dar pencerede kartlar sığmıyor
        Scene scene = new Scene(loginScreen, 1150, 720);
        // Windows'un başlık çubuğu da uygulama gibi koyu olsun
        scene.getPreferences().setColorScheme(ColorScheme.DARK);
        stage.setScene(scene);
        stage.setMinWidth(980);
        stage.setMinHeight(640);
        // Başlık çubuğu küçük, görev çubuğu büyük simge ister
        stage.getIcons().addAll(Logo.icon(16), Logo.icon(32), Logo.icon(64), Logo.icon(256));
        stage.show();
    }
}
