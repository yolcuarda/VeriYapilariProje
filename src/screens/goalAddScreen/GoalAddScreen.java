package screens.goalAddScreen;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;
import models.Goal;
import screens.AppHeader;
import screens.InputFormat;
import screens.Sidebar;
import static screens.Theme.BANNER;
import static screens.Theme.BG;
import static screens.Theme.INNER;
import static screens.Theme.MUTED;
import static screens.Theme.PRIMARY;
import static screens.Theme.RED;
import static screens.Theme.TEXT;
import screens.Ui;
import static screens.Ui.label;
import services.GoalService;
import utils.DateUtils;
import utils.InputMask;
import utils.Validator;

import java.time.LocalDate;

// Hedef ekleme ve düzenleme formu (Görev Ekle ekranı gibi: solda form, sağda canlı önizleme).
// Çıkış için üstte "Çıkış" butonu vardır, pencere çarpısına gerek yoktur.
// Ekran sadece alanları kontrol eder, kaydetme işi GoalService'e aittir.
public class GoalAddScreen extends BorderPane {

    private static final int MAX_NAME_LENGTH = GoalService.MAX_TITLE_LENGTH;
    private static final String[] PRIORITIES = {"Düşük", "Orta", "Yüksek", "Acil"};

    private final TextField nameField = field("Örn: Finale kadar 40 saat Veri Yapıları çalışmak");
    private final TextArea descriptionArea = new TextArea();
    private final TextField startField = field("gg.aa.yy");
    private final TextField endField = field("gg.aa.yy");
    private final TextField hoursField = field("Örn: 40");

    private final Button[] priorityButtons = new Button[PRIORITIES.length];
    private String selectedPriority = "Orta";

    private final Label messageLabel = label("", 12, true, RED);

    private final Label previewName = label("Hedef adı", 16, true, TEXT);
    private final Label previewDescription = label("", 12, false, MUTED);
    private final Label previewDates = label("Tarih aralığı: -", 12, false, MUTED);
    private final Label previewHours = label("Hedef süre: -", 12, false, MUTED);
    private final HBox previewBadgeBox = new HBox();

    private final Label headerLabel = label("Yeni bir hedef ekle.", 26, true, TEXT);
    private final Button saveButton = Ui.button("Hedefi Kaydet", PRIMARY);

    // null ise yeni hedef ekleniyor, doluysa o hedef düzenleniyor
    private Goal editedGoal;

    private Runnable onExit;
    private Runnable onSaved;

    public GoalAddScreen() {
        setStyle("-fx-background-color: " + BG + "; -fx-font-family: 'Segoe UI';");
        setLeft(new Sidebar("goals"));

        InputFormat.date(startField);
        InputFormat.date(endField);
        InputFormat.integer(hoursField, 5);
        messageLabel.setWrapText(true);
        saveButton.setDefaultButton(true);
        descriptionArea.setPromptText("Hedefin hakkında kısa bir açıklama (isteğe bağlı)");
        descriptionArea.setPrefRowCount(3);
        descriptionArea.setWrapText(true);
        descriptionArea.setStyle("-fx-control-inner-background: " + INNER + "; -fx-text-fill: white;"
                + " -fx-prompt-text-fill: " + MUTED + "; -fx-background-radius: 10; -fx-font-size: 13px;");
        descriptionArea.textProperty().addListener((obs, o, n) -> refreshPreview());

        GridPane body = createBody();
        VBox main = new VBox(16, new AppHeader(), createExitRow(), createBanner(), body);
        VBox.setVgrow(body, Priority.ALWAYS);
        main.setPadding(new Insets(18, 22, 22, 22));

        ScrollPane scroll = new ScrollPane(main);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        setCenter(scroll);

        updatePriorityButtons();
        refreshPreview();
    }

    public void setOnExit(Runnable action) {
        this.onExit = action;
    }

    public void setOnSaved(Runnable action) {
        this.onSaved = action;
    }

    // Ekleme ve düzenleme aynı formu kullanır, sadece alanlar dolu gelir
    public void editGoal(Goal goal) {
        editedGoal = goal;
        nameField.setText(goal.getTitle());
        descriptionArea.setText(goal.getDescription());
        startField.setText(DateUtils.format(goal.getStartDate()));
        endField.setText(DateUtils.format(goal.getEndDate()));
        int hours = (goal.getTargetMinutes() + 59) / 60;
        hoursField.setText("" + (hours < 1 ? 1 : hours));
        selectedPriority = goal.getPriority().getLabel();
        headerLabel.setText("Hedefi düzenle.");
        saveButton.setText("Değişiklikleri Kaydet");
        updatePriorityButtons();
        refreshPreview();
    }

