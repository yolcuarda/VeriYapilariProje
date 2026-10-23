package utils;

import java.time.format.ResolverStyle;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class DateUtils {


    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);

    private DateUtils() {
    }

    public static String format(LocalDate date) {
        return date.format(FMT);
    }

    public static LocalDate parse(String text){
        return LocalDate.parse(text, FMT);
    }

    public static long daysUntil(LocalDate target, LocalDate today) {
        return ChronoUnit.DAYS.between(today, target);
    }

    public static boolean isOverdue(LocalDate deadline, LocalDate today) {
        return deadline.isBefore(today);
    }

}


