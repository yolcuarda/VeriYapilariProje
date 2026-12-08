package services;

import datastructures.MyHashMap;
import datastructures.MyLinkedList;
import datastructures.MyPriorityQueue;
import datastructures.MyStack;
import models.Goal;
import models.Priority;
import models.Task;
import models.TaskStatus;
import models.User;
import utils.TextUtils;
import utils.Validator;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

// Görev işlemleri ve geri alma burada toplanır ki her değişiklik aynı yoldan kaydedilsin
public class TaskService {

    public enum Result {
        SUCCESS("Görev kaydedildi."),
        DELETED("Görev silindi."),
        UNDONE("Son işlem geri alındı."),
        NOTHING_TO_UNDO("Geri alınacak işlem yok."),
        NOT_FOUND("Görev veya hedef bulunamadı."),
        EMPTY_FIELDS("Başlık, öncelik, tarih ve saatler boş olamaz."),
        INVALID_CHARACTER("Alanlarda " + Validator.SEPARATOR + " karakteri kullanılamaz."),
        INVALID_TIME_RANGE("Bitiş saati başlangıçtan sonra olmalı."),
        OUT_OF_GOAL_RANGE("Görev tarihi hedefin tarih aralığında olmalı."),
        PAST_DATE("Görev tarihi bugünden önce olamaz."),
        PAST_TIME("Bugün için geçmiş bir saate görev eklenemez."),
        DURATION_BELOW_STUDIED("Görevde kayıtlı süre bundan fazla. Önce son kaydı sil."),
        UNDO_BELOW_STUDIED("Geri alınamadı: kayıtlı süre eski süreden fazla."),
        UNDO_OUT_OF_RANGE("Geri alınamadı: görev hedef tarihlerinin dışında kalır."),
        SAVE_FAILED("Görev dosyaya yazılamadı.");

        private final String message;

        Result(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }

    // Bir işlem, yapılışı ve geri alınışıyla birlikte tutulur.
    // Böylece silme, düzenleme ve durum değişikliği aynı yığında saklanabilir.
    private static class Change {
        final Goal from;
        final Goal to;
        final Task task;
        final Runnable apply;
        final Runnable revert;

        Change(Goal from, Goal to, Task task, Runnable apply, Runnable revert) {
            this.from = from;
            this.to = to;
            this.task = task;
            this.apply = apply;
            this.revert = revert;
        }
    }

    private static TaskService instance;

    private final GoalService goalService;
    private final Clock clock;
    // Geri alma yığını kullanıcıya özeldir; hesap değişince başkasının işlemi geri alınmaz
    private final MyHashMap<String, MyStack<Change>> history = new MyHashMap<>();

    public TaskService(GoalService goalService) {
        this(goalService, goalService.clock());
    }

    TaskService(GoalService goalService, Clock clock) {
        this.goalService = goalService;
        this.clock = clock;
    }

    // Tüm ekranlar aynı geri alma geçmişini kullansın diye tek nesne
    public static TaskService getInstance() {
        if (instance == null) {
            instance = new TaskService(GoalService.getInstance());
        }
        return instance;
    }

    // Ekleme yığına girmez; geri al yalnızca silme ve değiştirmeyi kurtarmak içindir
    public Result addTask(Goal goal, String title, String description, Priority priority, LocalDate dueDate,
                          LocalTime startTime, LocalTime endTime) {
        if (!goalService.listGoals().contains(goal)) {
            return Result.NOT_FOUND;
        }
        Result check = validate(title, description, priority, dueDate, startTime, endTime);
        if (check != Result.SUCCESS) {
            return check;
        }
        check = validateDateTime(goal, dueDate, startTime, null, null);
        if (check != Result.SUCCESS) {
            return check;
        }
        Task task = new Task(goalService.nextTaskId(), TextUtils.trim(title), GoalService.text(description), priority,
                dueDate, startTime, endTime, TaskStatus.BEKLIYOR);
        goal.getTasks().add(task);
        if (!goalService.save()) {
            goal.getTasks().remove(task);
            return Result.SAVE_FAILED;
        }
        return Result.SUCCESS;
    }

