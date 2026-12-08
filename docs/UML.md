# UML Diyagramı

Diyagramlar Mermaid ile yazıldı. GitHub bu dosyayı açınca çizimleri kendisi oluşturur. Metin olduğu için kod değiştiğinde aynı PR içinde güncellenebilir.

## 1. Veri sınıfları (models)

```mermaid
classDiagram
    direction LR
    class User {
        -String username
        -String passwordHash
        -String fullName
        -String email
        -String bigGoal
        -String recoveryHash
        -String rememberHash
        -MyLinkedList~Goal~ goals
    }
    class Goal {
        -int id
        -String title
        -String description
        -LocalDate startDate
        -LocalDate endDate
        -int targetMinutes
        -Priority priority
        -MyLinkedList~Task~ tasks
    }
    class Task {
        -int id
        -String title
        -String description
        -Priority priority
        -LocalDate dueDate
        -LocalTime startTime
        -LocalTime endTime
        -TaskStatus status
        -MyLinkedList~StudySession~ sessions
        +compareTo(Task other) int
        +isOverdue(now) boolean
        +getEstimatedMinutes() int
        +getRecordedMinutes() int
    }
    class StudySession {
        -Task task
        -LocalDate date
        -int minutes
        -String note
    }
    class Comparable~T~ {
        <<interface>>
        +compareTo(T other) int
    }
    class Priority {
        <<enumeration>>
        DUSUK
        ORTA
        YUKSEK
        ACIL
    }
    class TaskStatus {
        <<enumeration>>
        BEKLIYOR
        DEVAM_EDIYOR
        TAMAMLANDI
        GECIKTI
    }
    User "1" o-- "0..*" Goal : hedefleri
    Goal "1" *-- "0..*" Task : görevleri
    Task "1" *-- "0..*" StudySession : çalışma kayıtları
    Task ..|> Comparable
    Goal --> Priority
    Task --> Priority
    Task --> TaskStatus
```

- **User → Goal (aggregation, boş baklava):** Bir kullanıcının birden fazla hedefi olabilir.
- **Goal → Task (composition, dolu baklava):** Hedef silinince ona bağlı görevler de silinir.
- **Task → StudySession (composition):** Çalışma kayıtları görevin listesinde durur, görev silinince onlar da gider.
- **Task, Comparable'ı uygular:** Öncelik kuyruğunda sıralanabilmesi için. Önce öncelik (ACIL en önde), eşitse son tarih, o da eşitse başlangıç saati karşılaştırılır.
- Şifre, kurtarma kodu ve "Beni hatırla" anahtarı düz metin olarak değil, hash olarak saklanır.
- `isOverdue(now)`: görevin tarihi ve bitiş saati geçmişse true döner. Bitiş saati 00:00 ise ertesi gün gece yarısı kabul edilir. Tamamlanan görevleri servisler gecikmiş saymaz.
- `getStudiedMinutes(task)`: tamamlanan görev için kayıtlı süre ile planlanan süreden büyük olan sayılır.

## 2. Servisler ve veri yapıları

```mermaid
classDiagram
    direction LR
    class UserService {
        +register(...) Result
        +login(username, password, remember) User
        +restoreRememberedUser() User
        +logout() User
        +updateProfile(...) Result
        +resetPassword(...) Result
    }
    class GoalService {
        +addGoal(...) Result
        +updateGoal(...) Result
        +deleteGoal(goal) Result
        +listGoals() MyLinkedList~Goal~
    }
    class TaskService {
        +addTask(...) Result
        +updateTask(...) Result
        +setStatus(task, status) Result
        +deleteTask(task) Result
        +undo() Result
        +getMostUrgent() Task
    }
    class StudyPlanService {
        +getDailyPlan(day) MyQueue~Task~
        +getWeeklyPlan(day) MyQueue~Task~
    }
    class ProgressService {
        +recordSession(task, minutes, note) Result
        +getRemainingMinutes(task) int
        +removeLastSession(task) Result
        +getCompletionPercent(goal) int
        +getStudiedMinutes(goal) int
        +getStudiedMinutes(task) int
        +getTotalMinutes() int
        +getOverdueTasks() MyLinkedList~Task~
        +getRecentSessions(limit) MyLinkedList~StudySession~
        +getStreakDays() int
    }
    class MyHashMap~K,V~ {
        +put(key, value) V
        +get(key) V
        +remove(key) V
        +containsKey(key) boolean
    }
    class MyLinkedList~T~ {
        +add(item) int
        +remove(item) boolean
        +get(index) T
        +size() int
    }
    class MyStack~T~ {
        +push(item) int
        +pop() T
        +peek() T
    }
    class MyPriorityQueue~T~ {
        +insert(item) int
        +poll() T
        +peek() T
    }
    class MyBinarySearchTree~K,V~ {
        +insert(key, value) int
        +inorder() MyLinkedList~V~
        +rangeQuery(from, to) MyLinkedList~V~
    }
    class MyQueue~T~ {
        +enqueue(item) int
        +dequeue() T
        +peek() T
    }
    class Iterable~T~ {
        <<interface>>
    }
    UserService --> MyHashMap : kullanıcı adı → User
    GoalService --> UserService : giriş yapan kullanıcı
    GoalService --> MyLinkedList : hedef listesi
    TaskService --> GoalService
    TaskService --> MyHashMap : kullanıcı → geri al yığını
    TaskService --> MyStack : geri al (undo)
    TaskService --> MyPriorityQueue : en acil görev
    StudyPlanService --> GoalService
    StudyPlanService --> MyBinarySearchTree : tarihe göre görevler
    StudyPlanService --> MyQueue : plan sırası
    ProgressService --> GoalService
    ProgressService --> MyBinarySearchTree : son kayıtlar
    ProgressService --> MyHashMap : çalışılan günler
    MyLinkedList ..|> Iterable
```

