package data;

import datastructures.MyHashMap;
import models.Goal;
import models.Priority;
import models.StudySession;
import models.Task;
import models.TaskStatus;
import models.User;
import utils.TextUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalTime;

// Verileri program kapanınca kaybolmasın diye metin dosyalarında tutar.
// Dosyaya sadece bu sınıf dokunur; biçim değişirse tek yer değişir.
public class FileManager {

    private static final char SEPARATOR = ';';

    private final Path usersFile;
    private final Path goalsFile;
    private final Path tasksFile;
    private final Path sessionsFile;
    private final Path rememberFile;

    public FileManager() {
        this(projectRoot().resolve(Paths.get("src", "data", "users", "users.csv")));
    }

    private static Path projectRoot() {
        Path start = Paths.get("").toAbsolutePath();
        for (Path dir = start; dir != null; dir = dir.getParent()) {
            if (Files.exists(dir.resolve("pom.xml"))) {
                return dir;
            }
        }
        return start;
    }

    public FileManager(Path usersFile) {
        this.usersFile = usersFile;
        // Diğer dosyalar aynı klasörde durur; testler geçici klasör verince gerçek veriye dokunulmaz
        this.goalsFile = usersFile.resolveSibling("goals.csv");
        this.tasksFile = usersFile.resolveSibling("tasks.csv");
        this.sessionsFile = usersFile.resolveSibling("sessions.csv");
        this.rememberFile = usersFile.resolveSibling("remember.txt");
    }

    // {kullanıcı adı, anahtar} döndürür; dosya yoksa veya biçim bozuksa (eski sürümün yalnız adı dahil) null
    public String[] loadRememberedUser() {
        if (!Files.exists(rememberFile)) {
            return null;
        }
        try {
            String content = TextUtils.trim(Files.readString(rememberFile, StandardCharsets.UTF_8));
            String[] p = TextUtils.split(content, SEPARATOR);
            if (p.length != 2 || p[0].length() == 0 || p[1].length() == 0) {
                return null;
            }
            return p;
        } catch (IOException e) {
            return null;
        }
    }

    // Ad tek başına yazılmaz: anahtarı bilmeyen biri dosyaya ad yazarak başkasının hesabına giremesin
    public boolean saveRememberedUser(String username, String token) {
        if (username == null || token == null) {
            return false;
        }
        String cleanedName = TextUtils.trim(clean(username));
        String cleanedToken = TextUtils.trim(clean(token));
        if (cleanedName.length() == 0 || cleanedToken.length() == 0) {
            return false;
        }
        return write(rememberFile, new StringBuilder(cleanedName).append(SEPARATOR).append(cleanedToken));
    }

    // Çıkışta veya oturum sıfırlandığında hatırlanan kullanıcı dosyasını siler
    public boolean clearRememberedUser() {
        try {
            Files.deleteIfExists(rememberFile);
            return true;
        } catch (IOException e) {
            return false;
        }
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
                String[] p = TextUtils.split(line, SEPARATOR);
                // Eski kayıtlarda 5 (kurtarma kodu öncesi) veya 6 (beni hatırla öncesi) alan vardı;
                // atlanırsa o hesaplar silinmiş olurdu
                if (p.length >= 5 && p.length <= 7) {
                    User user = new User(p[0], p[1], p[2], p[3], p[4]);
                    user.setRecoveryHash(p.length >= 6 ? p[5] : "");
                    user.setRememberHash(p.length == 7 ? p[6] : "");
                    users.put(TextUtils.toLower(p[0]), user);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Kullanıcı dosyası okunamadı", e);
        }
        return users;
    }

    // Tüm kullanıcıları dosyaya yazar, başarılıysa true döndürür
    public boolean saveUsers(MyHashMap<String, User> users) {
        StringBuilder sb = new StringBuilder();
        users.forEach((username, u) -> sb
                .append(clean(u.getUsername())).append(SEPARATOR)
                .append(clean(u.getPasswordHash())).append(SEPARATOR)
                .append(clean(u.getFullName())).append(SEPARATOR)
                .append(clean(u.getEmail())).append(SEPARATOR)
                .append(clean(u.getBigGoal())).append(SEPARATOR)
                .append(clean(u.getRecoveryHash())).append(SEPARATOR)
                .append(clean(u.getRememberHash())).append(System.lineSeparator()));
        return write(usersFile, sb);
    }

    // Örnek veri sadece ilk açılışta eklensin diye daha önce kayıt yapılmış mı bakılır
    public boolean hasSavedGoals() {
        return Files.exists(goalsFile);
    }

