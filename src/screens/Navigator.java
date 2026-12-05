package screens;

import java.io.IOException;
import java.io.UncheckedIOException;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import models.Goal;
import models.Task;
import screens.goalAddScreen.GoalAddScreen;
import screens.goalScreen.GoalScreen;
import screens.homeScreen.HomeScreen;
import screens.loginScreen.LoginScreen;
import screens.profileScreen.ProfileScreen;
import screens.progressScreen.ProgressScreen;
import screens.taskAddScreen.TaskAddScreen;
import services.GoalService;
import services.TaskService;
import services.UserService;

// Ekranlar arası geçişler tek yerden yapılır
public final class Navigator {

    private static final String LOGIN_FXML = "/screens/loginScreen/LoginScreen.fxml";
    private static final String FORGOT_FXML = "/screens/forgotPasswordScreen/ForgotPasswordScreen.fxml";
    private static final String PROFILE_FXML = "/screens/profileScreen/ProfileScreen.fxml";

    // Formlar kayıttan sonra buraya döner. Formların kendisi yazılmaz ki formdan forma dönülmesin.
    private static Runnable lastPage;
    private static Runnable profilePage;
    private static Runnable beforeProfile;

    private Navigator() {
    }

    // Ana ekranı açar ve butonlarını bağlar
    public static HomeScreen goHome(Scene scene) {
        HomeScreen home = new HomeScreen();
        home.setOnNewGoal(() -> openGoalAdd(scene));
        home.setOnGoToUrgentTask(() -> {
            Task urgent = TaskService.getInstance().getMostUrgent();
            if (urgent != null) {
                openTaskEdit(scene, urgent);
            }
        });
        home.setOnAddTask(() -> openTaskAdd(scene));
        home.setOnOpenProgress(() -> openProgress(scene));
        scene.setRoot(home);
        lastPage = () -> goHome(scene);
        return home;
    }

    public static GoalScreen openGoals(Scene scene) {
        return openGoals(scene, null);
    }

    // Verilen hedef seçili açılır ki kullanıcı kaldığı yeri aramasın
    public static GoalScreen openGoals(Scene scene, Goal selected) {
        GoalScreen goals = new GoalScreen(selected);
        goals.setOnAddGoalRequested(() -> openGoalAdd(scene));
        scene.setRoot(goals);
        lastPage = () -> openGoals(scene, goals.getSelected());
        return goals;
    }

    // Yeni hedef formu: kaydedilirse önceki sayfaya, çıkışta hedef listesine döner
    public static GoalAddScreen openGoalAdd(Scene scene) {
        Runnable back = lastPage;
        GoalAddScreen form = new GoalAddScreen();
        form.setOnExit(() -> openGoals(scene));
        form.setOnSaved(() -> {
            if (back != null) {
                back.run();
            }
            // Hedef listesine dönüldüyse yeni hedef seçili gelir; yeni hedef listenin sonundadır
            if (back == null || scene.getRoot() instanceof GoalScreen) {
                int last = GoalService.getInstance().listGoals().size() - 1;
                if (last >= 0) {
                    openGoals(scene, GoalService.getInstance().listGoals().get(last));
                }
            }
        });
        scene.setRoot(form);
        return form;
    }

    // Kayıtta da çıkışta da düzenlenen hedef seçili kalır
    public static GoalAddScreen openGoalEdit(Scene scene, Goal goal) {
        GoalAddScreen form = new GoalAddScreen();
        form.editGoal(goal);
        form.setOnExit(() -> openGoals(scene, goal));
        form.setOnSaved(() -> openGoals(scene, goal));
        scene.setRoot(form);
        return form;
    }

    public static ProgressScreen openProgress(Scene scene) {
        ProgressScreen progress = new ProgressScreen();
        scene.setRoot(progress);
        lastPage = () -> openProgress(scene);
        return progress;
    }

    public static TaskAddScreen openTaskAdd(Scene scene) {
        TaskAddScreen form = TaskAddScreen.open(scene);
        form.setOnSaved(lastPage);
        return form;
    }

    public static TaskAddScreen openTaskAdd(Scene scene, Goal goal) {
        TaskAddScreen form = openTaskAdd(scene);
        if (goal != null) {
            form.selectGoal(goal);
        }
        return form;
    }

    // Ekleme ve düzenleme aynı formu kullanır, sadece alanlar dolu gelir
    public static TaskAddScreen openTaskEdit(Scene scene, Task task) {
        TaskAddScreen form = openTaskAdd(scene);
        if (task != null) {
            form.editTask(task);
        }
        return form;
    }

    public static Parent openProfile(Scene scene) {
        // Profilden açılan formdan profile dönülünce asıl önceki sayfa unutulmasın
        if (lastPage != profilePage) {
            beforeProfile = lastPage;
        }
        FXMLLoader loader = new FXMLLoader(Navigator.class.getResource(PROFILE_FXML));
        Parent profile;
        try {
            profile = loader.load();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        ProfileScreen controller = loader.getController();
        scene.setRoot(profile);
        profilePage = () -> openProfile(scene);
        lastPage = profilePage;
        return profile;
    }

    // Çıkış yapar ve giriş ekranına döner
    public static Parent logout(Scene scene) {
        lastPage = null;
        profilePage = null;
        beforeProfile = null;
        try {
            UserService.getInstance().logout();
        } catch (RuntimeException e) {
            // Servis hazır değilse yine de giriş ekranına dönülür
        }
        Parent login = load(LOGIN_FXML);
        scene.setRoot(login);
        return login;
    }

    // Kayıt ve şifre yenileme ekranları başarı mesajını giriş ekranında gösterir
    public static LoginScreen openLogin(Scene scene) {
        FXMLLoader loader = new FXMLLoader(Navigator.class.getResource(LOGIN_FXML));
        try {
            scene.setRoot(loader.load());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return loader.getController();
    }

    public static Parent openForgotPassword(Scene scene) {
        Parent form = load(FORGOT_FXML);
        scene.setRoot(form);
        return form;
    }

    private static Parent load(String fxml) {
        try {
            return FXMLLoader.load(Navigator.class.getResource(fxml));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
