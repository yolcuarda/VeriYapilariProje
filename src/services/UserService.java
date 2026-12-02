package services;

import data.FileManager;
import data.mockData.MockData;
import datastructures.MyHashMap;
import models.User;
import utils.Validator;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

public class UserService {

    public enum Result {
        SUCCESS("Kayıt başarılı. Giriş yapabilirsin."),
        PROFILE_UPDATED("Profil güncellendi."),
        NOT_LOGGED_IN("Önce giriş yapmalısın."),
        EMPTY_FIELDS("Kullanıcı adı, ad soyad ve şifre boş olamaz."),
        INVALID_EMAIL("Geçerli bir e-posta gir."),
        INVALID_CHARACTER("Alanlarda " + Validator.SEPARATOR + " karakteri kullanılamaz."),
        INVALID_NAME("Ad soyad yalnızca harflerden oluşmalı, sayı içeremez."),
        INVALID_PASSWORD("Şifre en az " + Validator.MIN_PASSWORD_LENGTH
                + " karakter olmalı; büyük harf, küçük harf ve özel karakter içermeli."),
        PASSWORD_MISMATCH("Şifreler eşleşmiyor."),
        USERNAME_TAKEN("Bu kullanıcı adı alınmış."),
        SAVE_FAILED("Kayıt dosyaya yazılamadı.");

        private final String message;

        Result(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }

    private static UserService instance;

    private final FileManager fileManager;
    private final MyHashMap<String, User> users;
    private User currentUser;

    public UserService(FileManager fileManager) {
        this.fileManager = fileManager;
        this.users = fileManager.loadUsers();
        if (!users.containsKey(MockData.TEST_USERNAME)) {
            users.put(MockData.TEST_USERNAME, MockData.testUser());
        }
    }

    // Tüm ekranlar aynı servisi kullansın
    public static UserService getInstance() {
        if (instance == null) {
            instance = new UserService(new FileManager());
        }
        return instance;
    }

    public Result register(String username, String fullName, String email, String department,
                           String password, String passwordAgain) {
        if (!Validator.isNotBlank(username) || !Validator.isNotBlank(fullName) || !Validator.isNotBlank(password)) {
            return Result.EMPTY_FIELDS;
        }
        if (Validator.containsSeparator(username) || Validator.containsSeparator(fullName)
                || Validator.containsSeparator(email) || Validator.containsSeparator(department)) {
            return Result.INVALID_CHARACTER;
        }
        if (!Validator.isValidName(fullName.trim())) {
            return Result.INVALID_NAME;
        }
        if (Validator.isNotBlank(email) && !email.contains("@")) {
            return Result.INVALID_EMAIL;
        }
        if (!Validator.isValidPassword(password)) {
            return Result.INVALID_PASSWORD;
        }
        if (!password.equals(passwordAgain)) {
            return Result.PASSWORD_MISMATCH;
        }
        String key = username.trim().toLowerCase();
        if (users.containsKey(key)) {
            return Result.USERNAME_TAKEN;
        }

        User user = new User(key, hashPassword(password), fullName.trim(),
                email == null ? "" : email.trim(), department == null ? "" : department.trim());
        users.put(key, user);
        if (!fileManager.saveUsers(users)) {
            users.remove(key);
            return Result.SAVE_FAILED;
        }
        return Result.SUCCESS;
    }

    // Başarılıysa kullanıcıyı, değilse null döndürür
    public User login(String username, String password) {
        if (!Validator.isNotBlank(username) || password == null) {
            return null;
        }
        User user = users.get(username.trim().toLowerCase());
        if (user == null || !checkPassword(password, user.getPasswordHash())) {
            return null;
        }
        currentUser = user;
        return user;
    }

    // Kullanıcı adı değişmez, çünkü hem MyHashMap'te hem dosyada anahtar olarak kullanılır
    public Result updateProfile(String fullName, String email, String department) {
        if (currentUser == null) {
            return Result.NOT_LOGGED_IN;
        }
        if (!Validator.isNotBlank(fullName)) {
            return Result.EMPTY_FIELDS;
        }
        if (Validator.containsSeparator(fullName) || Validator.containsSeparator(email)
                || Validator.containsSeparator(department)) {
            return Result.INVALID_CHARACTER;
        }
        if (!Validator.isValidName(fullName.trim())) {
            return Result.INVALID_NAME;
        }
        if (Validator.isNotBlank(email) && !email.contains("@")) {
            return Result.INVALID_EMAIL;
        }
        String oldName = currentUser.setFullName(fullName.trim());
        String oldEmail = currentUser.setEmail(email == null ? "" : email.trim());
        String oldDepartment = currentUser.setDepartment(department == null ? "" : department.trim());
        if (!fileManager.saveUsers(users)) {
            // Dosyaya yazılamayan değişiklik ekranda da kalmasın
            currentUser.setFullName(oldName);
            currentUser.setEmail(oldEmail);
            currentUser.setDepartment(oldDepartment);
            return Result.SAVE_FAILED;
        }
        return Result.PROFILE_UPDATED;
    }

    // Sadece services paketi görür; ekranlar kullanıcı tablosuna erişemez
    MyHashMap<String, User> getUsers() {
        return users;
    }

    // Çıkış yapan kullanıcıyı döndürür
    public User logout() {
        User old = currentUser;
        currentUser = null;
        return old;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isUsernameTaken(String username) {
        return Validator.isNotBlank(username) && users.containsKey(username.trim().toLowerCase());
    }

    // Şifre "tuz:hash" olarak saklanır
    private static String hashPassword(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        HexFormat hex = HexFormat.of();
        return hex.formatHex(salt) + ":" + hex.formatHex(sha256(salt, password));
    }

    private static boolean checkPassword(String password, String stored) {
        if (stored == null || !stored.contains(":")) {
            return false;
        }
        String[] parts = stored.split(":", 2);
        HexFormat hex = HexFormat.of();
        try {
            byte[] salt = hex.parseHex(parts[0]);
            byte[] expected = hex.parseHex(parts[1]);
            return MessageDigest.isEqual(expected, sha256(salt, password));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] sha256(byte[] salt, String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            return md.digest(password.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 bulunamadı", e);
        }
    }
}
