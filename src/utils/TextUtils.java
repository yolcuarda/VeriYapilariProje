package utils;

// Metin işlemleri hazır String metotları yerine döngüyle yazıldı.
// Tek yerde durur ki aynı döngü her serviste tekrarlanmasın.
public class TextUtils {

    private TextUtils() {
    }

    // substring yerine: start dahil, end hariç
    public static String slice(String text, int start, int end) {
        StringBuilder result = new StringBuilder();
        for (int i = start; i < end; i++) {
            result.append(text.charAt(i));
        }
        return result.toString();
    }

    // İki uçtan içeri yürünür; ortadaki boşluklar ad soyadın parçası olduğu için kalır
    public static String trim(String text) {
        int start = 0;
        int end = text.length();
        while (start < end && text.charAt(start) <= ' ') {
            start++;
        }
        while (end > start && text.charAt(end - 1) <= ' ') {
            end--;
        }
        return slice(text, start, end);
    }

    // Karakter yoksa -1 döner; böylece hem "var mı" hem "nerede" sorusu tek metotla cevaplanır
    public static int indexOf(String text, char wanted) {
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == wanted) {
                return i;
            }
        }
        return -1;
    }

    // Çağıran yerde -1 karşılaştırması yerine soru gibi okunsun diye ayrı metot
    public static boolean contains(String text, char wanted) {
        return indexOf(text, wanted) >= 0;
    }

    // Önce parça sayılır, çünkü dizinin boyu baştan bilinmeli. Boş alanlar da korunur, yoksa sütunlar kayardı.
    public static String[] split(String text, char separator) {
        int count = 1;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == separator) {
                count++;
            }
        }
        String[] parts = new String[count];
        int part = 0;
        int start = 0;
        for (int i = 0; i <= text.length(); i++) {
            if (i == text.length() || text.charAt(i) == separator) {
                parts[part] = slice(text, start, i);
                part++;
                start = i + 1;
            }
        }
        return parts;
    }

    // Dosyayı bozan ayraç ve satır sonları tek karakter olduğu için karakter değiştirmek yeterli
    public static String replace(String text, char old, char replacement) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            result.append(text.charAt(i) == old ? replacement : text.charAt(i));
        }
        return result.toString();
    }

    // Hazır toLowerCase bilgisayarın diline göre I'yı "ı" ya da "i" yapar.
    // Burada hep "i" olur ki aynı kullanıcı adı her bilgisayarda aynı hesabı bulsun.
    public static String toLower(String text) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            result.append(toLower(text.charAt(i)));
        }
        return result.toString();
    }

    private static char toLower(char c) {
        if (c >= 'A' && c <= 'Z') {
            return (char) (c + ('a' - 'A'));
        }
        // Türkçe harfler A-Z aralığında olmadığı için tek tek eşlenir
        return switch (c) {
            case 'Ç' -> 'ç';
            case 'Ğ' -> 'ğ';
            case 'İ', 'ı' -> 'i';
            case 'Ö' -> 'ö';
            case 'Ş' -> 'ş';
            case 'Ü' -> 'ü';
            default -> c;
        };
    }

    // Kurtarma kodu sadece İngilizce harf içerdiği için Türkçe eşleme gerekmez
    public static String toUpperAscii(String text) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            result.append(c >= 'a' && c <= 'z' ? (char) (c - ('a' - 'A')) : c);
        }
        return result.toString();
    }

    // ı ile i de aynı sayılır: "KITAP" yazan ile "kıtap" yazan aynı hedefi kastediyor
    public static boolean equalsIgnoreCase(String a, String b) {
        if (a.length() != b.length()) {
            return false;
        }
        for (int i = 0; i < a.length(); i++) {
            char first = toLower(a.charAt(i));
            char second = toLower(b.charAt(i));
            if ((first == 'ı' ? 'i' : first) != (second == 'ı' ? 'i' : second)) {
                return false;
            }
        }
        return true;
    }

    // Sayı olmayan metinde hata fırlatır; dosya okuyan taraf o satırı bozuk sayıp atlar
    public static int parseInt(String text) {
        boolean negative = text.length() > 0 && text.charAt(0) == '-';
        int start = negative ? 1 : 0;
        if (text.length() == start) {
            throw new IllegalArgumentException("Sayı değil: " + text);
        }
        // long tutulur ki int sınırını aşan sayı sessizce yanlış değere dönmesin
        long value = 0;
        for (int i = start; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < '0' || c > '9') {
                throw new IllegalArgumentException("Sayı değil: " + text);
            }
            value = value * 10 + (c - '0');
            if (value > Integer.MAX_VALUE) {
                throw new IllegalArgumentException("Sayı çok büyük: " + text);
            }
        }
        return (int) (negative ? -value : value);
    }
}
