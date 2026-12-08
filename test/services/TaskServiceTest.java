package services;

import data.FileManager;
import datastructures.MyQueue;
import models.Goal;
import models.Priority;
import models.Task;
import models.TaskStatus;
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

// Plan ve ilerleme servisleri de aynı görev verisini okuduğu için burada birlikte denenir
public class TaskServiceTest {

    @TempDir
    Path klasor;

    private final LocalDate bugun = LocalDate.now();
    private final Clock sabahSaat8 = Clock.fixed(
            bugun.atTime(8, 0).atZone(ZoneId.systemDefault()).toInstant(),
            ZoneId.systemDefault());
    private UserService users;
    private GoalService goals;
    private TaskService tasks;
    private Goal a;
    private Goal b;

    private void ac() {
        FileManager fm = new FileManager(klasor.resolve("users.csv"));
        users = new UserService(fm);
        goals = new GoalService(users, fm, sabahSaat8);
        tasks = new TaskService(goals, sabahSaat8);
    }

    @BeforeEach
    void hazirla() {
        ac();
        users.register("ali", "Ali", "ali@gmail.com", "BM", "Sifre.12", "Sifre.12");
        users.register("veli", "Veli", "veli@gmail.com", "BM", "Sifre.12", "Sifre.12");
        users.login("ali", "Sifre.12");
        goals.addGoal("A", "", bugun, bugun.plusDays(20), 60, Priority.ORTA);
        goals.addGoal("B", "", bugun, bugun.plusDays(20), 60, Priority.ORTA);
        a = goals.findByTitle("A");
        b = goals.findByTitle("B");
    }

    private Task ekle(Goal goal, String ad, Priority oncelik, LocalDate tarih, int saat) {
        assertEquals(TaskService.Result.SUCCESS, tasks.addTask(goal, ad, "", oncelik, tarih,
                LocalTime.of(saat, 0), LocalTime.of(saat + 1, 30)));
        return goal.getTasks().get(goal.getTasks().size() - 1);
    }

    @Test
    void hataliGorevReddedilir() {
        assertEquals(TaskService.Result.INVALID_TIME_RANGE, tasks.addTask(a, "x", "", Priority.ORTA, bugun,
                LocalTime.of(10, 0), LocalTime.of(10, 0)));
        assertEquals(TaskService.Result.EMPTY_FIELDS, tasks.addTask(a, "x", "", null, bugun,
                LocalTime.of(10, 0), LocalTime.of(11, 0)));
        assertEquals(TaskService.Result.NOT_FOUND, tasks.addTask(null, "x", "", Priority.ORTA, bugun,
                LocalTime.of(10, 0), LocalTime.of(11, 0)));
    }

    @Test
    void hicIslemYokkenGeriAl() {
        assertEquals(TaskService.Result.NOTHING_TO_UNDO, tasks.undo());
        users.logout();
        assertEquals(TaskService.Result.NOTHING_TO_UNDO, tasks.undo());
    }

    @Test
    void silinenGorevEskiYerineDonerVeDosyayaYazilir() {
        ekle(a, "1", Priority.ORTA, bugun, 9);
        Task iki = ekle(a, "2", Priority.ORTA, bugun, 10);
        ekle(a, "3", Priority.ORTA, bugun, 11);
        assertEquals(TaskService.Result.DELETED, tasks.deleteTask(iki));
        assertEquals(2, a.getTasks().size());
        assertEquals(TaskService.Result.UNDONE, tasks.undo());
        ac();
        users.login("ali", "Sifre.12");
        assertEquals("2", goals.findByTitle("A").getTasks().get(1).getTitle());
    }

    @Test
    void islemlerSondanBasaGeriAlinir() {
        Task t = ekle(a, "ilk", Priority.ORTA, bugun, 9);
        tasks.updateTask(t, b, "yeni", "", Priority.ACIL, bugun, LocalTime.of(8, 0), LocalTime.of(9, 0));
        tasks.setStatus(t, TaskStatus.TAMAMLANDI);
        assertSame(b, tasks.findGoalOf(t));

        tasks.undo();
        assertEquals(TaskStatus.BEKLIYOR, t.getStatus());
        assertEquals("yeni", t.getTitle());
        tasks.undo();
        assertEquals("ilk", t.getTitle());
        assertEquals(Priority.ORTA, t.getPriority());
        assertSame(a, tasks.findGoalOf(t));
        assertTrue(b.getTasks().isEmpty());
    }