    // Hedefleri, görevleri ve çalışma kayıtlarını okuyup sahiplerine bağlar
    // Okunan satır sayısını döndürür
    public int loadGoals(MyHashMap<String, User> users) {
        // Satırlar sahibini id ile gösterir; map sayesinde sahip liste gezilmeden bulunur
        MyHashMap<Integer, Goal> goals = new MyHashMap<>();
        MyHashMap<Integer, Task> tasks = new MyHashMap<>();

        int rows = readRows(goalsFile, 8, p -> {
            User owner = users.get(TextUtils.toLower(p[1]));
            if (owner != null) {
                Goal goal = new Goal(TextUtils.parseInt(p[0]), unescape(p[2]), unescape(p[3]),
                        LocalDate.parse(p[4]), LocalDate.parse(p[5]), TextUtils.parseInt(p[6]), Priority.valueOf(p[7]));
                goals.put(goal.getId(), goal);
                owner.getGoals().add(goal);
            }
            return owner != null;
        });
        rows += readRows(tasksFile, 9, p -> {
            Goal goal = goals.get(TextUtils.parseInt(p[1]));
            if (goal != null) {
                Task task = new Task(TextUtils.parseInt(p[0]), unescape(p[2]), unescape(p[3]), Priority.valueOf(p[4]),
                        LocalDate.parse(p[5]), LocalTime.parse(p[6]), LocalTime.parse(p[7]), TaskStatus.valueOf(p[8]));
                tasks.put(task.getId(), task);
                goal.getTasks().add(task);
            }
            return goal != null;
        });
        rows += readRows(sessionsFile, 4, p -> {
            Task task = tasks.get(TextUtils.parseInt(p[0]));
            if (task != null) {
                task.getSessions().add(new StudySession(task, LocalDate.parse(p[1]),
                        TextUtils.parseInt(p[2]), unescape(p[3])));
            }
            return task != null;
        });
        return rows;
    }

    // Üç dosya birlikte yazılır ki silinen hedefin görevleri dosyada sahipsiz kalmasın
    public boolean saveGoals(MyHashMap<String, User> users) {
        StringBuilder goals = new StringBuilder();
        StringBuilder tasks = new StringBuilder();
        StringBuilder sessions = new StringBuilder();

        users.forEach((username, user) -> {
            for (Goal g : user.getGoals()) {
                row(goals, g.getId(), username, escape(g.getTitle()), escape(g.getDescription()),
                        g.getStartDate(), g.getEndDate(), g.getTargetMinutes(), g.getPriority().name());
                for (Task t : g.getTasks()) {
                    row(tasks, t.getId(), g.getId(), escape(t.getTitle()), escape(t.getDescription()),
                            t.getPriority().name(), t.getDueDate(), t.getStartTime(), t.getEndTime(),
                            t.getStatus().name());
                    for (StudySession s : t.getSessions()) {
                        row(sessions, t.getId(), s.getDate(), s.getMinutes(), escape(s.getNote()));
                    }
                }
            }
        });
        return writeAll(new Path[]{goalsFile, tasksFile, sessionsFile}, new StringBuilder[]{goals, tasks, sessions});
    }

    // Üç dosyanın okuma döngüsü aynı olduğu için sadece satırın nasıl çevrileceği dışarıdan verilir
    private interface RowReader {
        // Satırın sahibi bulunup eklendiyse true döndürür
        boolean read(String[] parts);
    }

    // Sahibine bağlanan satır sayısını döndürür
    private static int readRows(Path file, int columns, RowReader reader) {
        int count = 0;
        if (!Files.exists(file)) {
            return count;
        }
        try (BufferedReader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = in.readLine()) != null) {
                String[] parts = TextUtils.split(line, SEPARATOR);
                if (parts.length != columns) {
                    continue;
                }
                try {
                    if (reader.read(parts)) {
                        count++;
                    }
                } catch (IllegalArgumentException | DateTimeException e) {
                    // Bozuk bir satır yüzünden diğer kayıtlar kaybolmasın diye sadece o satır atlanır
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(file.getFileName() + " okunamadı", e);
        }
        return count;
    }

    // Üç dosyanın sütun sayısı farklı olduğu için değişken sayıda değer alır
    private static StringBuilder row(StringBuilder sb, Object... values) {
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                sb.append(SEPARATOR);
            }
            sb.append(values[i]);
        }
        return sb.append(System.lineSeparator());
    }

    // Önce geçici dosyaya yazar, ardından taşır ki yarıda kesilmede dosya bozulmasın
    private static boolean write(Path file, StringBuilder content) {
        return writeAll(new Path[]{file}, new StringBuilder[]{content});
    }

    private static boolean writeAll(Path[] files, StringBuilder[] contents) {
        Path[] temps = new Path[files.length];
        try {
            for (int i = 0; i < files.length; i++) {
                temps[i] = files[i].resolveSibling(files[i].getFileName() + ".tmp");
                if (files[i].getParent() != null) {
                    Files.createDirectories(files[i].getParent());
                }
                Files.writeString(temps[i], contents[i], StandardCharsets.UTF_8);
            }
            for (int i = 0; i < files.length; i++) {
                Files.move(temps[i], files[i], StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException e) {
            for (Path temp : temps) {
                if (temp != null) {
                    try {
                        Files.deleteIfExists(temp);
                    } catch (IOException ignored) {
                        return false;
                    }
                }
            }
            return false;
        }
    }

    // Açıklama çok satırlı olabilir; satır sonu \n yazısına çevrilir ki her kayıt tek satırda kalsın
    private static String escape(String text) {
        if (text == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\\') {
                sb.append("\\\\");
            } else if (c == '\n') {
                sb.append("\\n");
            } else if (c != '\r') {
                sb.append(c == SEPARATOR ? ' ' : c);
            }
        }
        return sb.toString();
    }

    // escape'in tersi: dosyadaki \n yazısı yeniden satır sonu olur
    private static String unescape(String text) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\\' && i + 1 < text.length()) {
                i++;
                sb.append(text.charAt(i) == 'n' ? '\n' : text.charAt(i));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    // Ayraç ve satır sonu karakterleri dosyayı bozmasın
    private static String clean(String text) {
        if (text == null) {
            return "";
        }
        return TextUtils.replace(TextUtils.replace(TextUtils.replace(text, SEPARATOR, ' '), '\n', ' '), '\r', ' ');
    }
}
