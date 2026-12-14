package services;

import data.FileManager;
import data.mockData.MockData;
import datastructures.MyHashMap;
import models.User;
import utils.TextUtils;
import utils.Validator;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

// Kayıt, giriş ve profil kuralları burada durur; ekranlar şifreye ve dosyaya dokunmaz
public class UserService {

    public enum Result {
        SUCCESS("Kayıt başarılı. Giriş yapabilirsin."),
        PROFILE_UPDATED("Profil güncellendi."),
        NOT_LOGGED_IN("Önce giriş yapmalısın."),
        EMPTY_FIELDS("Tüm alanları doldur."),
        EMPTY_PROFILE_FIELDS("Ad soyad, e-posta ve büyük hedef boş olamaz."),
        INVALID_EMAIL("Geçerli bir e-posta gir (gmail, hotmail, outlook, yahoo, icloud, yandex veya .edu.tr)."),
        INVALID_CHARACTER("Alanlarda " + Validator.SEPARATOR + " karakteri kullanılamaz."),
        INVALID_USERNAME("Kullanıcı adı " + Validator.MIN_USERNAME_LENGTH + "-"
                + Validator.MAX_USERNAME_LENGTH + " karakter olmalı."),
        INVALID_NAME("Ad soyad yalnızca harflerden oluşmalı, sayı içeremez."),
        INVALID_PASSWORD("Şifre en az " + Validator.MIN_PASSWORD_LENGTH
                + " karakter olmalı; büyük harf, küçük harf ve özel karakter içermeli."),
        PASSWORD_MISMATCH("Şifreler eşleşmiyor."),
        PASSWORD_RESET("Şifren yenilendi. Giriş yapabilirsin."),
        RECOVERY_CREATED("Kurtarma kodun oluşturuldu."),
        EMPTY_RESET_FIELDS("Bütün alanları doldur."),
        // Hangisinin yanlış olduğu söylenmez ki kullanıcı adları denenerek bulunamasın
        INVALID_RECOVERY("Kullanıcı adı veya kurtarma kodu hatalı."),
        WRONG_PASSWORD("Şifre hatalı."),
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

    // 0-O ve 1-I-L karıştığı için yok; kod elle yazılıp okunabilsin
    private static final String CODE_CHARS = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    private static final int CODE_LENGTH = 16;

    private static UserService instance;

    private final FileManager fileManager;
    private final MyHashMap<String, User> users;
    private User currentUser;
    // Dosyada sadece hash durduğu için kod ekrana buradan bir kez verilir
    private String newRecoveryCode;
    private boolean rememberFailed;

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

    // Ekran da kontrol eder; burada tekrar edilmesi hatalı kaydı kesin olarak önler
    public Result register(String username, String fullName, String email, String bigGoal,
                           String password, String passwordAgain) {
        if (!Validator.isNotBlank(username) || !Validator.isNotBlank(fullName)
                || !Validator.isNotBlank(email) || !Validator.isNotBlank(bigGoal)
                || !Validator.isNotBlank(password)) {
            return Result.EMPTY_FIELDS;
        }
        if (Validator.containsSeparator(username) || Validator.containsSeparator(fullName)
                || Validator.containsSeparator(email) || Validator.containsSeparator(bigGoal)
                || Validator.containsControlChar(username) || Validator.containsControlChar(fullName)
                || Validator.containsControlChar(email) || Validator.containsControlChar(bigGoal)) {
            return Result.INVALID_CHARACTER;
        }
        if (!Validator.isValidUsername(username)) {
            return Result.INVALID_USERNAME;
        }
        if (!Validator.isValidName(TextUtils.trim(fullName))) {
            return Result.INVALID_NAME;
        }
        if (!Validator.isValidEmail(email)) {
            return Result.INVALID_EMAIL;
        }
        if (!Validator.isValidPassword(password)) {
            return Result.INVALID_PASSWORD;
        }
        if (!password.equals(passwordAgain)) {
            return Result.PASSWORD_MISMATCH;
        }
        String key = TextUtils.toLower(TextUtils.trim(username));
        if (users.containsKey(key)) {
            return Result.USERNAME_TAKEN;
        }

        User user = new User(TextUtils.trim(username), hashPassword(password), TextUtils.trim(fullName),
                TextUtils.trim(email), TextUtils.trim(bigGoal));
        String code = generateCode();
        user.setRecoveryHash(hashPassword(normalizeCode(code)));
        users.put(key, user);
        if (!fileManager.saveUsers(users)) {
            users.remove(key);
            return Result.SAVE_FAILED;
        }
        newRecoveryCode = code;
        return Result.SUCCESS;
    }

