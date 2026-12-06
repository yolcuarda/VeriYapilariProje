package services;

import data.FileManager;
import data.mockData.MockData;
import models.Goal;
import models.Priority;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

public class GoalServiceTest {

    @TempDir
    Path klasor;

    private final LocalDate bugun = LocalDate.now();
    private UserService users;
    private GoalService goals;

    // Aynı klasörden yeni servisler kurmak, programı kapatıp açmakla aynı şeydir
    private void ac() {
        FileManager fm = new FileManager(klasor.resolve("users.csv"));
        users = new UserService(fm);
        goals = new GoalService(users, fm);
    }

    @BeforeEach
    void hazirla() {
        ac();
        users.register("ali", "Ali", "ali@gmail.com", "BM", "Sifre.12", "Sifre.12");
        users.register("veli", "Veli", "veli@gmail.com", "BM", "Sifre.12", "Sifre.12");
        users.login("ali", "Sifre.12");
    }

    private GoalService.Result ekle(String ad) {
        return goals.addGoal(ad, "", bugun, bugun.plusDays(10), 60, Priority.ORTA);
    }

    @Test
    void hedefKapatipAcincaKorunur() {
        assertEquals(GoalService.Result.SUCCESS,
                goals.addGoal("Final", "satır1\nC:\\notlar", bugun, bugun.plusDays(10), 2400, Priority.ACIL));
        ac();
        users.login("ali", "Sifre.12");
        Goal g = goals.findByTitle("final");
        assertNotNull(g);
        assertEquals("satır1\nC:\\notlar", g.getDescription());
        assertEquals(bugun.plusDays(10), g.getEndDate());
        assertEquals(2400, g.getTargetMinutes());
        assertEquals(Priority.ACIL, g.getPriority());
    }

    @Test
    void hataliHedeflerReddedilir() {
        assertEquals(GoalService.Result.INVALID_DATE_RANGE,
                goals.addGoal("a", "", bugun, bugun.minusDays(1), 60, Priority.ORTA));
        assertEquals(GoalService.Result.PAST_DATE,
                goals.addGoal("a", "", bugun.minusDays(1), bugun, 60, Priority.ORTA));
        assertEquals(GoalService.Result.INVALID_DURATION,
                goals.addGoal("a", "", bugun, bugun, 0, Priority.ORTA));
        assertEquals(GoalService.Result.DURATION_EXCEEDS_RANGE,
                goals.addGoal("a", "", bugun, bugun, 25 * 60, Priority.ORTA));
        assertEquals(GoalService.Result.TITLE_TOO_LONG,
                ekle("a".repeat(GoalService.MAX_TITLE_LENGTH + 1)));
        assertEquals(GoalService.Result.EMPTY_FIELDS, ekle("  "));
        assertEquals(GoalService.Result.INVALID_CHARACTER, ekle("a;b"));
        ekle("Final");
        assertEquals(GoalService.Result.DUPLICATE_TITLE, ekle("FINAL"));
        assertEquals(1, goals.listGoals().size());
    }

    @Test
    void eskiBaslangicTarihliHedefDuzenlenebilir() {
        ekle("Eski");
        Goal g = goals.findByTitle("Eski");
        g.setStartDate(bugun.minusDays(5));
        assertEquals(GoalService.Result.SUCCESS,
                goals.updateGoal(g, "Eski", "güncel", bugun.minusDays(5), bugun.plusDays(10), 60, Priority.ORTA));
        assertEquals(GoalService.Result.PAST_DATE,
                goals.updateGoal(g, "Eski", "güncel", bugun.minusDays(3), bugun.plusDays(10), 60, Priority.ORTA));
    }

    @Test
    void herkesSadeceKendiHedefiniGorur() {
        ekle("Ali'nin hedefi");
        Goal aliHedefi = goals.findByTitle("Ali'nin hedefi");
        users.login("veli", "Sifre.12");
        assertTrue(goals.listGoals().isEmpty());
        assertEquals(GoalService.Result.NOT_FOUND, goals.deleteGoal(aliHedefi));
        users.logout();
        assertTrue(goals.listGoals().isEmpty());
        assertEquals(GoalService.Result.NOT_LOGGED_IN, ekle("x"));
    }

    @Test
    void guncellemeKendiAdiylaYapilabilir() {
        ekle("Final");
        Goal g = goals.findByTitle("Final");
        assertEquals(GoalService.Result.SUCCESS,
                goals.updateGoal(g, "Final", "yeni", bugun, bugun, 90, Priority.YUKSEK));
        assertEquals(90, g.getTargetMinutes());
    }

    @Test
    void hedefSilinceGorevleriDeSilinir() {
        ekle("Final");
        ekle("Kalan");
        assertEquals(TaskService.Result.SUCCESS,
                new TaskService(goals).addTask(goals.findByTitle("Final"), "Görev", "", Priority.ORTA,
                        bugun.plusDays(1), LocalTime.of(9, 0), LocalTime.of(10, 0)));
        assertEquals(GoalService.Result.DELETED, goals.deleteGoal(goals.findByTitle("Final")));
        ac();
        users.login("ali", "Sifre.12");
        assertEquals(1, goals.listGoals().size());
        assertTrue(goals.listGoals().get(0).getTasks().isEmpty());
    }

    @Test
    void ornekVeriSadeceIlkAcilistaGelir() {
        assertEquals(2, users.getUsers().get(MockData.TEST_USERNAME).getGoals().size());
        ekle("Final");
        ac();
        assertEquals(2, users.getUsers().get(MockData.TEST_USERNAME).getGoals().size());
    }

    private GoalService.Result tarihle(Goal g, LocalDate baslangic, LocalDate bitis) {
        return goals.updateGoal(g, "Final", "", baslangic, bitis, 60, Priority.ORTA);
    }

    @Test
    void hedefUzatilirAmaGorevDisaridaKalacakKadarKisaltilamaz() {
        ekle("Final");
        Goal g = goals.findByTitle("Final");
        new TaskService(goals).addTask(g, "Görev", "", Priority.ORTA, bugun.plusDays(5),
                LocalTime.of(9, 0), LocalTime.of(10, 0));
        assertEquals(GoalService.Result.SUCCESS, tarihle(g, bugun, bugun.plusDays(30)));
        assertEquals(GoalService.Result.SUCCESS, tarihle(g, bugun.plusDays(5), bugun.plusDays(5)));
        assertEquals(GoalService.Result.TASKS_OUT_OF_RANGE, tarihle(g, bugun, bugun.plusDays(4)));
        assertEquals(GoalService.Result.TASKS_OUT_OF_RANGE, tarihle(g, bugun.plusDays(6), bugun.plusDays(9)));
        assertEquals(bugun.plusDays(5), g.getEndDate());
    }

    @Test
    void zatenDisaridaOlanGorevHedefiKilitlemez() {
        ekle("Final");
        Goal g = goals.findByTitle("Final");
        assertEquals(TaskService.Result.SUCCESS,
                new TaskService(goals).addTask(g, "Görev", "", Priority.ORTA, bugun.plusDays(1),
                        LocalTime.of(9, 0), LocalTime.of(10, 0)));
        g.getTasks().get(0).setDueDate(bugun.plusDays(50));
        assertEquals(GoalService.Result.SUCCESS, tarihle(g, bugun, bugun.plusDays(12)));
    }
}
