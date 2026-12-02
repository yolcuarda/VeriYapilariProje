package models;

import datastructures.MyLinkedList;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

// Öncelik kuyruğu elemanları kıyaslayabilsin diye Comparable
public class Task implements Comparable<Task> {

    private final int id;
    private String title;
    private String description;
    private Priority priority;
    private LocalDate dueDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private TaskStatus status;
    // Çalışma kayıtları görevin içinde durur: görev silinince gider, geri alınınca döner
    private final MyLinkedList<StudySession> sessions = new MyLinkedList<>();

    public Task(int id, String title, String description, Priority priority, LocalDate dueDate,
                LocalTime startTime, LocalTime endTime, TaskStatus status) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.dueDate = dueDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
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
    public Priority getPriority() {
        return priority;
    }
    public LocalDate getDueDate() {
        return dueDate;
    }
    public LocalTime getStartTime() {
        return startTime;
    }
    public LocalTime getEndTime() {
        return endTime;
    }
    public TaskStatus getStatus() {
        return status;
    }
    public MyLinkedList<StudySession> getSessions() {
        return sessions;
    }

    // Ayrı alan olarak tutulmaz; saatler değişince süre de kendiliğinden doğru kalır
    public int getEstimatedMinutes() {
        return (int) Duration.between(startTime, endTime).toMinutes();
    }

    public void setTitle(String title) {
        this.title = title;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public void setPriority(Priority priority) {
        this.priority = priority;
    }
    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }
    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }
    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }
    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    // Kuyruk min-heap olduğu için öncelik ters kıyaslanır: ACIL "en küçük" sayılır ve ilk çıkar.
    // Öncelik eşitse tarihi, o da eşitse saati yakın olan öne geçer.
    @Override
    public int compareTo(Task other) {
        int result = other.priority.compareTo(priority);
        if (result == 0) {
            result = dueDate.compareTo(other.dueDate);
        }
        if (result == 0) {
            result = startTime.compareTo(other.startTime);
        }
        return result;
    }
}
