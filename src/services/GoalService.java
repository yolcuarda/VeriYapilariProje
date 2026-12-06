package services;

import data.FileManager;
import data.mockData.MockData;
import datastructures.MyLinkedList;
import models.Goal;
import models.Priority;
import models.Task;
import models.TaskStatus;
import models.User;
import utils.DateUtils;
import utils.TextUtils;
import utils.Validator;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;

// Hedeflerin kuralları burada durur; ekran yanlış veri gönderse de kayıt bozulmaz
public class GoalService {

    public static final int MAX_DAILY_HOURS = 24;
    public static final int MAX_TITLE_LENGTH = 60;

    // Servis mesaj kutusu açmaz; sonucu döndürür, nasıl gösterileceğine ekran karar verir
    public enum Result {
        SUCCESS("Hedef kaydedildi."),
        DELETED("Hedef silindi."),
        NOT_LOGGED_IN("Önce giriş yapmalısın."),
        NOT_FOUND("Hedef bulunamadı."),
        EMPTY_FIELDS("Hedef adı ve öncelik boş olamaz."),
        TITLE_TOO_LONG("Hedef adı en fazla " + MAX_TITLE_LENGTH + " karakter olabilir."),
        INVALID_CHARACTER("Alanlarda " + Validator.SEPARATOR + " karakteri kullanılamaz."),
        INVALID_DATE_RANGE("Bitiş tarihi başlangıçtan önce olamaz."),
        PAST_DATE("Hedef tarihi bugünden önce olamaz."),
        INVALID_DURATION("Hedef süre 0'dan büyük olmalı."),
        DURATION_EXCEEDS_RANGE("Hedef süre seçilen tarih aralığına sığmıyor."),
        TASKS_OUT_OF_RANGE("Bu tarihlerin dışında görev kalıyor. Önce o görevlerin tarihini değiştir."),
        DUPLICATE_TITLE("Bu isimde bir hedef zaten var."),
        SAVE_FAILED("Hedef dosyaya yazılamadı.");

        private final String message;

        Result(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }

    private static GoalService instance;

    private final UserService userService;
    private final FileManager fileManager;
    private final Clock clock;
    private int lastGoalId;
    private int lastTaskId;

    public GoalService(UserService userService, FileManager fileManager) {
        this(userService, fileManager, Clock.systemDefaultZone());
    }

    GoalService(UserService userService, FileManager fileManager, Clock clock) {
        this.userService = userService;
        this.fileManager = fileManager;
        this.clock = clock;
        if (fileManager.hasSavedGoals()) {
            fileManager.loadGoals(userService.getUsers());
        } else {
            MockData.addSampleGoals(userService.getUsers().get(MockData.TEST_USERNAME), LocalDate.now(clock));
        }
        // Yeni id'ler en büyük id'den devam eder, böylece iki kayıt aynı id'yi almaz
        userService.getUsers().forEach((username, user) -> {
            for (Goal goal : user.getGoals()) {
                if (goal.getId() > lastGoalId) {
                    lastGoalId = goal.getId();
                }
                for (Task task : goal.getTasks()) {
                    if (task.getId() > lastTaskId) {
                        lastTaskId = task.getId();
                    }
                }
            }
        });
    }

    // Tüm ekranlar aynı veriyi görsün diye tek nesne
    public static GoalService getInstance() {
        if (instance == null) {
            instance = new GoalService(UserService.getInstance(), new FileManager());
        }
        return instance;
    }

    // Giriş yapan kullanıcının hedefleri, giriş yoksa boş liste.
    // Diğer servisler de görevlere buradan ulaşır; gecikme bu yüzden tek yerde güncellenir.
    public MyLinkedList<Goal> listGoals() {
        User user = userService.getCurrentUser();
        if (user == null) {
            return new MyLinkedList<>();
        }
        LocalDateTime now = now();
        for (Goal goal : user.getGoals()) {
            for (Task task : goal.getTasks()) {
                updateOverdue(task, now);
            }
        }
        return user.getGoals();
    }

