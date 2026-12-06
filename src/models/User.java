package models;

import datastructures.MyLinkedList;

// Kullanıcının kimlik kartı. Sadece veri tutar; giriş ve kayıt kuralları UserService'tedir.
public class User {

    private final String username;

    private String passwordHash;

    private String fullName;
    private String email;
    private String bigGoal;
    // Boşsa kullanıcı henüz kurtarma kodu almamıştır
    private String recoveryHash = "";
    // "Beni hatırla" anahtarının hash'i; boşsa bu kullanıcı için otomatik giriş kapalıdır
    private String rememberHash = "";
    // Hedefler kullanıcının içinde durur, böylece kimse başkasının hedefini görmez
    private final MyLinkedList<Goal> goals = new MyLinkedList<>();

    public User(String username, String passwordHash, String fullName, String email, String bigGoal) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.email = email;
        this.bigGoal = bigGoal;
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
    public String getBigGoal() {
        return bigGoal;
    }
    public String getRecoveryHash() {
        return recoveryHash;
    }
    public String getRememberHash() {
        return rememberHash;
    }
    public MyLinkedList<Goal> getGoals() {
        return goals;
    }

    // Setter'lar eski değeri döndürür; kayıt başarısız olursa geri dönmek kolay olur
    public String setPasswordHash(String passwordHash) {
        String old = this.passwordHash;
        this.passwordHash = passwordHash;
        return old;
    }
    public String setRecoveryHash(String recoveryHash) {
        String old = this.recoveryHash;
        this.recoveryHash = recoveryHash;
        return old;
    }
    public String setRememberHash(String rememberHash) {
        String old = this.rememberHash;
        this.rememberHash = rememberHash;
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
    public String setBigGoal(String bigGoal) {
        String old = this.bigGoal;
        this.bigGoal = bigGoal;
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
