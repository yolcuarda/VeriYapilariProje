package services;

import datastructures.MyBinarySearchTree;
import datastructures.MyHashMap;
import datastructures.MyLinkedList;
import models.Goal;
import models.StudySession;
import models.Task;
import models.TaskStatus;
import utils.Validator;

import java.time.LocalDate;
import java.time.LocalDateTime;

// Yüzde ve toplamlar saklanmaz, her seferinde hesaplanır; böylece görevlerle hep uyumlu kalır
public class ProgressService {

    public static final int MAX_DAILY_MINUTES = 1440;

    public enum Result {
        SUCCESS("Çalışma süresi kaydedildi."),
        SESSION_DELETED("Son çalışma kaydı silindi."),
        NO_SESSION("Bu görevde silinecek kayıt yok."),
        NOT_FOUND("Görev bulunamadı."),
        INVALID_DURATION("Süre 1 ile " + MAX_DAILY_MINUTES + " dakika arasında olmalı."),
        DAILY_LIMIT_EXCEEDED("Bugünkü toplam çalışma süresi 24 saati (1440 dk) aşamaz."),
        TASK_LIMIT_EXCEEDED("Görevin planlanan süresi aşılamaz."),
        INVALID_CHARACTER("Notta " + Validator.SEPARATOR + " veya satır sonu karakteri kullanılamaz."),
        SAVE_FAILED("Çalışma kaydı dosyaya yazılamadı.");

        private final String message;

        Result(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }

    private static ProgressService instance;

    private final GoalService goalService;

    public ProgressService(GoalService goalService) {
        this.goalService = goalService;
    }

    // Tüm ekranlar aynı hedef verisini görsün diye tek nesne
    public static ProgressService getInstance() {
        if (instance == null) {
            instance = new ProgressService(GoalService.getInstance());
        }
        return instance;
    }

    // Çalışma süresini bugünün tarihiyle kaydeder, sonucu ayrıntılı döndürür
    public Result recordSession(Task task, int minutes, String note) {
        if (task == null || !isMine(task)) {
            return Result.NOT_FOUND;
        }
        if (minutes < 1 || minutes > MAX_DAILY_MINUTES) {
            return Result.INVALID_DURATION;
        }
        if (Validator.containsSeparator(note) || Validator.containsControlChar(note)) {
            return Result.INVALID_CHARACTER;
        }
        LocalDate today = LocalDate.now();
        if (getStudiedMinutesOn(today) + minutes > MAX_DAILY_MINUTES) {
            return Result.DAILY_LIMIT_EXCEEDED;
        }
        if (minutes > getRemainingMinutes(task)) {
            return Result.TASK_LIMIT_EXCEEDED;
        }
        StudySession session = new StudySession(task, today, minutes, GoalService.text(note));
        task.getSessions().add(session);
        if (!goalService.save()) {
            task.getSessions().remove(session);
            return Result.SAVE_FAILED;
        }
        return Result.SUCCESS;
    }

    // Çalışma süresini bugünün tarihiyle kaydeder, başarılıysa true döndürür
    public boolean addSession(Task task, int minutes, String note) {
        return recordSession(task, minutes, note) == Result.SUCCESS;
    }

    public Result removeLastSession(Task task) {
        if (task == null || !isMine(task)) {
            return Result.NOT_FOUND;
        }
        if (task.getSessions().isEmpty()) {
            return Result.NO_SESSION;
        }
        StudySession last = task.getSessions().get(task.getSessions().size() - 1);
        task.getSessions().remove(last);
        if (!goalService.save()) {
            task.getSessions().add(last);
            return Result.SAVE_FAILED;
        }
        return Result.SESSION_DELETED;
    }

    public int getRemainingMinutes(Task task) {
        int remaining = task.getEstimatedMinutes();
        for (StudySession session : task.getSessions()) {
            remaining -= session.getMinutes();
        }
        return Math.max(remaining, 0);
    }

    public int getStudiedMinutesOn(LocalDate date) {
        if (date == null) {
            return 0;
        }
        int minutes = 0;
        for (Goal goal : goalService.listGoals()) {
            for (Task task : goal.getTasks()) {
                for (StudySession session : task.getSessions()) {
                    if (date.equals(session.getDate())) {
                        minutes += session.getMinutes();
                    }
                }
            }
        }
        return minutes;
    }

    // Hedefin biten görev yüzdesi (0-100), görevi yoksa 0
    public int getCompletionPercent(Goal goal) {
        return percent(countCompleted(goal), goal.getTasks().size());
    }

