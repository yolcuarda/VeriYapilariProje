package models;

import java.time.LocalDate;

// "Bugün 45 dakika çalıştım" kaydı. Geçmişte olmuş bir olay değişmeyeceği için setter yok.
public class StudySession {

    private final Task task;
    private final LocalDate date;
    // Saat yerine dakika: ondalıklı sayı ve yuvarlama hatası olmaz
    private final int minutes;
    private final String note;

    public StudySession(Task task, LocalDate date, int minutes, String note) {
        this.task = task;
        this.date = date;
        this.minutes = minutes;
        this.note = note;
    }

    public Task getTask() {
        return task;
    }
    public LocalDate getDate() {
        return date;
    }
    public int getMinutes() {
        return minutes;
    }
    public String getNote() {
        return note;
    }
}
