package data.mockData;

import models.Goal;
import models.Priority;
import models.StudySession;
import models.Task;
import models.TaskStatus;
import models.User;

import java.time.LocalDate;
import java.time.LocalTime;

public class MockData {

    private MockData() {
    }

    // Demo hesabı: uygulama kayıt olmadan da denenebilsin diye var
    // Şifre kodda yok, sadece hash'i var
    public static final String TEST_USERNAME = "deneme";

    private static final String TEST_PASSWORD_HASH =
            "663e4102d10c7c6f44a7370d7cdfcd4d:c260a5643f3f6b57f27f6cd8bb1fd1346cfc57f593c8b9bdc0f083d18ba90f86";

    // Her çağrıda yeni nesne: testler birbirinin kullanıcısını değiştirmesin
    public static User testUser() {
        return new User(TEST_USERNAME, TEST_PASSWORD_HASH,
                "Deneme Kullanıcı", "deneme@ornek.com", "Yazılım mühendisi olmak");
    }

    // Tarihler bugüne göre hesaplanır ki "bugün" ve "gecikmiş" örnekleri her zaman görünsün.
    // Kullanıcının hedef sayısını döndürür.
    public static int addSampleGoals(User user, LocalDate today) {
        Goal ders = new Goal(1, "Finale kadar 40 saat Veri Yapıları çalışmak", "Konuları sırayla bitirmek",
                today.minusDays(14), today.plusDays(30), 40 * 60, Priority.YUKSEK);
        Task liste = task(1, "Bağlı Liste çalışması", Priority.YUKSEK, today.minusDays(3), 9, TaskStatus.TAMAMLANDI);
        liste.getSessions().add(new StudySession(liste, today.minusDays(3), 90, "Ekleme ve silme"));
        ders.getTasks().add(liste);
        ders.getTasks().add(task(2, "Yığın ve Kuyruk örnekleri", Priority.ORTA, today, 11, TaskStatus.DEVAM_EDIYOR));
        ders.getTasks().add(task(3, "İkili arama ağacı", Priority.ACIL, today, 14, TaskStatus.BEKLIYOR));
        ders.getTasks().add(task(4, "Hash tablosu tekrarı", Priority.ORTA, today.plusDays(2), 10, TaskStatus.BEKLIYOR));

        Goal kisisel = new Goal(2, "Kişisel Gelişim", "Düzenli okuma alışkanlığı",
                today.minusDays(7), today.plusDays(60), 10 * 60, Priority.DUSUK);
        kisisel.getTasks().add(task(5, "Kitap okuma", Priority.DUSUK, today.minusDays(1), 20, TaskStatus.BEKLIYOR));

        user.getGoals().add(ders);
        return user.getGoals().add(kisisel);
    }

    // Örnek görevlerin hepsi 1,5 saat sürdüğü için bitiş saati tekrar yazılmaz
    private static Task task(int id, String title, Priority priority, LocalDate date, int hour, TaskStatus status) {
        return new Task(id, title, "", priority, date, LocalTime.of(hour, 0), LocalTime.of(hour + 1, 30), status);
    }
}
