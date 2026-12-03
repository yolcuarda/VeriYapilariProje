package utils;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

// Kurallar tek yerde durur ki ekran ve servis aynı kontrolü yapsın
public class Validator {

    public static final int MIN_PASSWORD_LENGTH = 6;
    public static final char SEPARATOR = ';';

    private Validator() {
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
}