| Servis | Veri yapısı | Neden |
|---|---|---|
| UserService | MyHashMap | Kullanıcı adıyla kullanıcıyı O(1)'de bulmak |
| GoalService | MyLinkedList | Hedefleri sırayla eklemek, silmek, gezmek |
| TaskService | MyStack | Geri al (undo): son yapılan işlem ilk geri alınır (LIFO). Her kullanıcının yığını ayrı, MyHashMap'te tutulur |
| TaskService | MyPriorityQueue | En acil görevi en önce vermek (min-heap) |
| StudyPlanService | MyBinarySearchTree | Görevleri tarih ve saate göre sıralı tutmak, tarih aralığı sorgusu. Aynı anahtardaki görevler düğümdeki listede birlikte durur |
| StudyPlanService | MyQueue | Günlük ve haftalık planı sırayla sunmak (FIFO) |
| ProgressService | MyBinarySearchTree | Çalışma kayıtlarını tarihe göre sıralayıp en yeniden eskiye vermek |
| ProgressService | MyHashMap | Çalışılan günleri tutmak; aynı gün iki kez sayılmaz, seri O(1) kontrolle hesaplanır |

- Ekleme metotları yeni eleman sayısını döndürür (`push`, `enqueue`, `add`, `insert`).

## 3. Akış diyagramı

Giriş, görev ekleme ve geri alma akışı.

```mermaid
flowchart TD
    A([Başla]) --> B[/Giriş ekranı: kullanıcı adı ve şifre/]
    B --> C{Alanlar dolu mu?<br/>Validator.isNotBlank}
    C -- Hayır --> C1[Hata: alanlar boş olamaz] --> B
    C -- Evet --> D[UserService.login<br/>kullanıcı MyHashMap'te aranır, şifre hash'i karşılaştırılır]
    D --> E{Kullanıcı var ve<br/>şifre doğru mu?}
    E -- Hayır --> E1[Hata: kullanıcı adı veya şifre hatalı] --> B
    E -- Evet --> H[Ana ekran<br/>Günlük plan: StudyPlanService<br/>En acil görev: MyPriorityQueue]
    H --> N{Ne yapılacak?}
    N -- Çıkış --> Z([Bitiş])
    N -- Geri al --> U[TaskService.undo<br/>son işlem MyStack.pop ile geri alınır]
    U --> H
    N -- Görev ekle --> F[/Görev formu: hedef, başlık, öncelik, tarih, saatler/]
    F --> V1{Zorunlu alanlar dolu mu?}
    V1 -- Hayır --> V1H[Hata: alanlar boş olamaz] --> F
    V1 -- Evet --> V2{Bitiş saati başlangıçtan<br/>sonra mı?}
    V2 -- Hayır --> V2H[Hata: geçersiz saat aralığı] --> F
    V2 -- Evet --> V3{Tarih hedefin aralığında<br/>ve bugünden önce değil mi?}
    V3 -- Hayır --> V3H[Hata: tarih geçersiz] --> F
    V3 -- Evet --> S[TaskService.addTask<br/>görev hedefin MyLinkedList'ine eklenir]
    S --> W[FileManager<br/>tasks.csv dosyasına yazılır]
    W --> H
```

- Kontrollerin hepsi `TaskService` içinde yapılır, ekran sadece sonucu (`Result`) gösterir. Dosyaya yazılamazsa görev listeden geri çıkarılır.
- Geri al yığınına güncelleme, durum değiştirme ve silme işlemleri girer. Yeni görev eklemek geri alınabilir bir işlem değildir; eklenen görev silinerek kaldırılır.
- Şifre kuralları (en az 6 karakter, büyük harf, küçük harf, özel karakter) kayıtta ve şifre sıfırlamada `UserService` içinde `Validator.isValidPassword` ile kontrol edilir, girişte değil.