    // Gecikme tarihe bağlıdır, kullanıcı bir şey yapmasa da değişir. Durum değiştiyse true döndürür.
    private static boolean updateOverdue(Task task, LocalDateTime now) {
        boolean overdue = task.isOverdue(now);
        if (overdue && task.getStatus() == TaskStatus.BEKLIYOR) {
            task.setStatus(TaskStatus.GECIKTI);
            return true;
        } else if (!overdue && task.getStatus() == TaskStatus.GECIKTI) {
            // Son tarihi ileri alınan görev artık gecikmiş sayılmaz
            task.setStatus(TaskStatus.BEKLIYOR);
            return true;
        }
        return false;
    }

    // Aynı isimli hedef eklenemediği için isim tek bir hedefi gösterir; yoksa null döndürür
    public Goal findByTitle(String title) {
        if (title == null) {
            return null;
        }
        for (Goal goal : listGoals()) {
            if (TextUtils.equalsIgnoreCase(goal.getTitle(), TextUtils.trim(title))) {
                return goal;
            }
        }
        return null;
    }

    // Önce listeye eklenir, dosyaya yazılamazsa çıkarılır; ekran ile dosya hep aynı kalır
    public Result addGoal(String title, String description, LocalDate startDate, LocalDate endDate,
                          int targetMinutes, Priority priority) {
        Result check = validate(null, title, description, startDate, endDate, targetMinutes, priority);
        if (check != Result.SUCCESS) {
            return check;
        }
        MyLinkedList<Goal> goals = listGoals();
        Goal goal = new Goal(lastGoalId + 1, TextUtils.trim(title), text(description),
                startDate, endDate, targetMinutes, priority);
        goals.add(goal);
        if (!save()) {
            goals.remove(goal);
            return Result.SAVE_FAILED;
        }
        lastGoalId++;
        return Result.SUCCESS;
    }

    // Yeni nesne yerine aynı hedef değişir, böylece görevleri ve sırası korunur
    public Result updateGoal(Goal goal, String title, String description, LocalDate startDate, LocalDate endDate,
                             int targetMinutes, Priority priority) {
        if (!listGoals().contains(goal)) {
            return Result.NOT_FOUND;
        }
        Result check = validate(goal, title, description, startDate, endDate, targetMinutes, priority);
        if (check != Result.SUCCESS) {
            return check;
        }
        if (leavesTaskOutside(goal, startDate, endDate)) {
            return Result.TASKS_OUT_OF_RANGE;
        }
        // Kayıt başarısız olursa geri dönebilmek için eski hâl saklanır
        Goal old = new Goal(goal.getId(), goal.getTitle(), goal.getDescription(), goal.getStartDate(),
                goal.getEndDate(), goal.getTargetMinutes(), goal.getPriority());
        fill(goal, TextUtils.trim(title), text(description), startDate, endDate, targetMinutes, priority);
        if (!save()) {
            fill(goal, old.getTitle(), old.getDescription(), old.getStartDate(), old.getEndDate(),
                    old.getTargetMinutes(), old.getPriority());
            return Result.SAVE_FAILED;
        }
        return Result.SUCCESS;
    }

    // Zaten dışarıda olan eski görevler sayılmaz, yoksa o hedefin adı bile değiştirilemezdi
    private static boolean leavesTaskOutside(Goal goal, LocalDate startDate, LocalDate endDate) {
        for (Task task : goal.getTasks()) {
            if (Validator.isInRange(task.getDueDate(), goal.getStartDate(), goal.getEndDate())
                    && !Validator.isInRange(task.getDueDate(), startDate, endDate)) {
                return true;
            }
        }
        return false;
    }