    // Görev başka bir hedefe de taşınabilir
    public Result updateTask(Task task, Goal newGoal, String title, String description, Priority priority,
                             LocalDate dueDate, LocalTime startTime, LocalTime endTime) {
        Goal oldGoal = findGoalOf(task);
        if (oldGoal == null || !goalService.listGoals().contains(newGoal)) {
            return Result.NOT_FOUND;
        }
        Result check = validate(title, description, priority, dueDate, startTime, endTime);
        if (check != Result.SUCCESS) {
            return check;
        }
        check = validateDateTime(newGoal, dueDate, startTime, task.getDueDate(), task.getStartTime());
        if (check != Result.SUCCESS) {
            return check;
        }
        // Aynı nesne değiştiği için eski ve yeni hâl ayrı kopyalarda saklanır
        Task before = new Task(task.getId(), task.getTitle(), task.getDescription(), task.getPriority(),
                task.getDueDate(), task.getStartTime(), task.getEndTime(), task.getStatus());
        Task after = new Task(task.getId(), TextUtils.trim(title), GoalService.text(description), priority,
                dueDate, startTime, endTime, task.getStatus());
        if (after.getStatus() == TaskStatus.GECIKTI && !after.isOverdue(LocalDateTime.now(clock))) {
            after.setStatus(TaskStatus.BEKLIYOR);
        }
        if (shrinksBelowStudied(after.getEstimatedMinutes(), task.getEstimatedMinutes(), task)) {
            return Result.DURATION_BELOW_STUDIED;
        }
        int index = oldGoal.getTasks().indexOf(task);

        return perform(new Change(oldGoal, newGoal, task, () -> {
            copy(after, task);
            if (oldGoal != newGoal) {
                oldGoal.getTasks().remove(task);
                newGoal.getTasks().add(task);
            }
        }, () -> {
            copy(before, task);
            if (oldGoal != newGoal) {
                newGoal.getTasks().remove(task);
                putBack(oldGoal, index, task);
            }
        }));
    }

    // Yanlışlıkla tamamlandı işaretlenen görev de geri alınabilsin diye Change ile yapılır
    public Result setStatus(Task task, TaskStatus status) {
        Goal goal = findGoalOf(task);
        if (goal == null || status == null) {
            return Result.NOT_FOUND;
        }
        TaskStatus effective = status;
        if (effective == TaskStatus.BEKLIYOR && task.isOverdue(LocalDateTime.now(clock))) {
            effective = TaskStatus.GECIKTI;
        }
        if (task.getStatus() == effective) {
            return Result.SUCCESS;
        }
        TaskStatus old = task.getStatus();
        TaskStatus targetStatus = effective;
        return perform(new Change(goal, goal, task, () -> task.setStatus(targetStatus), () -> task.setStatus(old)));
    }

    // Görevin sırası saklanır, geri alınınca listede eski yerine döner
    public Result deleteTask(Task task) {
        Goal goal = findGoalOf(task);
        if (goal == null) {
            return Result.NOT_FOUND;
        }
        int index = goal.getTasks().indexOf(task);
        Result result = perform(new Change(goal, goal, task,
                () -> goal.getTasks().remove(task), () -> putBack(goal, index, task)));
        return result == Result.SUCCESS ? Result.DELETED : result;
    }

    // Yığın (LIFO) seçildi, çünkü en son yapılan işlem ilk geri alınmalı
    public Result undo() {
        User user = goalService.currentUser();
        if (user == null) {
            return Result.NOTHING_TO_UNDO;
        }
        MyStack<Change> stack = historyOf(user);
        MyLinkedList<Goal> goals = goalService.listGoals();
        while (!stack.isEmpty()) {
            Change change = stack.pop();
            if (!goals.contains(change.from) || !goals.contains(change.to)) {
                // Hedefi silinmiş bir görevin dönecek yeri yoktur, bir önceki işleme geçilir
                continue;
            }
            Result result = revert(change);
            if (result != Result.UNDONE) {
                stack.push(change);
            }
            return result;
        }
        return Result.NOTHING_TO_UNDO;
    }

    private Result revert(Change change) {
        Task task = change.task;
        LocalDate dateBefore = task.getDueDate();
        int minutesBefore = task.getEstimatedMinutes();
        boolean replaced = change.from != change.to || !change.from.getTasks().contains(task);
        change.revert.run();
        Result result = Result.UNDONE;
        if ((replaced || !task.getDueDate().equals(dateBefore))
                && !Validator.isInRange(task.getDueDate(), change.from.getStartDate(), change.from.getEndDate())) {
            result = Result.UNDO_OUT_OF_RANGE;
        } else if (shrinksBelowStudied(task.getEstimatedMinutes(), minutesBefore, task)) {
            result = Result.UNDO_BELOW_STUDIED;
        } else if (!goalService.save()) {
            result = Result.SAVE_FAILED;
        }
        if (result != Result.UNDONE) {
            change.apply.run();
        }
        return result;
    }

    private static boolean shrinksBelowStudied(int newMinutes, int oldMinutes, Task task) {
        return newMinutes < oldMinutes && newMinutes < task.getRecordedMinutes();
    }

