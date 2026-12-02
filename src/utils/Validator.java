package utils;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class Validator {

    public static final int MIN_PASSWORD_LENGTH = 6;
    public static final char SEPARATOR = ';';

    private Validator() {
    }

    public static boolean isNotBlank(String text) {
        return text != null && !text.isBlank();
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

    public static boolean isValidDateRange(LocalDate start, LocalDate end) {
        return start != null && end != null && !start.isAfter(end);
    }

    // Sınır günleri de aralığa dahildir
    public static boolean isInRange(LocalDate date, LocalDate start, LocalDate end) {
        return !date.isBefore(start) && !date.isAfter(end);
    }

    public static boolean isPositive(int value) {
        return value > 0;
    }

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
        if (text == null) return false;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == SEPARATOR) {
                return true;
            }
        }
        return false;
    }
}
