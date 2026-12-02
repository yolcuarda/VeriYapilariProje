package models;

import datastructures.MyLinkedList;

import java.time.LocalDate;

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

    public void setTitle(String title) {
        this.title = title;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
    public void setTargetMinutes(int targetMinutes) {
        this.targetMinutes = targetMinutes;
    }
    public void setPriority(Priority priority) {
        this.priority = priority;
    }
}
