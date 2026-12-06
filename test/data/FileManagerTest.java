package data;

import datastructures.MyHashMap;
import models.Goal;
import models.Priority;
import models.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class FileManagerTest {

    // Her test kendi geçici klasörünü alır, gerçek users.csv'ye dokunulmaz
    @TempDir
    Path klasor;

    @Test
    void dosyaYoksaBosMapDoner() {
        FileManager fm = new FileManager(klasor.resolve("users.csv"));
        MyHashMap<String, User> users = fm.loadUsers();
        assertNotNull(users);
        assertTrue(users.isEmpty());
    }

    @Test
    void kaydedilenKullaniciAyniHaliyleOkunur() {
        FileManager fm = new FileManager(klasor.resolve("users.csv"));
        MyHashMap<String, User> users = new MyHashMap<>();
        users.put("arda", new User("arda", "tuz:hash", "Arda Yolcu", "arda@gmail.com", "Mühendis olmak"));

        assertTrue(fm.saveUsers(users));

        MyHashMap<String, User> okunan = fm.loadUsers();
        User u = assertInstanceOf(User.class, okunan.get("arda"));
        assertEquals("arda", u.getUsername());
        assertEquals("tuz:hash", u.getPasswordHash());
        assertEquals("Arda Yolcu", u.getFullName());
        assertEquals("arda@gmail.com", u.getEmail());
        assertEquals("Mühendis olmak", u.getBigGoal());
    }

    @Test
    void bosAlanlarKorunur() {
        FileManager fm = new FileManager(klasor.resolve("users.csv"));
        MyHashMap<String, User> users = new MyHashMap<>();
        users.put("ali", new User("ali", "tuz:hash", "Ali", "", ""));
        fm.saveUsers(users);

        User u = fm.loadUsers().get("ali");
        assertNotNull(u);
        assertEquals("", u.getEmail());
        assertEquals("", u.getBigGoal());
    }

    @Test
    void bozukSatirAtlanir() throws IOException {
        Path dosya = klasor.resolve("users.csv");
        Files.writeString(dosya,
                "eksik;satir;var\n" +
                "arda;tuz:hash;Arda;a@b.c;Mühendis olmak\n", StandardCharsets.UTF_8);

        MyHashMap<String, User> users = new FileManager(dosya).loadUsers();
        assertEquals(1, users.size());
        assertTrue(users.containsKey("arda"));
    }

    @Test
    void eskiBesAlanliKayitKorunurVeYeniBicimdeYazilir() throws IOException {
        Path dosya = klasor.resolve("users.csv");
        Files.writeString(dosya, "arda;tuz:hash;Arda;a@b.c;BM\n", StandardCharsets.UTF_8);
        FileManager fm = new FileManager(dosya);
        MyHashMap<String, User> users = fm.loadUsers();
        assertEquals("", users.get("arda").getRecoveryHash());
        users.get("arda").setRecoveryHash("tuz:kod");
        fm.saveUsers(users);

        User u = fm.loadUsers().get("arda");
        assertEquals("tuz:hash", u.getPasswordHash());
        assertEquals("BM", u.getBigGoal());
        assertEquals("tuz:kod", u.getRecoveryHash());
    }

    @Test
    void klasorYoksaOlusturulur() {
        Path dosya = klasor.resolve("yeni").resolve("users.csv");
        FileManager fm = new FileManager(dosya);
        assertTrue(fm.saveUsers(new MyHashMap<>()));
        assertTrue(Files.exists(dosya));
    }

    @Test
    void hatirlananKullaniciKaydedilirOkunurVeSilinir() {
        FileManager fm = new FileManager(klasor.resolve("users.csv"));
        assertNull(fm.loadRememberedUser());
        assertFalse(fm.saveRememberedUser(null, "abc"));
        assertFalse(fm.saveRememberedUser("   ", "abc"));
        assertFalse(fm.saveRememberedUser("arda", "  "));

        assertTrue(fm.saveRememberedUser("arda", "abc123"));
        assertArrayEquals(new String[]{"arda", "abc123"}, fm.loadRememberedUser());

        assertTrue(fm.clearRememberedUser());
        assertNull(fm.loadRememberedUser());
    }

    @Test
    void anahtarsizHatirlamaDosyasiOkunmaz() throws Exception {
        FileManager fm = new FileManager(klasor.resolve("users.csv"));
        // Önceki sürüm yalnızca adı yazıyordu; o dosya otomatik giriş sağlamamalı
        Files.writeString(klasor.resolve("remember.txt"), "arda");
        assertNull(fm.loadRememberedUser());
    }

    @Test
    void hatirlamaHashiDosyayaYazilirVeEskiSatirlarOkunur() throws Exception {
        Path dosya = klasor.resolve("users.csv");
        FileManager fm = new FileManager(dosya);
        MyHashMap<String, User> users = new MyHashMap<>();
        User arda = new User("arda", "tuz:hash", "Arda", "arda@gmail.com", "BM");
        arda.setRememberHash("t:h");
        users.put("arda", arda);
        assertTrue(fm.saveUsers(users));
        assertEquals("t:h", fm.loadUsers().get("arda").getRememberHash());

        // 6 alanlı eski satır kaybolmamalı
        Files.writeString(dosya, "veli;tuz:hash;Veli;veli@gmail.com;BM;kod" + System.lineSeparator());
        User veli = fm.loadUsers().get("veli");
        assertNotNull(veli);
        assertEquals("", veli.getRememberHash());
    }

    @Test
    void ucDosyadanBiriYazilamazsaHicbiriDegismez() throws IOException {
        FileManager fm = new FileManager(klasor.resolve("users.csv"));
        MyHashMap<String, User> users = new MyHashMap<>();
        User ali = new User("ali", "x", "Ali", "ali@gmail.com", "BM");
        users.put("ali", ali);
        LocalDate bugun = LocalDate.now();
        ali.getGoals().add(new Goal(1, "A", "", bugun, bugun.plusDays(5), 60, Priority.ORTA));
        assertTrue(fm.saveGoals(users));
        String once = Files.readString(klasor.resolve("goals.csv"));

        Path engel = klasor.resolve("tasks.csv.tmp");
        Files.createDirectories(engel);
        Files.writeString(engel.resolve("dolu"), "x");
        ali.getGoals().add(new Goal(2, "B", "", bugun, bugun.plusDays(5), 60, Priority.ORTA));
        assertFalse(fm.saveGoals(users));
        assertEquals(once, Files.readString(klasor.resolve("goals.csv")));
        assertFalse(Files.exists(klasor.resolve("goals.csv.tmp")));
    }
}
