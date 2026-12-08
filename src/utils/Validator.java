package utils;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

// Kurallar tek yerde durur ki ekran ve servis aynı kontrolü yapsın
public class Validator {

    public static final int MIN_PASSWORD_LENGTH = 6;
    public static final char SEPARATOR = ';';
    public static final int MIN_USERNAME_LENGTH = 3;
    public static final int MAX_USERNAME_LENGTH = 16;
    // Biçimi doğru ama uydurma adresler (asdf@qwe.xy) kayda girmesin diye sağlayıcı listesi tutulur
    public static final String[] ALLOWED_EMAIL_DOMAINS = {
            "gmail.com", "hotmail.com", "outlook.com", "yahoo.com", "icloud.com", "yandex.com"
    };
    // Üniversite adresleri okuldan okula değiştiği için tek tek yazılmaz, uzantıyla kabul edilir
    public static final String EDU_EMAIL_SUFFIX = ".edu.tr";

    private Validator() {
    }

    public static boolean isValidUsername(String username) {
        if (username == null) return false;
        int length = TextUtils.trim(username).length();
        return length >= MIN_USERNAME_LENGTH && length <= MAX_USERNAME_LENGTH;
    }

    // Sadece boşluk yazılmış alan da boş sayılır
    public static boolean isNotBlank(String text) {
        if (text == null) return false;
        for (int i = 0; i < text.length(); i++) {
            if (!Character.isWhitespace(text.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    // Uzunluk tek başına yetmez: "123456" gibi kolay tahmin edilen şifreler elensin
    public static boolean isValidPassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            return false;
        }
        boolean upper = false;
        boolean lower = false;
        boolean special = false;
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isUpperCase(c)) {
                upper = true;
            } else if (Character.isLowerCase(c)) {
                lower = true;
            } else if (!Character.isLetterOrDigit(c) && !Character.isWhitespace(c)) {
                special = true;
            }
        }
        return upper && lower && special;
    }

    // "Ayşe-Nur O'Connor" ve "M. Ali" gibi gerçek adlar da yazılabilsin
    public static boolean isNameCharacter(char c) {
        return Character.isLetter(c) || c == ' ' || c == '-' || c == '\'' || c == '.';
    }

    // En az bir harf aranır, yoksa " . " gibi yazılar ad sayılırdı
    public static boolean isValidName(String name) {
        if (name == null) return false;
        boolean hasLetter = false;
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (!isNameCharacter(c)) {
                return false;
            }
            if (Character.isLetter(c)) {
                hasLetter = true;
            }
        }
        return hasLetter;
    }

    // Aynı gün başlayıp biten hedef de geçerlidir
    public static boolean isValidDateRange(LocalDate start, LocalDate end) {
        return start != null && end != null && !start.isAfter(end);
    }

    // Sınır günleri de aralığa dahildir
    public static boolean isInRange(LocalDate date, LocalDate start, LocalDate end) {
        return !date.isBefore(start) && !date.isAfter(end);
    }

    // Sıfır dakikalık çalışma veya hedef anlamsız olduğu için 0 da reddedilir
    public static boolean isPositive(int value) {
        return value > 0;
    }

    // Ekran hata yakalamakla uğraşmasın, sadece evet/hayır alsın diye
    public static boolean isValidDate(String text) {
        if (text == null) return false;
        try {
            DateUtils.parse(text);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    // Dosyada ayraç olarak kullanılan ';' karakteri var mı?
    public static boolean containsSeparator(String text) {
        return text != null && TextUtils.contains(text, SEPARATOR);
    }

    // Dosyada satırı bölecek kontrol karakteri (\n, \r) var mı?
    public static boolean containsControlChar(String text) {
        return text != null && (TextUtils.contains(text, '\n') || TextUtils.contains(text, '\r'));
    }

    // E-posta biçimini denetler: yerel@alan.uzanti, boşluk ve ardışık nokta kabul edilmez
    public static boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        String trimmed = TextUtils.trim(email);
        if (trimmed.length() == 0 || containsSeparator(trimmed) || containsControlChar(trimmed)) {
            return false;
        }
        int at = TextUtils.indexOf(trimmed, '@');
        if (at <= 0 || at >= trimmed.length() - 1) {
            return false;
        }
        if (!isValidEmailLocal(trimmed, at)) {
            return false;
        }
        return isValidEmailDomain(trimmed, at + 1)
                && isAllowedEmailDomain(TextUtils.slice(trimmed, at + 1, trimmed.length()));
    }

    // Büyük harfle yazılan GMAIL.COM da kabul edilsin
    private static boolean isAllowedEmailDomain(String domain) {
        String lower = TextUtils.toLower(domain);
        for (String allowed : ALLOWED_EMAIL_DOMAINS) {
            if (lower.equals(allowed)) {
                return true;
            }
        }
        // Sadece ".edu.tr" yetmez, önünde okulun adı olmalı
        int start = lower.length() - EDU_EMAIL_SUFFIX.length();
        return start > 0 && lower.charAt(start - 1) != '.'
                && TextUtils.slice(lower, start, lower.length()).equals(EDU_EMAIL_SUFFIX);
    }

    // 00:00 gün sonu sayılır: 20:00-00:00 geçerlidir, 00:00-00:00 geçersizdir
    public static boolean isValidTimeRange(LocalTime startTime, LocalTime endTime) {
        if (startTime == null || endTime == null) {
            return false;
        }
        if (endTime.equals(LocalTime.MIDNIGHT)) {
            return !startTime.equals(LocalTime.MIDNIGHT);
        }
        return endTime.isAfter(startTime);
    }

    private static boolean isValidEmailLocal(String text, int end) {
        if (text.charAt(0) == '.' || text.charAt(end - 1) == '.') {
            return false;
        }
        char prev = 0;
        for (int i = 0; i < end; i++) {
            char c = text.charAt(i);
            if (c == '.' && prev == '.') {
                return false;
            }
            if (!(isAsciiAlphaNum(c) || c == '.' || c == '_' || c == '%' || c == '+' || c == '-')) {
                return false;
            }
            prev = c;
        }
        return true;
    }

    private static boolean isValidEmailDomain(String text, int start) {
        int len = text.length();
        if (text.charAt(start) == '.' || text.charAt(start) == '-'
                || text.charAt(len - 1) == '.' || text.charAt(len - 1) == '-') {
            return false;
        }
        int labelLen = 0;
        int lastDot = -1;
        char prev = 0;
        for (int i = start; i < len; i++) {
            char c = text.charAt(i);
            if (c == '@') {
                return false;
            }
            if (c == '.') {
                if (labelLen == 0 || prev == '-') {
                    return false;
                }
                lastDot = i;
                labelLen = 0;
            } else {
                if (c == '-' && labelLen == 0) {
                    return false;
                }
                if (!(isAsciiAlphaNum(c) || c == '-')) {
                    return false;
                }
                labelLen++;
            }
            prev = c;
        }
        if (lastDot < 0) {
            return false;
        }
        int tldLen = len - (lastDot + 1);
        if (tldLen < 2) {
            return false;
        }
        for (int i = lastDot + 1; i < len; i++) {
            if (!isAsciiLetter(text.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private static boolean isAsciiLetter(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
    }

    private static boolean isAsciiAlphaNum(char c) {
        return isAsciiLetter(c) || (c >= '0' && c <= '9');
    }
}
