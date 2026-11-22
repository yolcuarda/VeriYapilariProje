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

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= MIN_PASSWORD_LENGTH;
    }

    public static boolean isValidDateRange(LocalDate start, LocalDate end) {
        return start != null && end != null && !start.isAfter(end);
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