    @Test
    void silinenHedefinIslemiAtlanir() {
        Task t = ekle(a, "a", Priority.ORTA, bugun, 9);
        tasks.deleteTask(t);
        tasks.deleteTask(ekle(b, "b", Priority.ORTA, bugun, 9));
        goals.deleteGoal(b);
        assertEquals(TaskService.Result.UNDONE, tasks.undo());
        assertSame(a, tasks.findGoalOf(t));
    }

    @Test
    void baskasininGoreviDegistirilemez() {
        Task t = ekle(a, "a", Priority.ORTA, bugun, 9);
        tasks.setStatus(t, TaskStatus.DEVAM_EDIYOR);
        users.login("veli", "Sifre.12");
        assertEquals(TaskService.Result.NOT_FOUND, tasks.deleteTask(t));
        assertEquals(TaskService.Result.NOTHING_TO_UNDO, tasks.undo());
        assertFalse(new ProgressService(goals).addSession(t, 10, ""));
    }

    @Test
    void enAcilGorev() {
        assertNull(tasks.getMostUrgent());
        ekle(a, "düşük", Priority.DUSUK, bugun.plusDays(1), 8);
        ekle(a, "acil geç", Priority.ACIL, bugun.plusDays(2), 9);
        Task acil = ekle(b, "acil erken", Priority.ACIL, bugun.plusDays(1), 9);
        assertSame(acil, tasks.getMostUrgent());
        tasks.setStatus(acil, TaskStatus.TAMAMLANDI);
        assertEquals("acil geç", tasks.getMostUrgent().getTitle());
    }

    @Test
    void enAcilGorevdeBugunVeGecikmisOneGecer() {
        ekle(a, "ileride acil", Priority.ACIL, bugun.plusDays(10), 9);
        Task bugunku = ekle(a, "bugün", Priority.DUSUK, bugun, 9);
        assertSame(bugunku, tasks.getMostUrgent());
        Task gecikmis = ekle(b, "gecikmiş", Priority.ORTA, bugun, 9);
        gecikmis.setDueDate(bugun.minusDays(3));
        assertSame(gecikmis, tasks.getMostUrgent());
        tasks.setStatus(gecikmis, TaskStatus.TAMAMLANDI);
        tasks.setStatus(bugunku, TaskStatus.TAMAMLANDI);
        assertEquals("ileride acil", tasks.getMostUrgent().getTitle());
    }

    @Test
    void devamEdenGorevGecikinceDurumunuKorur() {
        a.setStartDate(bugun.minusDays(10));
        Task t = ekle(a, "eski", Priority.ORTA, bugun, 9);
        assertEquals(TaskService.Result.SUCCESS, tasks.setStatus(t, TaskStatus.DEVAM_EDIYOR));
        t.setDueDate(bugun.minusDays(1));
        ProgressService progress = new ProgressService(goals);
        assertEquals(1, progress.getOverdueTasks().size());
        assertEquals(TaskStatus.DEVAM_EDIYOR, t.getStatus());
        assertEquals(TaskService.Result.SUCCESS, tasks.setStatus(t, TaskStatus.TAMAMLANDI));
        assertTrue(progress.getOverdueTasks().isEmpty());
    }

    @Test
    void gecmisTarihliGorevGecikir() {
        a.setStartDate(bugun.minusDays(10));
        Task t = ekle(a, "eski", Priority.ORTA, bugun, 9);
        t.setDueDate(bugun.minusDays(1));
        ProgressService progress = new ProgressService(goals);
        assertEquals(1, progress.getOverdueTasks().size());
        assertEquals(TaskStatus.GECIKTI, t.getStatus());
        tasks.updateTask(t, a, "eski", "", Priority.ORTA, bugun, LocalTime.of(9, 0), LocalTime.of(10, 0));
        assertTrue(progress.getOverdueTasks().isEmpty());
        assertEquals(TaskStatus.BEKLIYOR, t.getStatus());
        ac();
        users.login("ali", "Sifre.12");
        assertEquals(TaskStatus.BEKLIYOR, goals.findByTitle("A").getTasks().get(0).getStatus());
    }