    // ---------- İSKELET ----------
    private HBox createExitRow() {
        Button exit = Ui.button("←  Çıkış", "#F97316");
        exit.setOnAction(e -> exit());
        HBox row = new HBox(exit);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private VBox createBanner() {
        VBox banner = new VBox(5,
                headerLabel,
                label("\"Hedefi olmayan gemiye hiçbir rüzgâr yardım edemez.\"", 13, false, "#FFE9D6"));
        banner.setPadding(new Insets(20, 26, 20, 26));
        banner.setStyle("-fx-background-color: " + BANNER + "; -fx-background-radius: 18;");
        return banner;
    }

    private GridPane createBody() {
        GridPane body = new GridPane();
        body.setHgap(16);
        ColumnConstraints left = new ColumnConstraints();
        left.setPercentWidth(62);
        ColumnConstraints right = new ColumnConstraints();
        right.setPercentWidth(38);
        body.getColumnConstraints().addAll(left, right);
        RowConstraints row = new RowConstraints();
        row.setVgrow(Priority.ALWAYS);
        body.getRowConstraints().add(row);

        body.add(createFormCard(), 0, 0);
        body.add(createPreviewCard(), 1, 0);
        return body;
    }

    private VBox createFormCard() {
        VBox card = Ui.card(null);

        HBox dates = new HBox(12,
                group("Başlangıç Tarihi", startField),
                group("Bitiş Tarihi", endField));
        HBox.setHgrow(dates.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(dates.getChildren().get(1), Priority.ALWAYS);

        HBox priorityRow = new HBox(8);
        for (int i = 0; i < PRIORITIES.length; i++) {
            final String name = PRIORITIES[i];
            Button b = new Button(name);
            b.setCursor(Cursor.HAND);
            b.setOnAction(e -> {
                selectedPriority = name;
                updatePriorityButtons();
                refreshPreview();
            });
            priorityButtons[i] = b;
            priorityRow.getChildren().add(b);
        }

        saveButton.setOnAction(e -> save());
        Button clear = Ui.button("Temizle", "rgba(255,255,255,0.18)");
        clear.setOnAction(e -> clearForm());
        HBox actions = new HBox(10, saveButton, clear);

        card.getChildren().addAll(
                group("Hedef Adı", nameField),
                group("Açıklama", descriptionArea),
                dates,
                group("Hedef Süre (saat)", hoursField),
                group("Öncelik", priorityRow),
                messageLabel,
                actions);
        return card;
    }

    private VBox createPreviewCard() {
        VBox card = Ui.card("Önizleme");

        previewName.setWrapText(true);
        previewDescription.setWrapText(true);

        HBox top = new HBox(10, previewName);
        HBox.setHgrow(previewName, Priority.ALWAYS);
        top.setAlignment(Pos.CENTER_LEFT);

        VBox inner = new VBox(10, top, previewBadgeBox, previewDates, previewHours, previewDescription);
        inner.setPadding(new Insets(14));
        inner.setStyle("-fx-background-color: " + INNER + "; -fx-background-radius: 12;");

        card.getChildren().add(inner);
        return card;
    }

    // ---------- DAVRANIŞ ----------
    private void exit() {
        if (onExit != null) {
            onExit.run();
        } else {
            System.out.println("Çıkış tıklandı -> yönlendirme henüz bağlanmadı.");
        }
    }

    private void save() {
        String name = nameField.getText() == null ? "" : nameField.getText().trim();
        String description = descriptionArea.getText() == null ? "" : descriptionArea.getText().trim();
        String start = InputMask.completeYear(startField.getText() == null ? "" : startField.getText().trim());
        String end = InputMask.completeYear(endField.getText() == null ? "" : endField.getText().trim());

        if (!Validator.isNotBlank(name)) {
            showError("Hedef adı boş olamaz.");
            return;
        }
        if (name.length() > MAX_NAME_LENGTH) {
            showError("Hedef adı en fazla " + MAX_NAME_LENGTH + " karakter olabilir.");
            return;
        }
        if (Validator.containsSeparator(name) || Validator.containsSeparator(description)) {
            showError("Alanlarda ; karakteri kullanılamaz.");
            return;
        }

        int startValue = parseDate(start);
        int endValue = parseDate(end);
        if (startValue < 0 || endValue < 0) {
            showError("Geçerli bir tarih gir: gg.aa.yy (örn: 20.11.26).");
            return;
        }
        if (endValue < startValue) {
            showError("Bitiş tarihi başlangıçtan önce olamaz.");
            return;
        }

        LocalDate startDate = DateUtils.parse(start);
        LocalDate endDate = DateUtils.parse(end);
        LocalDate today = LocalDate.now();
        boolean pastDate = editedGoal == null
                ? (startDate.isBefore(today) || endDate.isBefore(today))
                : ((startDate.isBefore(today) && !startDate.equals(editedGoal.getStartDate()))
                        || (endDate.isBefore(today) && !endDate.equals(editedGoal.getEndDate())));
        if (pastDate) {
            showError("Hedef tarihi bugünden önce olamaz.");
            return;
        }

        int hours = parseNumber(hoursField.getText() == null ? "" : hoursField.getText().trim());
        int maxHours = GoalService.maxHoursForRange(startDate, endDate);
        if (hours < 1 || hours > maxHours) {
            showError("Hedef süre 1 ile " + maxHours + " saat arasında olmalı.");
            return;
        }

        // javafx'in Priority sınıfıyla adı çakıştığı için modelin tam adı yazılır
        models.Priority priority = models.Priority.fromLabel(selectedPriority);
        GoalService service = GoalService.getInstance();
        GoalService.Result result = editedGoal == null
                ? service.addGoal(name, description, startDate, endDate, hours * 60, priority)
                : service.updateGoal(editedGoal, name, description, startDate, endDate, hours * 60, priority);
        if (result != GoalService.Result.SUCCESS) {
            showError(result.getMessage());
            return;
        }
        if (onSaved != null) {
            onSaved.run();
        }
    }

    private void clearForm() {
        if (editedGoal != null) {
            editGoal(editedGoal);
            messageLabel.setText("");
            return;
        }
        nameField.clear();
        descriptionArea.clear();
        startField.clear();
        endField.clear();
        hoursField.clear();
        selectedPriority = "Orta";
        messageLabel.setText("");
        updatePriorityButtons();
        refreshPreview();
    }

    private void showError(String text) {
        messageLabel.setStyle("-fx-text-fill: " + RED + "; -fx-font-size: 12px; -fx-font-weight: bold;");
        messageLabel.setText(text);
    }

    // ---------- ÖNİZLEME ----------
    private void refreshPreview() {
        String name = nameField.getText();
        previewName.setText(name == null || name.trim().isEmpty() ? "Hedef adı" : name.trim());

        String description = descriptionArea.getText();
        previewDescription.setText(description == null ? "" : description.trim());

        String start = startField.getText() == null ? "" : startField.getText().trim();
        String end = endField.getText() == null ? "" : endField.getText().trim();
        previewDates.setText("Tarih aralığı: " + (start.isEmpty() ? "-" : start) + "  →  " + (end.isEmpty() ? "-" : end));

        String hours = hoursField.getText() == null ? "" : hoursField.getText().trim();
        previewHours.setText("Hedef süre: " + (hours.isEmpty() ? "-" : hours + " saat"));

        previewBadgeBox.getChildren().setAll(Ui.badge(selectedPriority, Ui.priorityColor(selectedPriority)));
    }

    private void updatePriorityButtons() {
        for (int i = 0; i < PRIORITIES.length; i++) {
            boolean selected = PRIORITIES[i].equals(selectedPriority);
            String color = selected ? Ui.priorityColor(PRIORITIES[i]) : "rgba(255,255,255,0.14)";
            priorityButtons[i].setStyle("-fx-background-color: " + color + "; -fx-text-fill: white;"
                    + " -fx-font-weight: bold; -fx-background-radius: 999; -fx-padding: 8 20;");
        }
    }

    // ---------- TARİH / SAYI KONTROLÜ (hazır yardımcı kullanmadan) ----------
    // "gg.aa.yyyy" biçimini yyyyaagg sayısına çevirir; geçersizse -1 döner
    private int parseDate(String text) {
        if (text.length() != 10 || text.charAt(2) != '.' || text.charAt(5) != '.') {
            return -1;
        }
        int day = digits(text, 0, 2);
        int month = digits(text, 3, 5);
        int year = digits(text, 6, 10);
        if (day < 0 || month < 0 || year < 0) {
            return -1;
        }
        if (year < 2000 || year > 2100 || month < 1 || month > 12) {
            return -1;
        }
        if (day < 1 || day > daysInMonth(month, year)) {
            return -1;
        }
        return year * 10000 + month * 100 + day;
    }

    // text[from, to) aralığı yalnızca rakamsa sayıyı, değilse -1 döner
    private int digits(String text, int from, int to) {
        int value = 0;
        for (int i = from; i < to; i++) {
            char c = text.charAt(i);
            if (c < '0' || c > '9') {
                return -1;
            }
            value = value * 10 + (c - '0');
        }
        return value;
    }

    // Tamamı rakamsa sayıyı, boşsa veya harf içeriyorsa -1 döner
    private int parseNumber(String text) {
        if (text.isEmpty() || text.length() > 5) {
            return -1;
        }
        return digits(text, 0, text.length());
    }

    private int daysInMonth(int month, int year) {
        if (month == 2) {
            boolean leap = (year % 4 == 0 && year % 100 != 0) || year % 400 == 0;
            return leap ? 29 : 28;
        }
        if (month == 4 || month == 6 || month == 9 || month == 11) {
            return 30;
        }
        return 31;
    }

    // ---------- YARDIMCI METOTLAR ----------
    private TextField field(String prompt) {
        TextField f = new TextField();
        f.setPromptText(prompt);
        f.setStyle("-fx-background-color: " + INNER + "; -fx-text-fill: white;"
                + " -fx-prompt-text-fill: " + MUTED + "; -fx-background-radius: 10;"
                + " -fx-padding: 10 12; -fx-font-size: 13px;");
        f.textProperty().addListener((obs, o, n) -> refreshPreview());
        return f;
    }

    private VBox group(String title, javafx.scene.Node input) {
        return new VBox(6, label(title, 12, true, MUTED), input);
    }
}
