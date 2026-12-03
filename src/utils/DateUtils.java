package utils;

import java.time.format.ResolverStyle;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

// Tarih biçimi tek yerde durur ki her ekran aynı yazımı kullansın
public class DateUtils {

    // STRICT: 31.02 gibi olmayan günler sessizce düzeltilmesin, hata versin
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);

    private DateUtils() {
    }

    // LocalDate kendiliğinden 2026-10-19 yazar; kullanıcı 19.10.2026 görmeli
    public static String format(LocalDate date) {
        return date.format(FMT);
    }

    // format ile aynı kalıbı kullanır, yazılan tarih aynen geri okunur
    public static LocalDate parse(String text){
        return LocalDate.parse(text, FMT);
    }

    // Bugün dışarıdan verilir ki testler hangi gün çalışırsa çalışsın aynı sonucu versin
    public static long daysUntil(LocalDate target, LocalDate today) {
        return ChronoUnit.DAYS.between(today, target);
    }

    // Son gün bitmeden görev gecikmiş sayılmaz
    public static boolean isOverdue(LocalDate deadline, LocalDate today) {
        return deadline.isBefore(today);
    }

}


