package models;

import datastructures.MyLinkedList;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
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

    public boolean isOverdue(LocalDateTime now) {
        boolean endsAtMidnight = endTime.equals(LocalTime.MIDNIGHT) && !startTime.equals(LocalTime.MIDNIGHT);
        LocalDateTime end = endsAtMidnight ? dueDate.plusDays(1).atStartOfDay() : dueDate.atTime(endTime);
        return end.isBefore(now);
    }

    // Ayrı alan olarak tutulmaz; saatler değişince süre de kendiliğinden doğru kalır
    // 00:00 bitişi gece yarısını (24:00) temsil eder
    public int getRecordedMinutes() {
        int minutes = 0;
        for (StudySession session : sessions) {
            minutes += session.getMinutes();
        }
        return minutes;
    }

    public int getEstimatedMinutes() {
        if (endTime.equals(LocalTime.MIDNIGHT) && !startTime.equals(LocalTime.MIDNIGHT)) {
            return 24 * 60 - (startTime.getHour() * 60 + startTime.getMinute());
        }
        return (int) Duration.between(startTime, endTime).toMinutes();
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
    public Priority setPriority(Priority priority) {
        Priority old = this.priority;
        this.priority = priority;
        return old;
    }
    public LocalDate setDueDate(LocalDate dueDate) {
        LocalDate old = this.dueDate;
        this.dueDate = dueDate;
        return old;
    }
    public LocalTime setStartTime(LocalTime startTime) {
        LocalTime old = this.startTime;
        this.startTime = startTime;
        return old;
    }
    public LocalTime setEndTime(LocalTime endTime) {
        LocalTime old = this.endTime;
        this.endTime = endTime;
        return old;
    }
    public TaskStatus setStatus(TaskStatus status) {
        TaskStatus old = this.status;
        this.status = status;
        return old;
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
