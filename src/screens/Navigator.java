package screens;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import screens.goalScreen.GoalScreen;
import screens.homeScreen.HomeScreen;

import java.io.IOException;
import java.io.UncheckedIOException;

// Ekranlar arası geçişler tek yerden yapılır
public final class Navigator {

    private static final String TASK_ADD_FXML = "/screens/taskAddScreen/TaskAddScreen.fxml";

    private Navigator() {
    }

    // Ana ekranı açar ve butonlarını bağlar
    public static HomeScreen goHome(Scene scene) {
        HomeScreen home = new HomeScreen();
        home.setOnNewGoal(() -> openGoals(scene));
        home.setOnAddTask(() -> openTaskAdd(scene));
        scene.setRoot(home);
        return home;
    }

    public static GoalScreen openGoals(Scene scene) {
        GoalScreen goals = new GoalScreen();
        scene.setRoot(goals);
        return goals;
    }

    public static Parent openTaskAdd(Scene scene) {
        Parent taskAdd = load(TASK_ADD_FXML);
        scene.setRoot(taskAdd);
        return taskAdd;
    }

    private static Parent load(String fxml) {
        try {
            return FXMLLoader.load(Navigator.class.getResource(fxml));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
