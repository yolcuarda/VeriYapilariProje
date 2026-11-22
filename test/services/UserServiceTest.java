package services;

import data.FileManager;
import data.mockData.MockData;
import models.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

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

    // ---- kayıt ----

    @Test
    void gecerliKayitSuccessDoner() {
        UserService s = yeniServis();
        assertEquals(UserService.Result.SUCCESS,
                s.register("arda", "Arda Yolcu", "arda@ornek.com", "BM", "123456", "123456"));
    }

    @Test
    void bosAlanEmptyFieldsDoner() {
        UserService s = yeniServis();
        assertEquals(UserService.Result.EMPTY_FIELDS,
                s.register("", "Arda", "", "", "123456", "123456"));
        assertEquals(UserService.Result.EMPTY_FIELDS,
                s.register("arda", "   ", "", "", "123456", "123456"));
    }

    @Test
    void kisaSifreInvalidPasswordDoner() {
        UserService s = yeniServis();
        assertEquals(UserService.Result.INVALID_PASSWORD,
                s.register("arda", "Arda", "", "", "12345", "12345"));
    }

    @Test
    void sifrelerUyusmazsaPasswordMismatchDoner() {
        UserService s = yeniServis();
        assertEquals(UserService.Result.PASSWORD_MISMATCH,
                s.register("arda", "Arda", "", "", "123456", "654321"));
    }

    @Test
    void gecersizEmailInvalidEmailDoner() {
        UserService s = yeniServis();
        assertEquals(UserService.Result.INVALID_EMAIL,
                s.register("arda", "Arda", "ardaornek.com", "", "123456", "123456"));
    }

    @Test
    void ayniKullaniciAdiBuyukKucukHarfFarkiylaDaAlinmisSayilir() {
        UserService s = yeniServis();
        s.register("arda", "Arda", "", "", "123456", "123456");
        assertEquals(UserService.Result.USERNAME_TAKEN,
                s.register("ARDA", "Başka", "", "", "123456", "123456"));
    }

    @Test
    void sifreDuzMetinOlarakSaklanmaz() {
        UserService s = yeniServis();
        s.register("arda", "Arda", "", "", "123456", "123456");
        User u = assertInstanceOf(User.class, s.login("arda", "123456"));
        assertNotEquals("123456", u.getPasswordHash());
        assertTrue(u.getPasswordHash().contains(":"));
    }

    // ---- giriş / çıkış ----

    @Test
    void dogruSifreyleGirisKullaniciDondurur() {
        UserService s = yeniServis();
        s.register("arda", "Arda Yolcu", "", "", "123456", "123456");
        User u = assertInstanceOf(User.class, s.login("  Arda ", "123456"));
        assertEquals("arda", u.getUsername());
        assertSame(u, s.getCurrentUser());
    }

    @Test
    void yanlisSifreyleGirisNullDoner() {
        UserService s = yeniServis();
        s.register("arda", "Arda", "", "", "123456", "123456");
        assertNull(s.login("arda", "yanlis1"));
        assertNull(s.getCurrentUser());
    }

    @Test
    void olmayanKullaniciylaGirisNullDoner() {
        assertNull(yeniServis().login("yok", "123456"));
    }

    @Test
    void cikisYapincaAktifKullaniciNullOlur() {
        UserService s = yeniServis();
        s.register("arda", "Arda", "", "", "123456", "123456");
        User girisYapan = s.login("arda", "123456");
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
        yeniServis().register("arda", "Arda", "", "", "123456", "123456");
        UserService yeniden = yeniServis();
        assertInstanceOf(User.class, yeniden.login("arda", "123456"));
    }

    @Test
    void ayracIcerenKullaniciAdiKayittanSonraBozulmamali() {
        UserService.Result sonuc = yeniServis().register("ali;veli", "Ali", "", "", "123456", "123456");
        UserService yeniden = yeniServis();
        // Ya kayıt reddedilmeli ya da yeniden açılınca aynı adla giriş yapılabilmeli
        assertTrue(sonuc != UserService.Result.SUCCESS || yeniden.login("ali;veli", "123456") != null,
                "Kayıt başarılı dendi ama program yeniden açılınca giriş yapılamıyor");
    }

    @Test
    void ayracIcerenGirdiInvalidCharacterDoner() {
        UserService s = yeniServis();
        assertEquals(UserService.Result.INVALID_CHARACTER,
                s.register("ali;veli", "Ali", "", "", "123456", "123456"));
        assertEquals(UserService.Result.INVALID_CHARACTER,
                s.register("ali", "Ali;Veli", "", "", "123456", "123456"));
        assertFalse(s.isUsernameTaken("ali;veli"));
    }
}
