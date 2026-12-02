package models;

import datastructures.MyLinkedList;

public class User {

    private final String username;

    private String passwordHash;

    private String fullName;
    private String email;
    private String department;
    // Hedefler kullanıcının içinde durur, böylece kimse başkasının hedefini görmez
    private final MyLinkedList<Goal> goals = new MyLinkedList<>();

    public User(String username, String passwordHash, String fullName, String email, String department) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.email = email;
        this.department = department;
    }

    public String getUsername() {
        return username;
    }
    public String getPasswordHash() {
        return passwordHash;
    }
    public String getFullName() {
        return fullName;
    }
    public String getEmail() {
        return email;
    }
    public String getDepartment() {
        return department;
    }
    public MyLinkedList<Goal> getGoals() {
        return goals;
    }

    // Setter'lar eski değeri döndürür
    public String setPasswordHash(String passwordHash) {
        String old = this.passwordHash;
        this.passwordHash = passwordHash;
        return old;
    }
    public String setFullName(String fullName) {
        String old = this.fullName;
        this.fullName = fullName;
        return old;
    }
    public String setEmail(String email) {
        String old = this.email;
        this.email = email;
        return old;
    }
    public String setDepartment(String department) {
        String old = this.department;
        this.department = department;
        return old;
    }

    @Override // Kullanıcı adları aynıysa aynı kişidir
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        User other = (User) o;
        return username.equals(other.username);
    }

    @Override // Aynı isimli kullanıcıların hashCode'u eşit olur
    public int hashCode() {
        return username.hashCode();
    }

    @Override // Şifre yazdırılmaz
    public String toString() {
        return "User{username='" + username + "', fullName='" + fullName + "'}";
    }
}
