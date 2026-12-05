package services;

import datastructures.MyBinarySearchTree;
import datastructures.MyQueue;
import models.Goal;
import models.Task;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

// "Bugün ne çalışacağım?" sorusunu cevaplar. Plan saklanmaz, görevler değişince hep güncel kalır.
public class StudyPlanService {

    private static StudyPlanService instance;

    private final GoalService goalService;

    public StudyPlanService(GoalService goalService) {
        this.goalService = goalService;
    }

    // Tüm ekranlar aynı hedef verisini görsün diye tek nesne
    public static StudyPlanService getInstance() {
        if (instance == null) {
            instance = new StudyPlanService(GoalService.getInstance());
        }
        return instance;
    }

    // O günün görevleri, başlangıç saatine göre sıralı
    public MyQueue<Task> getDailyPlan(LocalDate day) {
        if (day == null) {
            return new MyQueue<>();
        }
        return plan(day, day);
    }

    // Verilen günün bulunduğu hafta, pazartesiden pazara
    public MyQueue<Task> getWeeklyPlan(LocalDate day) {
        if (day == null) {
            return new MyQueue<>();
        }
        LocalDate monday = day.with(DayOfWeek.MONDAY);
        return plan(monday, monday.plusDays(6));
    }

    // Ağaç tarih aralığını sıralı verir, kuyruk da görevleri yapılacakları sırayla sunar.
    // Anahtar tarih + saattir; sadece tarih olsaydı gün içindeki sıra kaybolurdu.
    private MyQueue<Task> plan(LocalDate from, LocalDate to) {
        MyBinarySearchTree<LocalDateTime, Task> tree = new MyBinarySearchTree<>();
        for (Goal goal : goalService.listGoals()) {
            for (Task task : goal.getTasks()) {
                tree.insert(task.getDueDate().atTime(task.getStartTime()), task);
            }
        }
        MyQueue<Task> queue = new MyQueue<>();
        for (Task task : tree.rangeQuery(from.atStartOfDay(), to.atTime(LocalTime.MAX))) {
            queue.enqueue(task);
        }
        return queue;
    }
}
