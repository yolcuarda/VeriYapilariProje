# VY-005 — Bireysel Çalışma Planı ve Hedef Takip Sistemi

Veri Yapıları dersi proje ödevi.

## Ekip

| Üye | Rol |
|---|---|
| Osman Nuri Yaşar | Ekip lideri, backend |
| Arda Yolcu | Test |
| Alaaddin Aksoy | Frontend |
| Yusuf Bozdal | Frontend |

## Klasör yapısı

| Klasör | İçerik | Sorumlu |
|---|---|---|
| `src/models` | Veri sınıfları (User, Goal, Task, StudySession, enum'lar) | Backend |
| `src/datastructures` | Kendi yazdığımız veri yapıları (LinkedList, Stack, Queue, PriorityQueue, HashMap, BST) | Backend |
| `src/services` | İş mantığı (kullanıcı, hedef, görev, çalışma planı, ilerleme) | Backend |
| `src/data` | Dosya okuma/yazma, örnek veriler, kullanıcı verileri | Backend |
| `src/utils` | Tarih ve doğrulama yardımcıları | Backend |
| `src/screens` | Arayüz ekranları | Frontend |
| `test` | Veri yapısı ve servis testleri | Test |
| `docs` | Rapor, diyagramlar | Herkes |

## Diyagramlar

Sınıf, servis ve akış diyagramları: [docs/UML.md](docs/UML.md)

## Kurulum ve çalıştırma

Arayüz **JavaFX 25** ile yazılıyor. Proje Maven ile yönetiliyor; JavaFX ilk derlemede otomatik indirilir, ayrıca bir şey kurmanız gerekmez. Bilgisayarınızda Maven kurulu olması da gerekmez (`mvnw` betikleri projede).

Gereken tek şey **JDK 25**.

**IntelliJ IDEA**

1. Projeyi açın. `pom.xml` otomatik olarak Maven projesi olarak yüklenir. Yüklenmezse sağ üstte çıkan *Load Maven Project* bildirimine tıklayın.
2. *File → Project Structure → SDK* kısmında JDK 25 seçili olsun.
3. `src/Main.java` dosyasını açıp yanındaki ▶ ile çalıştırın.

Bu şekilde çalıştırınca konsolda `Unsupported JavaFX configuration` ve `restricted method` uyarıları görünebilir. Zararsızdırlar. Uyarısız çalıştırmak için sağdaki *Maven* panelinden *Plugins → javafx → javafx:run* komutunu kullanın.

**Komut satırı** (`JAVA_HOME` JDK 25'i göstermeli)

```bash
./mvnw javafx:run
```

Windows'ta `mvnw.cmd javafx:run`.