    // Görevler hedefin içinde olduğu için ayrıca silinmeleri gerekmez
    public Result deleteGoal(Goal goal) {
        MyLinkedList<Goal> goals = listGoals();
        int index = goals.indexOf(goal);
        if (index < 0) {
            return Result.NOT_FOUND;
        }
        goals.remove(goal);
        if (!save()) {
            goals.add(index, goal);
            return Result.SAVE_FAILED;
        }
        return Result.DELETED;
    }

    // Seçilen tarih aralığında fiziksel olarak ayrılabilecek en fazla saat
    public static int maxHoursForRange(LocalDate startDate, LocalDate endDate) {
        if (!Validator.isValidDateRange(startDate, endDate)) {
            return 0;
        }
        long days = DateUtils.daysUntil(endDate, startDate) + 1;
        long hours = days * MAX_DAILY_HOURS;
        int maxSafeHours = Integer.MAX_VALUE / 60;
        return hours > maxSafeHours ? maxSafeHours : (int) hours;
    }

    // Ekran da kontrol eder; burada tekrar edilmesi hatalı verinin dosyaya girmesini kesin olarak önler
    private Result validate(Goal self, String title, String description, LocalDate startDate, LocalDate endDate,
                            int targetMinutes, Priority priority) {
        if (userService.getCurrentUser() == null) {
            return Result.NOT_LOGGED_IN;
        }
        if (!Validator.isNotBlank(title) || priority == null) {
            return Result.EMPTY_FIELDS;
        }
        if (TextUtils.trim(title).length() > MAX_TITLE_LENGTH) {
            return Result.TITLE_TOO_LONG;
        }
        if (Validator.containsSeparator(title) || Validator.containsSeparator(description)) {
            return Result.INVALID_CHARACTER;
        }
        if (!Validator.isValidDateRange(startDate, endDate)) {
            return Result.INVALID_DATE_RANGE;
        }
        LocalDate today = LocalDate.now(clock);
        if (self == null) {
            if (startDate.isBefore(today) || endDate.isBefore(today)) {
                return Result.PAST_DATE;
            }
        } else if ((startDate.isBefore(today) && !startDate.equals(self.getStartDate()))
                || (endDate.isBefore(today) && !endDate.equals(self.getEndDate()))) {
            return Result.PAST_DATE;
        }
        if (!Validator.isPositive(targetMinutes)) {
            return Result.INVALID_DURATION;
        }
        long maxMinutes = (long) maxHoursForRange(startDate, endDate) * 60L;
        if (targetMinutes > maxMinutes) {
            return Result.DURATION_EXCEEDS_RANGE;
        }
        Goal same = findByTitle(title);
        return same != null && same != self ? Result.DUPLICATE_TITLE : Result.SUCCESS;
    }

    // Güncelleme ve geri dönüş aynı alanları yazdığı için ortak
    private static Goal fill(Goal goal, String title, String description, LocalDate startDate, LocalDate endDate,
                             int targetMinutes, Priority priority) {
        goal.setTitle(title);
        goal.setDescription(description);
        goal.setStartDate(startDate);
        goal.setEndDate(endDate);
        goal.setTargetMinutes(targetMinutes);
        goal.setPriority(priority);
        return goal;
    }

    // Aşağıdakiler public değil: sadece diğer servisler kullanır, ekranlar göremez

    // Boş bırakılan açıklama null gelebilir; dosyaya "null" yazılmasın
    static String text(String value) {
        return value == null ? "" : TextUtils.trim(value);
    }

    // Sayaç burada durur, çünkü en büyük id dosya okunurken bulunur
    int nextTaskId() {
        return ++lastTaskId;
    }

    // Her değişiklikte kaydedilir, program aniden kapansa da veri kaybolmaz
    boolean save() {
        return fileManager.saveGoals(userService.getUsers());
    }

    Clock clock() {
        return clock;
    }

    LocalDateTime now() {
        return LocalDateTime.now(clock);
    }

    // TaskService geri alma yığınını kullanıcıya göre ayırabilsin diye
    User currentUser() {
        return userService.getCurrentUser();
    }
}
