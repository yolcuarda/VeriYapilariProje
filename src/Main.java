import javafx.application.Application;

// Uygulama buradan başlatılır; pencere App'te açılır. Main'in kendisi Application'dan
// türemiyor, böylece IDE'den doğrudan çalıştırınca "JavaFX runtime components are missing" hatası çıkmaz.
void main() {
    Application.launch(App.class);
}
