package services;

import data.FileManager;
import datastructures.MyLinkedList;
import models.Goal;
import models.Priority;
import models.StudySession;
import models.Task;
import models.TaskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;

public class ProgressServiceTest {

    @TempDir
    Path klasor;

    private final LocalDate bugun = LocalDate.now();
    private UserService users;
    private TaskService tasks;
    private ProgressService progress;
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
        progress = new ProgressService(goals);

        users.register("ali", "Ali", "ali@gmail.com", "BM", "Sifre.12", "Sifre.12");
        users.login("ali", "Sifre.12");
        goals.addGoal("A", "", bugun, bugun.plusDays(20), 600, Priority.ORTA);
        goals.addGoal("B", "", bugun, bugun.plusDays(20), 600, Priority.ORTA);
        a = goals.findByTitle("A");
        b = goals.findByTitle("B");
    }

    private Task ekle(Goal goal, String ad) {
        assertEquals(TaskService.Result.SUCCESS, tasks.addTask(goal, ad, "", Priority.ORTA, bugun,
                LocalTime.of(10, 0), LocalTime.of(11, 0)));
        return goal.getTasks().get(goal.getTasks().size() - 1);
    }

    private void calis(Task task, int kacGunOnce, int dakika) {
        task.getSessions().add(new StudySession(task, bugun.minusDays(kacGunOnce), dakika, ""));
    }

    @Test
    void kayitVeSeriServisinSaatiniKullanir() {
        LocalDate gun = LocalDate.of(2030, 3, 10);
        Clock saat = Clock.fixed(gun.atTime(8, 0).atZone(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault());
        GoalService g = new GoalService(users, new FileManager(klasor.resolve("diger.csv")), saat);
        assertEquals(GoalService.Result.SUCCESS, g.addGoal("C", "", gun, gun.plusDays(5), 600, Priority.ORTA));
        Goal c = g.findByTitle("C");
        assertEquals(TaskService.Result.SUCCESS, new TaskService(g, saat).addTask(c, "x", "", Priority.ORTA, gun,
                LocalTime.of(10, 0), LocalTime.of(11, 0)));
        Task t = c.getTasks().get(0);
        ProgressService p = new ProgressService(g);
        assertEquals(ProgressService.Result.SUCCESS, p.recordSession(t, 30, ""));
        assertEquals(gun, t.getSessions().get(0).getDate());
        assertEquals(30, p.getStudiedMinutesOn(gun));
        assertEquals(1, p.getStreakDays());
    }

    @Test
    void seriArdisikGunleriSayar() {
        Task t = ekle(a, "Okuma");
        calis(t, 0, 30);
        calis(t, 1, 30);
        calis(t, 2, 30);
        calis(t, 4, 30);
        assertEquals(3, progress.getStreakDays());
    }

    @Test
    void bugunCalisilmadiysaSeriDundenSayilir() {
        Task t = ekle(a, "Okuma");
        calis(t, 1, 30);
        calis(t, 2, 30);
        assertEquals(2, progress.getStreakDays());
    }

    @Test
    void dunCalisilmadiysaSeriSifirdir() {
        assertEquals(0, progress.getStreakDays());
        Task t = ekle(a, "Okuma");
        calis(t, 2, 30);
        assertEquals(0, progress.getStreakDays());
    }

    @Test
    void ayniGunIkiKayitSeriyiIkiKezSaymaz() {
        Task t1 = ekle(a, "Okuma");
        Task t2 = ekle(b, "Yazma");
        calis(t1, 0, 30);
        calis(t2, 0, 45);
        assertEquals(1, progress.getStreakDays());
    }

    @Test
    void sonKayitlarEnYenidenEskiyeSiralanir() {
        Task t = ekle(a, "Okuma");
        calis(t, 3, 10);
        calis(t, 1, 20);
        calis(t, 2, 30);

        MyLinkedList<StudySession> son2 = progress.getRecentSessions(2);
        assertEquals(2, son2.size());
        StudySession ilk = assertInstanceOf(StudySession.class, son2.get(0));
        assertEquals(bugun.minusDays(1), ilk.getDate());
        assertEquals(bugun.minusDays(2), son2.get(1).getDate());
        assertSame(t, ilk.getTask());

        assertEquals(3, progress.getRecentSessions(10).size());
        assertTrue(progress.getRecentSessions(0).isEmpty());
    }

    @Test
    void dakikaHedefBazindaAyriSayilir() {
        Task t1 = ekle(a, "Okuma");
        Task t2 = ekle(a, "Tekrar");
        Task t3 = ekle(b, "Yazma");
        calis(t1, 0, 30);
        calis(t2, 1, 20);
        calis(t3, 0, 15);
        assertEquals(50, progress.getStudiedMinutes(a));
        assertEquals(15, progress.getStudiedMinutes(b));
        assertEquals(65, progress.getTotalMinutes());
    }

    @Test
    void tamamlananGorevPlanlananSureKadarSayilir() {
        Task t = ekle(a, "Okuma");
        assertEquals(0, progress.getStudiedMinutes(a));
        tasks.setStatus(t, TaskStatus.TAMAMLANDI);
        assertEquals(60, progress.getStudiedMinutes(a));
        assertEquals(60, progress.getTotalMinutes());
    }

    @Test
    void tamamlananGorevdeDahaUzunKayitVarsaKayitSayilir() {
        Task kisa = ekle(a, "Kisa");
        Task uzun = ekle(b, "Uzun");
        calis(kisa, 0, 20);
        calis(uzun, 0, 90);
        tasks.setStatus(kisa, TaskStatus.TAMAMLANDI);
        tasks.setStatus(uzun, TaskStatus.TAMAMLANDI);
        assertEquals(60, progress.getStudiedMinutes(a));
        assertEquals(90, progress.getStudiedMinutes(b));
    }

    @Test
    void tamamlandiGeriAlininceSureKayittanHesaplanir() {
        Task t = ekle(a, "Okuma");
        calis(t, 0, 20);
        tasks.setStatus(t, TaskStatus.TAMAMLANDI);
        assertEquals(60, progress.getStudiedMinutes(a));
        assertEquals(TaskService.Result.UNDONE, tasks.undo());
        assertEquals(20, progress.getStudiedMinutes(a));
    }

    @Test
    void hataliCalismaKaydiReddedilirVeEklenmez() {
        Task t = ekle(a, "Okuma");
        assertFalse(progress.addSession(t, -5, ""));
        assertFalse(progress.addSession(t, 30, "not;ayraç"));
        Task yabanci = new Task(999, "x", "", Priority.ORTA, bugun,
                LocalTime.of(9, 0), LocalTime.of(10, 0), TaskStatus.BEKLIYOR);
        assertFalse(progress.addSession(yabanci, 30, ""));
        assertTrue(t.getSessions().isEmpty());
        assertTrue(yabanci.getSessions().isEmpty());
    }

    @Test
    void basariliKayitBugunTarihiyleEklenir() {
        Task t = ekle(a, "Okuma");
        assertTrue(progress.addSession(t, 40, "iyi"));
        StudySession s = assertInstanceOf(StudySession.class, t.getSessions().get(0));
        assertEquals(bugun, s.getDate());
        assertEquals(40, s.getMinutes());
        assertEquals("iyi", s.getNote());
    }

    @Test
    void cikisYapincaHesaplarSifirlanir() {
        Task t = ekle(a, "Okuma");
        calis(t, 0, 30);
        tasks.setStatus(t, TaskStatus.TAMAMLANDI);
        users.logout();
        assertEquals(0, progress.getOverallPercent());
        assertEquals(0, progress.getCompletedTaskCount());
        assertEquals(0, progress.getTotalMinutes());
        assertEquals(0, progress.getStreakDays());
        assertTrue(progress.getOverdueTasks().isEmpty());
    }

    @Test
    void recordSessionDetayliSonucVeGunlukLimit() {
        Task t = ekle(a, "Okuma");
        assertEquals(ProgressService.Result.NOT_FOUND, progress.recordSession(null, 30, ""));
        assertEquals(ProgressService.Result.INVALID_DURATION, progress.recordSession(t, 0, ""));
        assertEquals(ProgressService.Result.INVALID_CHARACTER, progress.recordSession(t, 30, "a;b"));
        calis(ekle(b, "Uzun"), 0, 1400);
        assertEquals(ProgressService.Result.DAILY_LIMIT_EXCEEDED, progress.recordSession(t, 41, "fazla"));
        assertEquals(ProgressService.Result.SUCCESS, progress.recordSession(t, 40, "son"));
        assertEquals(1440, progress.getStudiedMinutesOn(bugun));
    }

    @Test
    void sonKayitSilininceOncekiKayitKalirVeSureGeriGelir() {
        Task t = ekle(a, "Okuma");
        assertEquals(ProgressService.Result.NO_SESSION, progress.removeLastSession(t));
        progress.addSession(t, 10, "ilk");
        progress.addSession(t, 50, "son");
        assertEquals(ProgressService.Result.SESSION_DELETED, progress.removeLastSession(t));
        assertEquals(1, t.getSessions().size());
        assertEquals("ilk", t.getSessions().get(0).getNote());
        assertEquals(50, progress.getRemainingMinutes(t));
        assertEquals(ProgressService.Result.NOT_FOUND, progress.removeLastSession(null));
    }

    @Test
    void planlananSureAsilabilirKalanSifirdaKalir() {
        Task t = ekle(a, "Okuma");
        assertEquals(ProgressService.Result.SUCCESS, progress.recordSession(t, 40, ""));
        assertEquals(20, progress.getRemainingMinutes(t));
        assertEquals(ProgressService.Result.SUCCESS, progress.recordSession(t, 50, ""));
        assertEquals(0, progress.getRemainingMinutes(t));
        assertEquals(90, progress.getStudiedMinutes(t));
        tasks.setStatus(t, TaskStatus.TAMAMLANDI);
        assertEquals(90, progress.getStudiedMinutes(t));
    }
}