    // Hedeflerin ortalaması değil, tüm görevlerin yüzdesi: tek görevli hedef sonucu çarpıtmaz
    public int getOverallPercent() {
        int total = 0;
        for (Goal goal : goalService.listGoals()) {
            total += goal.getTasks().size();
        }
        return percent(getCompletedTaskCount(), total);
    }

    // Profil ve genel yüzde aynı sayıyı kullansın diye ayrı metot
    public int getCompletedTaskCount() {
        int completed = 0;
        for (Goal goal : goalService.listGoals()) {
            completed += countCompleted(goal);
        }
        return completed;
    }

    // Hedef süreyle (targetMinutes) kıyaslanabilsin diye o hedefe çalışılan dakika
    public int getStudiedMinutes(Goal goal) {
        int minutes = 0;
        for (Task task : goal.getTasks()) {
            minutes += getStudiedMinutes(task);
        }
        return minutes;
    }

    public int getStudiedMinutes(Task task) {
        int minutes = 0;
        for (StudySession session : task.getSessions()) {
            minutes += session.getMinutes();
        }
        if (task.getStatus() == TaskStatus.TAMAMLANDI) {
            return Math.max(minutes, task.getEstimatedMinutes());
        }
        return minutes;
    }

    // Hedef bazlı hesabı kullanır, oturumlar ikinci kez gezilerek yazılmaz
    public int getTotalMinutes() {
        int minutes = 0;
        for (Goal goal : goalService.listGoals()) {
            minutes += getStudiedMinutes(goal);
        }
        return minutes;
    }

    // Sayı yerine liste döner ki ekran hangi görevlerin geciktiğini de gösterebilsin
    public MyLinkedList<Task> getOverdueTasks() {
        MyLinkedList<Task> overdue = new MyLinkedList<>();
        LocalDateTime now = goalService.now();
        for (Goal goal : goalService.listGoals()) {
            for (Task task : goal.getTasks()) {
                if (task.getStatus() != TaskStatus.TAMAMLANDI && task.isOverdue(now)) {
                    overdue.add(task);
                }
            }
        }
        return overdue;
    }

    // En yeni çalışma kayıtları önce. Ağaç tarihe göre sıralı verdiği için ayrıca sıralama yazılmadı.
    public MyLinkedList<StudySession> getRecentSessions(int limit) {
        MyBinarySearchTree<LocalDate, StudySession> byDate = new MyBinarySearchTree<>();
        for (Goal goal : goalService.listGoals()) {
            for (Task task : goal.getTasks()) {
                for (StudySession session : task.getSessions()) {
                    byDate.insert(session.getDate(), session);
                }
            }
        }
        MyLinkedList<StudySession> recent = new MyLinkedList<>();
        int skip = byDate.size() - limit;
        for (StudySession session : byDate.inorder()) {
            if (skip > 0) {
                skip--;
            } else {
                recent.add(0, session);
            }
        }
        return recent;
    }

    // Ara vermeden çalışılan gün sayısı. Bugün henüz çalışılmadıysa seri bozulmuş sayılmaz, dünden sayılır.
    public int getStreakDays() {
        MyHashMap<LocalDate, Boolean> studied = new MyHashMap<>();
        for (Goal goal : goalService.listGoals()) {
            for (Task task : goal.getTasks()) {
                for (StudySession session : task.getSessions()) {
                    studied.put(session.getDate(), true);
                }
            }
        }
        LocalDate day = LocalDate.now();
        if (!studied.containsKey(day)) {
            day = day.minusDays(1);
        }
        int streak = 0;
        while (studied.containsKey(day)) {
            streak++;
            day = day.minusDays(1);
        }
        return streak;
    }

    // Başkasının görevine çalışma süresi yazılamasın
    private boolean isMine(Task task) {
        for (Goal goal : goalService.listGoals()) {
            if (goal.getTasks().contains(task)) {
                return true;
            }
        }
        return false;
    }

    // Hedef ve genel ilerleme aynı sayımı kullandığı için ortak
    private static int countCompleted(Goal goal) {
        int completed = 0;
        for (Task task : goal.getTasks()) {
            if (task.getStatus() == TaskStatus.TAMAMLANDI) {
                completed++;
            }
        }
        return completed;
    }

    // Görevsiz hedefte sıfıra bölme hatası çıkmasın
    private static int percent(int part, int total) {
        return total == 0 ? 0 : part * 100 / total;
    }
}
