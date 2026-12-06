package services;

import data.FileManager;
import models.Goal;
import models.Priority;
import models.Task;
import models.TaskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;

public class GecikmeTest {

    private static class AyarliSaat extends Clock {
        private Instant an;

        void git(LocalDateTime zaman) {
            an = zaman.atZone(ZoneId.systemDefault()).toInstant();
        }

        @Override
        public ZoneId getZone() {
            return ZoneId.systemDefault();
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return an;
        }
    }

    @TempDir
    Path klasor;

    private final LocalDate bugun = LocalDate.now();
    private final AyarliSaat saat = new AyarliSaat();
    private TaskService tasks;
    private ProgressService progress;
    private Goal hedef;

    @BeforeEach
    void hazirla() {
        saat.git(bugun.atTime(8, 0));
        FileManager fm = new FileManager(klasor.resolve("users.csv"));
        UserService users = new UserService(fm);
        GoalService goals = new GoalService(users, fm, saat);
        tasks = new TaskService(goals, saat);
        progress = new ProgressService(goals);
        users.register("ali", "Ali", "ali@gmail.com", "BM", "Sifre.12", "Sifre.12");
        users.login("ali", "Sifre.12");
        goals.addGoal("A", "", bugun, bugun.plusDays(3), 600, Priority.ORTA);
        hedef = goals.findByTitle("A");
    }

    private Task ekle(int baslangic, int bitis) {
        assertEquals(TaskService.Result.SUCCESS, tasks.addTask(hedef, "Gorev", "", Priority.ORTA, bugun,
                LocalTime.of(baslangic, 0), LocalTime.of(bitis, 0)));
        return hedef.getTasks().get(hedef.getTasks().size() - 1);
    }

    private void git(LocalDate gun, int saatDegeri, int dakika) {
        saat.git(gun.atTime(saatDegeri, dakika));
    }

    @Test
    void bitisSaatiGecinceGecikir() {
        Task t = ekle(9, 10);
        assertTrue(progress.getOverdueTasks().isEmpty());
        assertEquals(TaskStatus.BEKLIYOR, t.getStatus());
        git(bugun, 10, 0);
        assertTrue(progress.getOverdueTasks().isEmpty());
        git(bugun, 10, 1);
        assertEquals(1, progress.getOverdueTasks().size());
        assertEquals(TaskStatus.GECIKTI, t.getStatus());
    }

    @Test
    void devamEdenGorevBitisSaatiGecinceDurumunuKorur() {
        Task t = ekle(9, 10);
        assertEquals(TaskService.Result.SUCCESS, tasks.setStatus(t, TaskStatus.DEVAM_EDIYOR));
        git(bugun, 11, 0);
        assertEquals(1, progress.getOverdueTasks().size());
        assertEquals(TaskStatus.DEVAM_EDIYOR, t.getStatus());
    }

    @Test
    void tamamlananGorevGecikmez() {
        Task t = ekle(9, 10);
        assertEquals(TaskService.Result.SUCCESS, tasks.setStatus(t, TaskStatus.TAMAMLANDI));
        git(bugun.plusDays(1), 9, 0);
        assertTrue(progress.getOverdueTasks().isEmpty());
        assertEquals(TaskStatus.TAMAMLANDI, t.getStatus());
    }

    @Test
    void geceYarisiBitenGorevErtesiGunGecikir() {
        saat.git(bugun.atTime(8, 0));
        assertEquals(TaskService.Result.SUCCESS, tasks.addTask(hedef, "Gece", "", Priority.ORTA, bugun,
                LocalTime.of(23, 0), LocalTime.MIDNIGHT));
        git(bugun, 23, 59);
        assertTrue(progress.getOverdueTasks().isEmpty());
        git(bugun.plusDays(1), 0, 1);
        assertEquals(1, progress.getOverdueTasks().size());
    }

    @Test
    void saatiIleriAlinanGecikmisGorevBeklemeyeDoner() {
        Task t = ekle(9, 10);
        git(bugun, 10, 30);
        assertEquals(1, progress.getOverdueTasks().size());
        assertEquals(TaskStatus.GECIKTI, t.getStatus());
        assertEquals(TaskService.Result.SUCCESS, tasks.updateTask(t, hedef, "Gorev", "", Priority.ORTA, bugun,
                LocalTime.of(11, 0), LocalTime.of(12, 0)));
        assertTrue(progress.getOverdueTasks().isEmpty());
        assertEquals(TaskStatus.BEKLIYOR, t.getStatus());
    }

    @Test
    void gecikmisGorevBeklemeyeAlinamaz() {
        Task t = ekle(9, 10);
        git(bugun, 10, 30);
        assertEquals(1, progress.getOverdueTasks().size());
        assertEquals(TaskService.Result.SUCCESS, tasks.setStatus(t, TaskStatus.BEKLIYOR));
        assertEquals(TaskStatus.GECIKTI, t.getStatus());
    }
}
