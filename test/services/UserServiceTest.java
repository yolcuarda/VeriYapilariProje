package services;

import data.FileManager;
import data.mockData.MockData;
import models.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class UserServiceTest {

    @TempDir
    Path klasor;

    private Path dosya() {
        return klasor.resolve("users.csv");
    }

    private UserService yeniServis() {
        return new UserService(new FileManager(dosya()));
    }

    @Test
    void kullaniciAdindaIVeNoktasizIAyniHesabiBulur() {
        UserService s = yeniServis();
        assertEquals(UserService.Result.SUCCESS,
                s.register("ışık", "Işık Yılmaz", "isik@gmail.com", "BM", "Sifre.12", "Sifre.12"));
        assertNotNull(s.login("IŞIK", "Sifre.12"));
        s.logout();
        assertNotNull(s.login("işik", "Sifre.12"));
        assertEquals(UserService.Result.USERNAME_TAKEN,
                s.register("IŞIK", "Başka Biri", "baska@gmail.com", "BM", "Sifre.12", "Sifre.12"));
    }

    @Test
    void kullaniciAdiYazildigiGibiGorunurAmaBuyukKucukHarfFarkEtmez() {
        UserService s = yeniServis();
        assertEquals(UserService.Result.SUCCESS,
                s.register("  Işıl ", "Işıl Kaya", "isil@gmail.com", "BM", "Sifre.12", "Sifre.12"));
        assertEquals("Işıl", s.login("ışıl", "Sifre.12", true).getUsername());
        assertEquals(UserService.Result.USERNAME_TAKEN,
                s.register("IŞIL", "Başka", "baska@gmail.com", "BM", "Sifre.12", "Sifre.12"));
        UserService yeniden = yeniServis();
        assertEquals("Işıl", yeniden.restoreRememberedUser().getUsername());
        yeniden.logout();
        assertEquals("Işıl", yeniden.login("IŞIL", "Sifre.12").getUsername());
    }

    @Test
    void eskiKayittaNoktasizIIcerenAdYenidenAcilincaBulunur() throws Exception {
        UserService ilk = yeniServis();
        ilk.register("deneme2", "Eski Kayit", "eski@gmail.com", "BM", "Sifre.12", "Sifre.12");
        String satir = Files.readAllLines(dosya()).stream()
                .filter(l -> l.startsWith("deneme2;")).findFirst().orElseThrow();
        Files.writeString(dosya(), "ışık" + satir.substring("deneme2".length()) + System.lineSeparator());
        UserService yeni = yeniServis();
        assertNotNull(yeni.login("IŞIK", "Sifre.12"));
    }

    @Test
    void baskasininHatirlamasiBaskaGirisleriyleSilinmez() {
        UserService s = yeniServis();
        s.register("ali", "Ali", "ali@gmail.com", "BM", "Sifre.12", "Sifre.12");
        s.register("veli", "Veli", "veli@gmail.com", "BM", "Sifre.12", "Sifre.12");
        assertNotNull(s.login("ali", "Sifre.12", true));
        assertNotNull(s.login("veli", "Sifre.12", false));
        User geri = yeniServis().restoreRememberedUser();
        assertNotNull(geri);
        assertEquals("ali", geri.getUsername());
    }

    // ---- kayıt ----

    @Test
    void gecerliKayitSuccessDoner() {
        UserService s = yeniServis();
        assertEquals(UserService.Result.SUCCESS,
                s.register("arda", "Arda Yolcu", "arda@gmail.com", "BM", "Sifre.12", "Sifre.12"));
    }

    @Test
    void bosAlanEmptyFieldsDoner() {
        UserService s = yeniServis();
        assertEquals(UserService.Result.EMPTY_FIELDS,
                s.register("", "Arda", "arda@gmail.com", "BM", "Sifre.12", "Sifre.12"));
        assertEquals(UserService.Result.EMPTY_FIELDS,
                s.register("arda", "   ", "arda@gmail.com", "BM", "Sifre.12", "Sifre.12"));
        assertEquals(UserService.Result.EMPTY_FIELDS,
                s.register("arda", "Arda", " ", "BM", "Sifre.12", "Sifre.12"));
        assertEquals(UserService.Result.EMPTY_FIELDS,
                s.register("arda", "Arda", "arda@gmail.com", "", "Sifre.12", "Sifre.12"));
    }

    @Test
    void kisaSifreInvalidPasswordDoner() {
        UserService s = yeniServis();
        assertEquals(UserService.Result.INVALID_PASSWORD,
                s.register("arda", "Arda", "arda@gmail.com", "BM", "12345", "12345"));
    }

    @Test
    void sifrelerUyusmazsaPasswordMismatchDoner() {
        UserService s = yeniServis();
        assertEquals(UserService.Result.PASSWORD_MISMATCH,
                s.register("arda", "Arda", "arda@gmail.com", "BM", "Sifre.12", "Baska.12"));
    }

    @Test
    void gecersizEmailInvalidEmailDoner() {
        UserService s = yeniServis();
        assertEquals(UserService.Result.INVALID_EMAIL,
                s.register("arda", "Arda", "ardaornek.com", "BM", "Sifre.12", "Sifre.12"));
        assertEquals(UserService.Result.INVALID_EMAIL,
                s.register("arda", "Arda", "@", "BM", "Sifre.12", "Sifre.12"));
        assertEquals(UserService.Result.INVALID_EMAIL,
                s.register("arda", "Arda", "arda@mail", "BM", "Sifre.12", "Sifre.12"));
        assertEquals(UserService.Result.INVALID_EMAIL,
                s.register("arda", "Arda", "arda mail@gmail.com", "BM", "Sifre.12", "Sifre.12"));
    }

    @Test
    void ayniKullaniciAdiBuyukKucukHarfFarkiylaDaAlinmisSayilir() {
        UserService s = yeniServis();
        s.register("arda", "Arda", "arda@gmail.com", "BM", "Sifre.12", "Sifre.12");
        assertEquals(UserService.Result.USERNAME_TAKEN,
                s.register("ARDA", "Başka", "baska@gmail.com", "BM", "Sifre.12", "Sifre.12"));
    }

    @Test
    void sifreDuzMetinOlarakSaklanmaz() {
        UserService s = yeniServis();
        s.register("arda", "Arda", "arda@gmail.com", "BM", "Sifre.12", "Sifre.12");
        User u = assertInstanceOf(User.class, s.login("arda", "Sifre.12"));
        assertNotEquals("Sifre.12", u.getPasswordHash());
        assertTrue(u.getPasswordHash().contains(":"));
    }

    // ---- giriş / çıkış ----

    @Test
    void dogruSifreyleGirisKullaniciDondurur() {
        UserService s = yeniServis();
        s.register("arda", "Arda Yolcu", "arda@gmail.com", "BM", "Sifre.12", "Sifre.12");
        User u = assertInstanceOf(User.class, s.login("  Arda ", "Sifre.12"));
        assertEquals("arda", u.getUsername());
        assertSame(u, s.getCurrentUser());
    }

    @Test
    void yanlisSifreyleGirisNullDoner() {
        UserService s = yeniServis();
        s.register("arda", "Arda", "arda@gmail.com", "BM", "Sifre.12", "Sifre.12");
        assertNull(s.login("arda", "yanlis1"));
        assertNull(s.getCurrentUser());
    }

    @Test
    void olmayanKullaniciylaGirisNullDoner() {
        assertNull(yeniServis().login("yok", "Sifre.12"));
    }

    @Test
    void cikisYapincaAktifKullaniciNullOlur() {
        UserService s = yeniServis();
        s.register("arda", "Arda", "arda@gmail.com", "BM", "Sifre.12", "Sifre.12");
        User girisYapan = s.login("arda", "Sifre.12");
        assertSame(girisYapan, s.logout());
        assertNull(s.getCurrentUser());
    }

    @Test
    void testHesabiHerZamanVardir() {
        assertTrue(yeniServis().isUsernameTaken(MockData.TEST_USERNAME));
    }

    // ---- kalıcılık ----

    @Test
    void programYenidenAcilincaKullaniciKalir() {
        yeniServis().register("arda", "Arda", "arda@gmail.com", "BM", "Sifre.12", "Sifre.12");
        UserService yeniden = yeniServis();
        assertInstanceOf(User.class, yeniden.login("arda", "Sifre.12"));
    }

    @Test
    void ayracIcerenKullaniciAdiKayittanSonraBozulmamali() {
        UserService.Result sonuc = yeniServis().register("ali;veli", "Ali", "ali@gmail.com", "BM", "Sifre.12", "Sifre.12");
        UserService yeniden = yeniServis();
        // Ya kayıt reddedilmeli ya da yeniden açılınca aynı adla giriş yapılabilmeli
        assertTrue(sonuc != UserService.Result.SUCCESS || yeniden.login("ali;veli", "Sifre.12") != null,
                "Kayıt başarılı dendi ama program yeniden açılınca giriş yapılamıyor");
    }

    @Test
    void ayracVeKontrolKarakteriInvalidCharacterDoner() {
        UserService s = yeniServis();
        assertEquals(UserService.Result.INVALID_CHARACTER,
                s.register("ali;veli", "Ali", "ali@gmail.com", "BM", "Sifre.12", "Sifre.12"));
        assertEquals(UserService.Result.INVALID_CHARACTER,
                s.register("ali", "Ali;Veli", "ali@gmail.com", "BM", "Sifre.12", "Sifre.12"));
        assertEquals(UserService.Result.INVALID_CHARACTER,
                s.register("ali\nveli", "Ali", "ali@gmail.com", "BM", "Sifre.12", "Sifre.12"));
        assertFalse(s.isUsernameTaken("ali;veli"));
    }

    // ---- profil ----

    @Test
    void profilGuncellenirVeDosyadaKalir() {
        UserService s = yeniServis();
        assertEquals(UserService.Result.NOT_LOGGED_IN, s.updateProfile("Ali", "ali@gmail.com", "BM"));
        s.register("ali", "Ali", "ali@gmail.com", "BM", "Sifre.12", "Sifre.12");
        s.login("ali", "Sifre.12");
        assertEquals(UserService.Result.EMPTY_PROFILE_FIELDS, s.updateProfile(" ", "ali@gmail.com", "BM"));
        assertEquals(UserService.Result.EMPTY_PROFILE_FIELDS, s.updateProfile("Ali", "", "BM"));
        assertEquals(UserService.Result.EMPTY_PROFILE_FIELDS, s.updateProfile("Ali", "ali@gmail.com", " "));
        assertEquals(UserService.Result.INVALID_EMAIL, s.updateProfile("Ali", "yanlis", "BM"));
        assertEquals(UserService.Result.PROFILE_UPDATED, s.updateProfile("Ali Can", "alican@gmail.com", "Yazılım"));
        assertEquals("Ali Can", yeniServis().login("ali", "Sifre.12").getFullName());
    }

    // ---- şifre ve ad kuralları ----

    @Test
    void zayifSifreInvalidPasswordDoner() {
        UserService s = yeniServis();
        assertEquals(UserService.Result.INVALID_PASSWORD,
                s.register("arda", "Arda", "arda@gmail.com", "BM", "123456", "123456"));
        assertEquals(UserService.Result.INVALID_PASSWORD,
                s.register("arda", "Arda", "arda@gmail.com", "BM", "Sifre123", "Sifre123"));
    }

    @Test
    void adSoyaddaSayiInvalidNameDoner() {
        UserService s = yeniServis();
        assertEquals(UserService.Result.INVALID_NAME,
                s.register("arda", "Arda 3.5", "arda@gmail.com", "BM", "Sifre.12", "Sifre.12"));
    }

    @Test
    void kullaniciAdiUcIleOnAltiKarakterArasiOlmali() {
        UserService s = yeniServis();
        for (String ad : new String[]{"ab", "  ab  ", "a".repeat(17)}) {
            assertEquals(UserService.Result.INVALID_USERNAME,
                    s.register(ad, "Arda", "arda@gmail.com", "BM", "Sifre.12", "Sifre.12"), ad);
        }
        for (String ad : new String[]{"abc", "a".repeat(16)}) {
            assertEquals(UserService.Result.SUCCESS,
                    s.register(ad, "Arda", "arda@gmail.com", "BM", "Sifre.12", "Sifre.12"), ad);
        }
    }

    @Test
    void kullaniciAdindaSayiVeOzelKarakterSerbest() {
        UserService s = yeniServis();
        assertEquals(UserService.Result.SUCCESS,
                s.register("arda_57!@#", "Arda", "arda@gmail.com", "BM", "Sifre.12", "Sifre.12"));
    }

    @Test
    void profildeAdaSayiYazilamazVeEskiAdKorunur() {
        UserService s = yeniServis();
        s.register("arda", "Arda", "arda@gmail.com", "BM", "Sifre.12", "Sifre.12");
        s.login("arda", "Sifre.12");
        assertEquals(UserService.Result.INVALID_NAME, s.updateProfile("Arda2", "arda@gmail.com", "BM"));
        assertEquals("Arda", s.getCurrentUser().getFullName());
    }

    // ---- kurtarma kodu ----

    private UserService ardaylaServis() {
        UserService s = yeniServis();
        s.register("arda", "Arda", "arda@gmail.com", "BM", "Sifre.12", "Sifre.12");
        return s;
    }

    @Test
    void kurtarmaKoduBirKezOkunurVeAcikSaklanmaz() {
        UserService s = ardaylaServis();
        String kod = s.takeRecoveryCode();
        assertTrue(kod.matches("([A-Z2-9]{4}-){3}[A-Z2-9]{4}"));
        assertNull(s.takeRecoveryCode());
        String hash = s.login("arda", "Sifre.12").getRecoveryHash();
        assertFalse(hash.contains(kod) || hash.contains(kod.replace("-", "")));
    }

    @Test
    void kurtarmaKoduylaSifreYenilenirVeKodTekKullanimlik() {
        String kod = ardaylaServis().takeRecoveryCode();
        // Yeni servis: kod program kapatılıp açıldıktan sonra da geçerli olmalı
        UserService s = yeniServis();
        String elleYazilan = " " + kod.replace("-", " ").toLowerCase(java.util.Locale.ROOT);
        assertEquals(UserService.Result.PASSWORD_RESET,
                s.resetPassword("Arda", elleYazilan, "Yeni.123", "Yeni.123"));
        assertNull(s.login("arda", "Sifre.12"));
        assertNotNull(s.login("arda", "Yeni.123"));
        assertEquals(UserService.Result.INVALID_RECOVERY, s.resetPassword("arda", kod, "Baska.12", "Baska.12"));
        String yeniKod = s.takeRecoveryCode();
        assertNotEquals(kod, yeniKod);
        assertEquals(UserService.Result.PASSWORD_RESET, s.resetPassword("arda", yeniKod, "Baska.12", "Baska.12"));
    }

    @Test
    void hataliSifreYenilemeReddedilir() {
        UserService s = ardaylaServis();
        String kod = s.takeRecoveryCode();
        assertEquals(UserService.Result.EMPTY_RESET_FIELDS, s.resetPassword("arda", " ", "Yeni.123", "Yeni.123"));
        assertEquals(UserService.Result.INVALID_PASSWORD, s.resetPassword("arda", kod, "123456", "123456"));
        assertEquals(UserService.Result.PASSWORD_MISMATCH, s.resetPassword("arda", kod, "Yeni.123", "Yeni.124"));
        assertEquals(UserService.Result.INVALID_RECOVERY,
                s.resetPassword("arda", "AAAA-AAAA-AAAA-AAAA", "Yeni.123", "Yeni.123"));
        assertEquals(UserService.Result.INVALID_RECOVERY, s.resetPassword("yok", kod, "Yeni.123", "Yeni.123"));
        assertNotNull(s.login("arda", "Sifre.12"));
    }

    @Test
    void yeniKodIcinSifreGerekirVeEskiKodGecersizOlur() {
        UserService s = ardaylaServis();
        String eski = s.takeRecoveryCode();
        assertEquals(UserService.Result.NOT_LOGGED_IN, s.createRecoveryCode("Sifre.12"));
        s.login("arda", "Sifre.12");
        assertEquals(UserService.Result.WRONG_PASSWORD, s.createRecoveryCode("yanlis"));
        assertNull(s.takeRecoveryCode());
        assertEquals(UserService.Result.RECOVERY_CREATED, s.createRecoveryCode("Sifre.12"));
        assertEquals(UserService.Result.INVALID_RECOVERY, s.resetPassword("arda", eski, "Yeni.123", "Yeni.123"));
    }

    @Test
    void koduOlmayanHesapKodlaAcilamaz() {
        UserService s = ardaylaServis();
        assertEquals(UserService.Result.INVALID_RECOVERY, s.resetPassword("deneme", "-", "Yeni.123", "Yeni.123"));
    }

    // ---- beni hatırla ----

    @Test
    void beniHatirlaSecilinceSonrakiAcilistaOturumAcilir() {
        UserService s = ardaylaServis();
        assertNotNull(s.login("arda", "Sifre.12", true));

        UserService yeniden = yeniServis();
        User restored = assertInstanceOf(User.class, yeniden.restoreRememberedUser());
        assertEquals("arda", restored.getUsername());
        assertSame(restored, yeniden.getCurrentUser());
    }

    @Test
    void cikisVeyaIsaretsizGirisHatirlamayiTemizler() {
        UserService s = ardaylaServis();
        s.login("arda", "Sifre.12", true);
        s.logout();
        assertNull(yeniServis().restoreRememberedUser());

        s.login("arda", "Sifre.12", true);
        s.login("arda", "Sifre.12", false);
        assertNull(yeniServis().restoreRememberedUser());
    }

    @Test
    void sifreYenileninceHatirlananOturumTemizlenir() {
        UserService s = ardaylaServis();
        String kod = s.takeRecoveryCode();
        s.login("arda", "Sifre.12", true);
        s.logout();
        s.login("arda", "Sifre.12", true);

        assertEquals(UserService.Result.PASSWORD_RESET,
                s.resetPassword("arda", kod, "Yeni.123", "Yeni.123"));
        assertNull(yeniServis().restoreRememberedUser());
    }

    @Test
    void dosyayaElleAdYazanSifresizGiremez() throws Exception {
        ardaylaServis();
        Path hatirla = klasor.resolve("remember.txt");
        Files.writeString(hatirla, "arda");
        assertNull(yeniServis().restoreRememberedUser());

        Files.writeString(hatirla, "arda;uydurmaanahtar");
        UserService s = yeniServis();
        assertNull(s.restoreRememberedUser());
        assertNull(s.getCurrentUser());
        // Geçersiz dosya bir sonraki açılışta tekrar denenmesin diye silinir
        assertFalse(Files.exists(hatirla));
    }

    @Test
    void baskasininAnahtariylaAdDegistirilerekGirilemez() throws Exception {
        UserService s = ardaylaServis();
        s.register("veli", "Veli", "veli@gmail.com", "BM", "Sifre.12", "Sifre.12");
        s.login("arda", "Sifre.12", true);

        Path hatirla = klasor.resolve("remember.txt");
        String anahtar = Files.readString(hatirla).split(";")[1];
        Files.writeString(hatirla, "veli;" + anahtar);
        assertNull(yeniServis().restoreRememberedUser());
    }

    @Test
    void cikistanSonraEskiDosyaKopyasiIseYaramaz() throws Exception {
        UserService s = ardaylaServis();
        s.login("arda", "Sifre.12", true);
        Path hatirla = klasor.resolve("remember.txt");
        String kopya = Files.readString(hatirla);
        s.logout();

        Files.writeString(hatirla, kopya);
        assertNull(yeniServis().restoreRememberedUser());
    }

    @Test
    void basariliHatirlamadaUyariYok() {
        UserService s = ardaylaServis();
        s.login("arda", "Sifre.12", true);
        assertFalse(s.isRememberFailed());
    }
}