    @Test
    void gunlukVeHaftalikPlanSiralidir() {
        LocalDate pazartesi = bugun.with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY));
        ekle(a, "öğle", Priority.ACIL, pazartesi, 12);
        ekle(b, "sabah", Priority.DUSUK, pazartesi, 8);
        ekle(a, "pazar", Priority.ORTA, pazartesi.plusDays(6), 9);
        ekle(a, "sonraki hafta", Priority.ORTA, pazartesi.plusDays(7), 0);

        StudyPlanService plan = new StudyPlanService(goals);
        MyQueue<Task> gun = plan.getDailyPlan(pazartesi);
        assertEquals(2, gun.size());
        assertEquals("sabah", gun.dequeue().getTitle());
        assertEquals("öğle", gun.dequeue().getTitle());
        assertEquals(3, plan.getWeeklyPlan(pazartesi.plusDays(6)).size());
    }

    @Test
    void kayitliSureninAltinaKisaltmaVeGeriAlmaReddedilir() {
        goals.addGoal("C", "", bugun, bugun.plusDays(20), 600, Priority.ORTA);
        Goal c = goals.findByTitle("C");
        LocalDate yarin = bugun.plusDays(1);
        LocalTime on = LocalTime.of(10, 0);
        tasks.addTask(c, "x", "", Priority.ORTA, yarin, on, LocalTime.of(11, 0));
        Task t = c.getTasks().get(0);
        assertEquals(TaskService.Result.SUCCESS,
                tasks.updateTask(t, c, "x", "", Priority.ORTA, yarin, on, LocalTime.of(16, 0)));
        ProgressService progress = new ProgressService(goals);
        assertTrue(progress.addSession(t, 360, ""));
        assertEquals(TaskService.Result.DURATION_BELOW_STUDIED,
                tasks.updateTask(t, c, "x", "", Priority.ORTA, yarin, on, LocalTime.of(11, 0)));
        assertEquals(TaskService.Result.UNDO_BELOW_STUDIED, tasks.undo());
        assertEquals(360, t.getEstimatedMinutes());
        progress.removeLastSession(t);
        assertEquals(TaskService.Result.UNDONE, tasks.undo());
        assertEquals(60, t.getEstimatedMinutes());
    }

    @Test
    void geriAlGoreviHedefTarihlerininDisinaCikaramaz() {
        goals.addGoal("C", "", bugun, bugun.plusDays(20), 600, Priority.ORTA);
        Goal c = goals.findByTitle("C");
        LocalTime on = LocalTime.of(10, 0);
        LocalTime onBir = LocalTime.of(11, 0);
        tasks.addTask(c, "x", "", Priority.ORTA, bugun.plusDays(15), on, onBir);
        Task t = c.getTasks().get(0);
        tasks.updateTask(t, c, "x", "", Priority.ORTA, bugun.plusDays(2), on, onBir);
        goals.updateGoal(c, "C", "", bugun, bugun.plusDays(5), 600, Priority.ORTA);
        assertEquals(TaskService.Result.UNDO_OUT_OF_RANGE, tasks.undo());
        assertEquals(bugun.plusDays(2), t.getDueDate());
        goals.updateGoal(c, "C", "", bugun, bugun.plusDays(20), 600, Priority.ORTA);
        assertEquals(TaskService.Result.UNDONE, tasks.undo());
        assertEquals(bugun.plusDays(15), t.getDueDate());

        tasks.deleteTask(t);
        goals.updateGoal(c, "C", "", bugun, bugun.plusDays(5), 600, Priority.ORTA);
        assertEquals(TaskService.Result.UNDO_OUT_OF_RANGE, tasks.undo());
        assertTrue(c.getTasks().isEmpty());
    }

    @Test
    void ilerlemeVeCalismaSuresi() {
        ProgressService progress = new ProgressService(goals);
        assertEquals(0, progress.getOverallPercent());
        Task t = ekle(a, "1", Priority.ORTA, bugun, 9);
        ekle(a, "2", Priority.ORTA, bugun, 9);
        ekle(b, "3", Priority.ORTA, bugun, 9);
        tasks.setStatus(t, TaskStatus.TAMAMLANDI);
        assertEquals(90, t.getEstimatedMinutes());
        assertEquals(50, progress.getCompletionPercent(a));
        assertEquals(33, progress.getOverallPercent());
        assertFalse(progress.addSession(t, 0, ""));
        assertTrue(progress.addSession(t, 45, "iyi geçti"));
        ac();
        users.login("ali", "Sifre.12");
        assertEquals(90, new ProgressService(goals).getTotalMinutes());
    }

    private TaskService.Result dene(Goal goal, LocalDate tarih) {
        return tasks.addTask(goal, "x", "", Priority.ORTA, tarih, LocalTime.of(9, 0), LocalTime.of(10, 0));
    }

    private TaskService.Result tasi(Task t, Goal goal, LocalDate tarih) {
        return tasks.updateTask(t, goal, "x", "", Priority.ORTA, tarih, LocalTime.of(9, 0), LocalTime.of(10, 0));
    }

    @Test
    void gorevTarihiHedefAraligindaOlmali() {
        a.setStartDate(bugun.minusDays(10));
        assertEquals(TaskService.Result.SUCCESS, dene(a, bugun));
        assertEquals(TaskService.Result.SUCCESS, dene(a, bugun.plusDays(20)));
        assertEquals(TaskService.Result.OUT_OF_GOAL_RANGE, dene(a, bugun.plusDays(21)));
        assertEquals(TaskService.Result.OUT_OF_GOAL_RANGE, dene(a, bugun.minusDays(11)));
        assertEquals(TaskService.Result.PAST_DATE, dene(a, bugun.minusDays(1)));
        assertEquals(2, a.getTasks().size());
    }

    @Test
    void ileriTarihliHedefeGorevEklenir() {
        goals.addGoal("İleri", "", bugun.plusDays(30), bugun.plusDays(40), 60, Priority.ORTA);
        Goal ileri = goals.findByTitle("İleri");
        assertEquals(TaskService.Result.SUCCESS, dene(ileri, bugun.plusDays(30)));
        assertEquals(TaskService.Result.OUT_OF_GOAL_RANGE, dene(ileri, bugun));
        // Başka hedefe taşınan görev yeni hedefin aralığına uymalı
        Task t = ekle(a, "x", Priority.ORTA, bugun, 9);
        assertEquals(TaskService.Result.OUT_OF_GOAL_RANGE, tasi(t, ileri, bugun));
        assertSame(a, tasks.findGoalOf(t));
    }

    @Test
    void gecikmisGorevEskiTarihiyleDuzenlenebilir() {
        a.setStartDate(bugun.minusDays(10));
        Task t = ekle(a, "eski", Priority.ORTA, bugun, 9);
        t.setDueDate(bugun.minusDays(2));
        assertEquals(TaskService.Result.SUCCESS, tasi(t, a, bugun.minusDays(2)));
        assertEquals(TaskService.Result.PAST_DATE, tasi(t, a, bugun.minusDays(1)));
        assertEquals(TaskService.Result.SUCCESS, tasi(t, a, bugun.plusDays(1)));
    }

    @Test
    void geceYarisiBitisVeBugununGecmisSaati() {
        assertEquals(TaskService.Result.SUCCESS, tasks.addTask(
                a, "gece", "", Priority.ORTA, bugun, LocalTime.of(20, 0), LocalTime.MIDNIGHT));
        Task gece = a.getTasks().get(a.getTasks().size() - 1);
        assertEquals(240, gece.getEstimatedMinutes());

        assertEquals(TaskService.Result.INVALID_TIME_RANGE, tasks.addTask(
                a, "sıfır", "", Priority.ORTA, bugun.plusDays(1), LocalTime.MIDNIGHT, LocalTime.MIDNIGHT));
        assertEquals(TaskService.Result.PAST_TIME, tasks.addTask(
                a, "geçmiş", "", Priority.ORTA, bugun, LocalTime.of(7, 0), LocalTime.of(8, 0)));
    }
}
