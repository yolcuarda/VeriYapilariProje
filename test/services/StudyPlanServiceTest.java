package services;

import data.FileManager;
import datastructures.MyQueue;
import models.Goal;
import models.Priority;
import models.Task;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;

import static org.junit.jupiter.api.Assertions.*;

public class StudyPlanServiceTest {

    @TempDir
    Path klasor;

    private final LocalDate bugun = LocalDate.now();
    private final LocalDate pazartesi = bugun.with(TemporalAdjusters.next(DayOfWeek.MONDAY));
    private UserService users;
    private TaskService tasks;
    private StudyPlanService plan;
    private Goal a;
    private Goal b;

    @BeforeEach
    void hazirla() {
        FileManager fm = new FileManager(klasor.resolve("users.csv"));
        users = new UserService(fm);
        Clock sabahSaat8 = Clock.fixed(
                bugun.atTime(8, 0).atZone(ZoneId.systemDefault()).toInstant(),
                ZoneId.systemDefault());
        GoalService goals = new GoalService(users, fm, sabahSaat8);
        tasks = new TaskService(goals, sabahSaat8);
        plan = new StudyPlanService(goals);

        users.register("ali", "Ali", "ali@gmail.com", "BM", "Sifre.12", "Sifre.12");
        users.register("veli", "Veli", "veli@gmail.com", "BM", "Sifre.12", "Sifre.12");
        users.login("ali", "Sifre.12");
        goals.addGoal("A", "", bugun, bugun.plusDays(20), 600, Priority.ORTA);
        goals.addGoal("B", "", bugun, bugun.plusDays(20), 600, Priority.ORTA);
        a = goals.findByTitle("A");
        b = goals.findByTitle("B");
    }

    private void ekle(Goal goal, String ad, LocalDate tarih, int saat) {
        assertEquals(TaskService.Result.SUCCESS, tasks.addTask(goal, ad, "", Priority.ORTA, tarih,
                LocalTime.of(saat, 0), LocalTime.of(saat + 1, 0)));
    }

    private String siradaki(MyQueue<Task> kuyruk) {
        Task t = assertInstanceOf(Task.class, kuyruk.dequeue());
        return t.getTitle();
    }

    @Test
    void haftaPazartesidenPazaraKadardir() {
        ekle(a, "Önceki pazar", pazartesi.minusDays(1), 10);
        ekle(a, "Pazartesi", pazartesi, 10);
        ekle(b, "Pazar", pazartesi.plusDays(6), 10);
        ekle(a, "Sonraki pazartesi", pazartesi.plusDays(7), 10);

        MyQueue<Task> hafta = plan.getWeeklyPlan(pazartesi.plusDays(3));
        assertEquals(2, hafta.size());
        assertEquals("Pazartesi", siradaki(hafta));
        assertEquals("Pazar", siradaki(hafta));
        assertTrue(hafta.isEmpty());
    }

    @Test
    void pazarGunuSorulanHaftaGeriyePazartesiyeGider() {
        ekle(a, "Pazartesi", pazartesi, 10);
        assertEquals(1, plan.getWeeklyPlan(pazartesi.plusDays(6)).size());
    }

    @Test
    void ayniGunVeSaattekiGorevlerKaybolmaz() {
        ekle(a, "Birinci", pazartesi, 14);
        ekle(b, "İkinci", pazartesi, 14);
        MyQueue<Task> gun = plan.getDailyPlan(pazartesi);
        assertEquals(2, gun.size());
        assertEquals("Birinci", siradaki(gun));
        assertEquals("İkinci", siradaki(gun));
    }

    @Test
    void gunlukPlanBaskaGunuKatmaz() {
        ekle(a, "Bugünün", pazartesi, 22);

        ekle(a, "Yarının", pazartesi.plusDays(1), 0);
        MyQueue<Task> gun = plan.getDailyPlan(pazartesi);
        assertEquals(1, gun.size());
        assertEquals("Bugünün", siradaki(gun));
    }

    @Test
    void gorevOlmayanGunBosKuyrukDoner() {
        MyQueue<Task> gun = plan.getDailyPlan(pazartesi);
        assertTrue(gun.isEmpty());
        assertThrows(RuntimeException.class, gun::dequeue);
    }

    @Test
    void baskaKullanicininGorevleriPlandaGorunmez() {
        ekle(a, "Ali'nin görevi", pazartesi, 10);
        users.logout();
        users.login("veli", "Sifre.12");
        assertTrue(plan.getDailyPlan(pazartesi).isEmpty());
        assertTrue(plan.getWeeklyPlan(pazartesi).isEmpty());
    }

    @Test
    void nullTarihBosKuyrukDoner() {
        assertTrue(plan.getDailyPlan(null).isEmpty());
        assertTrue(plan.getWeeklyPlan(null).isEmpty());
    }
}