    // Şifresini unutan kullanıcı giriş yapmadan, kurtarma koduyla yeni şifre belirler
    public Result resetPassword(String username, String code, String password, String passwordAgain) {
        if (!Validator.isNotBlank(username) || !Validator.isNotBlank(code) || !Validator.isNotBlank(password)) {
            return Result.EMPTY_RESET_FIELDS;
        }
        if (!Validator.isValidPassword(password)) {
            return Result.INVALID_PASSWORD;
        }
        if (!password.equals(passwordAgain)) {
            return Result.PASSWORD_MISMATCH;
        }
        User user = users.get(TextUtils.toLower(TextUtils.trim(username)));
        if (user == null || !checkPassword(normalizeCode(code), user.getRecoveryHash())) {
            return Result.INVALID_RECOVERY;
        }
        // Kullanılan kod geçersiz olur; başkası görmüşse ikinci kez işe yaramasın.
        // Hatırlanan oturum da kapanır ki şifresi çalınan hesaba eski cihazdan girilemesin.
        String oldPassword = user.setPasswordHash(hashPassword(password));
        String oldRemember = user.setRememberHash("");
        if (!renewRecoveryCode(user)) {
            user.setPasswordHash(oldPassword);
            user.setRememberHash(oldRemember);
            return Result.SAVE_FAILED;
        }
        return Result.PASSWORD_RESET;
    }

    // Şifre yeniden sorulur; açık bırakılan bilgisayarda başkası kod alıp hesabı ele geçiremesin
    public Result createRecoveryCode(String password) {
        if (currentUser == null) {
            return Result.NOT_LOGGED_IN;
        }
        if (password == null || !checkPassword(password, currentUser.getPasswordHash())) {
            return Result.WRONG_PASSWORD;
        }
        return renewRecoveryCode(currentUser) ? Result.RECOVERY_CREATED : Result.SAVE_FAILED;
    }

    // Son oluşturulan kodu verir ve unutur; ikinci çağrıda null döner
    public String takeRecoveryCode() {
        String code = newRecoveryCode;
        newRecoveryCode = null;
        return code;
    }

    // Kod yenilenince eskisi geçersiz olur; dosyaya yazılamazsa eski kod çalışmaya devam eder
    private boolean renewRecoveryCode(User user) {
        String code = generateCode();
        String oldHash = user.setRecoveryHash(hashPassword(normalizeCode(code)));
        if (!fileManager.saveUsers(users)) {
            user.setRecoveryHash(oldHash);
            return false;
        }
        newRecoveryCode = code;
        return true;
    }

    // Başarılıysa kullanıcıyı, değilse null döndürür
    public User login(String username, String password) {
        return login(username, password, false);
    }

    // remember true ise kullanıcı adı diske kaydedilir; sonraki açılışta oturum otomatik açılır
    public User login(String username, String password, boolean remember) {
        if (!Validator.isNotBlank(username) || password == null) {
            return null;
        }
        User user = users.get(TextUtils.toLower(TextUtils.trim(username)));
        if (user == null || !checkPassword(password, user.getPasswordHash())) {
            return null;
        }
        currentUser = user;
        rememberFailed = remember ? !rememberUser(user) : !forgetUser(user);
        return user;
    }

    // Giriş başarılı olsa da hatırlama diske yazılamamış olabilir; ekran kullanıcıyı uyarabilsin
    public boolean isRememberFailed() {
        return rememberFailed;
    }

    // Önceki oturumda "Beni hatırla" seçilmişse kullanıcıyı otomatik giriş yaptırır
    public User restoreRememberedUser() {
        String[] saved = fileManager.loadRememberedUser();
        User user = saved == null ? null : users.get(TextUtils.toLower(TextUtils.trim(saved[0])));
        // Anahtar tutmuyorsa dosya elle değiştirilmiş ya da oturum kapatılmıştır; bir daha denenmesin
        if (user == null || !checkPassword(saved[1], user.getRememberHash())) {
            fileManager.clearRememberedUser();
            return null;
        }
        currentUser = user;
        return user;
    }

    // Anahtarın kendisi sadece kullanıcının dosyasında durur, kullanıcı tablosunda hash'i tutulur
    private boolean rememberUser(User user) {
        String token = generateToken();
        String oldHash = user.setRememberHash(hashPassword(token));
        if (!fileManager.saveUsers(users)) {
            user.setRememberHash(oldHash);
            fileManager.clearRememberedUser();
            return false;
        }
        if (!fileManager.saveRememberedUser(user.getUsername(), token)) {
            // Yarım kalan hatırlama bırakılmaz; tablo ve dosya birlikte temizlenir
            forgetUser(user);
            return false;
        }
        return true;
    }

