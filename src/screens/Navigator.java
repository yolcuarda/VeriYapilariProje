package screens;

import java.io.IOException;
import java.io.UncheckedIOException;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import screens.goalAddScreen.GoalAddScreen;
import screens.goalScreen.GoalScreen;
import screens.homeScreen.HomeScreen;
import screens.progressScreen.ProgressScreen;
import services.UserService;

// Ekranlar arası geçişler tek yerden yapılır
public final class Navigator {

    private static final String LOGIN_FXML = "/screens/loginScreen/LoginScreen.fxml";
    private static final String TASK_ADD_FXML = "/screens/taskAddScreen/TaskAddScreen.fxml";
    private static final String PROFILE_FXML = "/screens/profileScreen/ProfileScreen.fxml";

    private Navigator() {
    }

    // Ana ekranı açar ve butonlarını bağlar
    public static HomeScreen goHome(Scene scene) {
        HomeScreen home = new HomeScreen();
        home.setOnNewGoal(() -> openGoalAdd(scene));
        home.setOnGoToUrgentTask(() -> openGoals(scene));
        home.setOnAddTask(() -> openTaskAdd(scene));
        home.setOnOpenProgress(() -> openProgress(scene));
        scene.setRoot(home);
        return home;
    }

    public static GoalScreen openGoals(Scene scene) {
        GoalScreen goals = new GoalScreen();
        goals.setOnAddGoalRequested(() -> openGoalAdd(scene));
        scene.setRoot(goals);
        return goals;
    }

    // Yeni hedef formu: kaydedilirse hedef listesine döner, çıkışta da hedef listesine döner
    public static GoalAddScreen openGoalAdd(Scene scene) {
        GoalAddScreen form = new GoalAddScreen();
        form.setOnExit(() -> openGoals(scene));
        form.setOnSave((name, description, start, end, hours, priority) -> {
            GoalScreen goals = openGoals(scene);
            goals.addGoal(name);
        });
        scene.setRoot(form);
        return form;
    }

    public static ProgressScreen openProgress(Scene scene) {
        ProgressScreen progress = new ProgressScreen();
        scene.setRoot(progress);
        return progress;
    }

    public static Parent openTaskAdd(Scene scene) {
        Parent taskAdd = load(TASK_ADD_FXML);
        scene.setRoot(taskAdd);
        return taskAdd;
    }

    public static Parent openProfile(Scene scene) {
        Parent profile = load(PROFILE_FXML);
        scene.setRoot(profile);
        return profile;
    }

    // Çıkış yapar ve giriş ekranına döner
    public static Parent logout(Scene scene) {
        try {
            UserService.getInstance().logout();
        } catch (RuntimeException e) {
            // Servis hazır değilse yine de giriş ekranına dönülür
        }
        Parent login = load(LOGIN_FXML);
        scene.setRoot(login);
        return login;
    }

    private static Parent load(String fxml) {
        try {
            return FXMLLoader.load(Navigator.class.getResource(fxml));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
