package data;

import datastructures.MyHashMap;
import models.User;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FileManager {

    private static final String SEPARATOR = ";";

    private final Path usersFile;

    public FileManager() {
        this(Paths.get("src", "data", "users", "users.csv"));
    }

    public FileManager(Path usersFile) {
        this.usersFile = usersFile;
    }

    // Dosyadaki kullanıcıları okur, dosya yoksa boş map döndürür
    public MyHashMap<String, User> loadUsers() {
        MyHashMap<String, User> users = new MyHashMap<>();
        if (!Files.exists(usersFile)) {
            return users;
        }
        try (BufferedReader reader = Files.newBufferedReader(usersFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] p = line.split(SEPARATOR, -1);
                if (p.length == 5) {
                    users.put(p[0], new User(p[0], p[1], p[2], p[3], p[4]));
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Kullanıcı dosyası okunamadı", e);
        }
        return users;
    }

    // Tüm kullanıcıları dosyaya yazar, başarılıysa true döndürür
    public boolean saveUsers(MyHashMap<String, User> users) {
        try {
            if (usersFile.getParent() != null) {
                Files.createDirectories(usersFile.getParent());
            }
            try (BufferedWriter writer = Files.newBufferedWriter(usersFile, StandardCharsets.UTF_8)) {
                StringBuilder sb = new StringBuilder();
                users.forEach((username, u) -> sb
                        .append(clean(u.getUsername())).append(SEPARATOR)
                        .append(clean(u.getPasswordHash())).append(SEPARATOR)
                        .append(clean(u.getFullName())).append(SEPARATOR)
                        .append(clean(u.getEmail())).append(SEPARATOR)
                        .append(clean(u.getDepartment())).append(System.lineSeparator()));
                writer.write(sb.toString());
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    // Ayraç ve satır sonu karakterleri dosyayı bozmasın
    private static String clean(String text) {
        return text == null ? "" : text.replace(SEPARATOR, " ").replace("\n", " ").replace("\r", " ");
    }
}