    // Dosya silinir ve anahtar geçersiz olur; dosyanın bir kopyası kalsa bile işe yaramaz
    private boolean forgetUser(User user) {
        boolean cleared = true;
        String[] saved = fileManager.loadRememberedUser();
        if (user == null || (saved != null && TextUtils.toLower(saved[0]).equals(TextUtils.toLower(user.getUsername())))) {
            cleared = fileManager.clearRememberedUser();
        }
        if (user == null || user.getRememberHash().length() == 0) {
            return cleared;
        }
        String oldHash = user.setRememberHash("");
        if (!fileManager.saveUsers(users)) {
            user.setRememberHash(oldHash);
            return false;
        }
        return cleared;
    }

    // Kullanıcı adı değişmez, çünkü hem MyHashMap'te hem dosyada anahtar olarak kullanılır
    public Result updateProfile(String fullName, String email, String bigGoal) {
        if (currentUser == null) {
            return Result.NOT_LOGGED_IN;
        }
        if (!Validator.isNotBlank(fullName) || !Validator.isNotBlank(email) || !Validator.isNotBlank(bigGoal)) {
            return Result.EMPTY_PROFILE_FIELDS;
        }
        if (Validator.containsSeparator(fullName) || Validator.containsSeparator(email)
                || Validator.containsSeparator(bigGoal)
                || Validator.containsControlChar(fullName) || Validator.containsControlChar(email)
                || Validator.containsControlChar(bigGoal)) {
            return Result.INVALID_CHARACTER;
        }
        if (!Validator.isValidName(TextUtils.trim(fullName))) {
            return Result.INVALID_NAME;
        }
        if (!Validator.isValidEmail(email)) {
            return Result.INVALID_EMAIL;
        }
        String oldName = currentUser.setFullName(TextUtils.trim(fullName));
        String oldEmail = currentUser.setEmail(TextUtils.trim(email));
        String oldBigGoal = currentUser.setBigGoal(TextUtils.trim(bigGoal));
        if (!fileManager.saveUsers(users)) {
            // Dosyaya yazılamayan değişiklik ekranda da kalmasın
            currentUser.setFullName(oldName);
            currentUser.setEmail(oldEmail);
            currentUser.setBigGoal(oldBigGoal);
            return Result.SAVE_FAILED;
        }
        return Result.PROFILE_UPDATED;
    }

    // Sadece services paketi görür; ekranlar kullanıcı tablosuna erişemez
    MyHashMap<String, User> getUsers() {
        return users;
    }

    // Çıkış yapan kullanıcıyı döndürür ve hatırlanan oturumu temizler
    public User logout() {
        User old = currentUser;
        currentUser = null;
        forgetUser(old);
        return old;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    // Kullanıcı formu doldururken, kaydetmeden önce uyarılabilsin diye
    public boolean isUsernameTaken(String username) {
        return Validator.isNotBlank(username) && users.containsKey(TextUtils.toLower(TextUtils.trim(username)));
    }

    // Örnek: "K7QM-2XPA-9RTD-HW4E"
    private static String generateCode() {
        SecureRandom random = new SecureRandom();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < CODE_LENGTH; i++) {
            if (i > 0 && i % 4 == 0) {
                code.append('-');
            }
            code.append(CODE_CHARS.charAt(random.nextInt(CODE_CHARS.length())));
        }
        return code.toString();
    }

    // 32 rastgele bayt tahmin edilemez; elle yazılması gerekmediği için kurtarma kodundan uzundur
    private static String generateToken() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    // Küçük harf, boşluk veya eksik tire yüzünden doğru kod reddedilmesin
    private static String normalizeCode(String code) {
        String upper = TextUtils.toUpperAscii(code);
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < upper.length(); i++) {
            if (Character.isLetterOrDigit(upper.charAt(i))) {
                result.append(upper.charAt(i));
            }
        }
        return result.toString();
    }

    // Şifre "tuz:hash" olarak saklanır
    private static String hashPassword(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        HexFormat hex = HexFormat.of();
        return hex.formatHex(salt) + ":" + hex.formatHex(sha256(salt, password));
    }

    // Hash geri çözülemez; girilen şifre aynı tuzla yeniden hash'lenip karşılaştırılır
    private static boolean checkPassword(String password, String stored) {
        int colon = stored == null ? -1 : TextUtils.indexOf(stored, ':');
        if (colon < 0) {
            return false;
        }
        HexFormat hex = HexFormat.of();
        try {
            byte[] salt = hex.parseHex(TextUtils.slice(stored, 0, colon));
            byte[] expected = hex.parseHex(TextUtils.slice(stored, colon + 1, stored.length()));
            return MessageDigest.isEqual(expected, sha256(salt, password));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    // Tuz eklenir ki aynı şifreyi kullanan iki kişinin hash'i aynı olmasın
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