    // Bitmemiş görevlerin en acili, yoksa null.
    // Kuyruk her seferinde kurulur; saklansaydı görev düzenlenince sırası eskimiş kalırdı.
    public Task getMostUrgent() {
        // İki kuyruk: aylar sonraki "Acil" görev, bugün yapılması gerekenin önüne geçmesin
        MyPriorityQueue<Task> due = new MyPriorityQueue<>();
        MyPriorityQueue<Task> later = new MyPriorityQueue<>();
        LocalDate today = LocalDate.now(clock);
        for (Goal goal : goalService.listGoals()) {
            for (Task task : goal.getTasks()) {
                if (task.getStatus() == TaskStatus.TAMAMLANDI) {
                    continue;
                }
                if (task.getDueDate().isAfter(today)) {
                    later.insert(task);
                } else {
                    due.insert(task);
                }
            }
        }
        if (!due.isEmpty()) {
            return due.peek();
        }
        return later.isEmpty() ? null : later.peek();
    }

    // Görev giriş yapan kullanıcıya ait değilse null döner, böylece başkasının görevi değiştirilemez
    public Goal findGoalOf(Task task) {
        for (Goal goal : goalService.listGoals()) {
            if (goal.getTasks().contains(task)) {
                return goal;
            }
        }
        return null;
    }

    // Uygula, kaydet, yığına koy adımları tek yerde; kaydedilemeyen işlem yığına girmez
    private Result perform(Change change) {
        change.apply.run();
        if (!goalService.save()) {
            change.revert.run();
            return Result.SAVE_FAILED;
        }
        historyOf(goalService.currentUser()).push(change);
        return Result.SUCCESS;
    }

    // Yığın ilk işlemde oluşur, hiç değişiklik yapmayan kullanıcı için yer tutulmaz
    private MyStack<Change> historyOf(User user) {
        MyStack<Change> stack = history.get(user.getUsername());
        if (stack == null) {
            stack = new MyStack<>();
            history.put(user.getUsername(), stack);
        }
        return stack;
    }

    // Ekleme ve düzenleme aynı kurallara uysun diye ortak
    private static Result validate(String title, String description, Priority priority, LocalDate dueDate,
                                   LocalTime startTime, LocalTime endTime) {
        if (!Validator.isNotBlank(title) || priority == null || dueDate == null
                || startTime == null || endTime == null) {
            return Result.EMPTY_FIELDS;
        }
        if (Validator.containsSeparator(title) || Validator.containsSeparator(description)) {
            return Result.INVALID_CHARACTER;
        }
        return Validator.isValidTimeRange(startTime, endTime) ? Result.SUCCESS : Result.INVALID_TIME_RANGE;
    }

    // Görev hedefin bir parçası olduğu için onun tarihleri dışına planlanamaz.
    // Tarihi/saati değişmeyen gecikmiş görev düzenlenebilir, yoksa adı bile düzeltilemezdi.
    private Result validateDateTime(Goal goal, LocalDate dueDate, LocalTime startTime,
                                    LocalDate oldDate, LocalTime oldStartTime) {
        if (!Validator.isInRange(dueDate, goal.getStartDate(), goal.getEndDate())) {
            return Result.OUT_OF_GOAL_RANGE;
        }
        LocalDate today = LocalDate.now(clock);
        if (dueDate.isBefore(today) && !dueDate.equals(oldDate)) {
            return Result.PAST_DATE;
        }
        LocalTime now = LocalTime.now(clock);
        boolean sameSlot = dueDate.equals(oldDate) && startTime.equals(oldStartTime);
        if (dueDate.equals(today) && startTime.isBefore(now) && !sameSlot) {
            return Result.PAST_TIME;
        }
        return Result.SUCCESS;
    }

    // Nesne değiştirilmez, alanları kopyalanır; listeler aynı görevi göstermeye devam eder
    private static Task copy(Task source, Task target) {
        target.setTitle(source.getTitle());
        target.setDescription(source.getDescription());
        target.setPriority(source.getPriority());
        target.setDueDate(source.getDueDate());
        target.setStartTime(source.getStartTime());
        target.setEndTime(source.getEndTime());
        target.setStatus(source.getStatus());
        return target;
    }

    // Liste bu arada kısalmış olabilir; eski sıra artık yoksa görev sona eklenir.
    // Listenin yeni boyunu döndürür.
    private static int putBack(Goal goal, int index, Task task) {
        MyLinkedList<Task> tasks = goal.getTasks();
        return tasks.add(index < tasks.size() ? index : tasks.size(), task);
    }
}
