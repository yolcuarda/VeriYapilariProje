package utils;

// Yazılan rakamları gruplara böler: "0212" -> "02.12.", "0930" -> "09:30"
// Ekrandan bağımsızdır ki arayüz açılmadan test edilebilsin.
public class InputMask {

    public static final InputMask DATE = new InputMask(new int[]{2, 2, 4}, '.');
    public static final InputMask TIME = new InputMask(new int[]{2, 2}, ':');

    private final int[] groups;
    private final char separator;

    private InputMask(int[] groups, char separator) {
        this.groups = groups;
        this.separator = separator;
    }

    // Dolan grubun ardına ayırıcıyı koyar. Yazı kalıba sığmıyorsa null döner.
    public String format(String text) {
        StringBuilder result = new StringBuilder();
        int group = 0;
        int length = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            boolean last = group == groups.length - 1;
            if (isDigit(c)) {
                if (length == groups[group]) {
                    return null;
                }
                result.append(c);
                length++;
                if (length == groups[group] && !last) {
                    result.append(separator);
                    group++;
                    length = 0;
                }
            } else if (!isSeparator(c) || result.length() == 0) {
                return null;
            } else if (length > 0) {
                if (last) {
                    return null;
                }
                // "2/" yazan kişi ayın 2'sini kastediyor: "02."
                result.insert(result.length() - length, '0');
                result.append(separator);
                group++;
                length = 0;
            }
            // length 0 ise ayırıcı zaten otomatik konmuştur, ikincisi yok sayılır
        }
        return result.toString();
    }

    // Ortadaki bir grup düzeltilirken eksik rakamlara izin verilir: "02.1.2026"
    public boolean fits(String text) {
        int group = 0;
        int length = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == separator) {
                group++;
                length = 0;
            } else if (isDigit(c)) {
                length++;
            } else {
                return false;
            }
            if (group >= groups.length || length > groups[group]) {
                return false;
            }
        }
        return true;
    }

    // "02.12.26" -> "02.12.2026"; diğer yazılar aynen döner
    public static String completeYear(String date) {
        if (date != null && date.length() == 8 && date.charAt(2) == '.' && date.charAt(5) == '.') {
            return date.substring(0, 6) + "20" + date.substring(6);
        }
        return date;
    }

    private static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    private static boolean isSeparator(char c) {
        return c == '.' || c == '/' || c == ',' || c == '-' || c == ':' || c == ' ';
    }
}
