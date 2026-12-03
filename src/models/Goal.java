package models;

import datastructures.MyLinkedList;

import java.time.LocalDate;

// Ulaşılmak istenen büyük hedef. Sadece veri tutar; hesap ve kontrol servislerdedir.
public class Goal {

    private final int id;
    private String title;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private int targetMinutes;
    private Priority priority;
    // Görevler hedefin içinde durur, böylece hedef silinince görevleri de silinmiş olur
    private final MyLinkedList<Task> tasks = new MyLinkedList<>();

    public Goal(int id, String title, String description, LocalDate startDate, LocalDate endDate,
                int targetMinutes, Priority priority) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.targetMinutes = targetMinutes;
        this.priority = priority;
    }

    public int getId() {
        return id;
    }
    public String getTitle() {
        return title;
    }
    public String getDescription() {
        return description;
    }
    public LocalDate getStartDate() {
        return startDate;
    }
    public LocalDate getEndDate() {
        return endDate;
    }
    public int getTargetMinutes() {
        return targetMinutes;
    }
    public Priority getPriority() {
        return priority;
    }
    public MyLinkedList<Task> getTasks() {
        return tasks;
    }

    // Setter'lar eski değeri döndürür; kayıt başarısız olursa geri dönmek kolay olur
    public String setTitle(String title) {
        String old = this.title;
        this.title = title;
        return old;
    }
    public String setDescription(String description) {
        String old = this.description;
        this.description = description;
        return old;
    }
    public LocalDate setStartDate(LocalDate startDate) {
        LocalDate old = this.startDate;
        this.startDate = startDate;
        return old;
    }
    public LocalDate setEndDate(LocalDate endDate) {
        LocalDate old = this.endDate;
        this.endDate = endDate;
        return old;
    }
    public int setTargetMinutes(int targetMinutes) {
        int old = this.targetMinutes;
        this.targetMinutes = targetMinutes;
        return old;
    }
    public Priority setPriority(Priority priority) {
        Priority old = this.priority;
        this.priority = priority;
        return old;
    }
}
