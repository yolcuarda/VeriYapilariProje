package data.mockData;

import models.User;

public class MockData {

    private MockData() {
    }

    // Ortak test hesabı: geliştirme bitince kaldırılacak
    // Şifre kodda yok, sadece hash'i var
    public static final String TEST_USERNAME = "deneme";

    private static final String TEST_PASSWORD_HASH =
            "663e4102d10c7c6f44a7370d7cdfcd4d:c260a5643f3f6b57f27f6cd8bb1fd1346cfc57f593c8b9bdc0f083d18ba90f86";

    public static User testUser() {
        return new User(TEST_USERNAME, TEST_PASSWORD_HASH,
                "Deneme Kullanıcı", "deneme@ornek.com", "Bilgisayar Mühendisliği");
    }
}
