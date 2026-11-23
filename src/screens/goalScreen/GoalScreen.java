package screens.goalScreen;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import screens.BackButton;
import static screens.Theme.AMBER;
import static screens.Theme.BANNER;
import static screens.Theme.BG;
import static screens.Theme.CARD;
import static screens.Theme.GREEN;
import static screens.Theme.INNER;
import static screens.Theme.MUTED;
import static screens.Theme.PRIMARY;
import static screens.Theme.RED;
import static screens.Theme.TEXT;

public class GoalScreen extends BorderPane {

    // Renkler (Alaaddin'in ekranlarına göre)
    private static final String HEADER = "#232F5A";

    private static final String[] COLUMNS = {"Görev", "Öncelik", "Son Tarih", "Süre", "Durum"};

    // Dinamik hedef ve görev listeleri
    private final ObservableList<String> goals = FXCollections.observableArrayList(
            "Finale kadar 40 saat Veri Yapıları çalışmak",
            "Java Projesi Geliştirmek",
            "Kişisel Gelişim"
    );

    private final List<ObservableList<String[]>> tasksByGoal = new ArrayList<>();

    private final ListView<String> goalList = new ListView<>();
    private final TableView<String[]> table = new TableView<>();
    private final Label tasksTitle = label("Görevler", 17, true, TEXT);

    // İleride GoalService bağlamak için opsiyonel dinleyiciler
    private Consumer<String> onGoalAdded;
    private Consumer<String> onGoalDeleted;

    public GoalScreen() {
        initSampleTasks();

        setStyle("-fx-background-color: " + BG + "; -fx-font-family: 'Segoe UI';");
        setPadding(new Insets(20));
        setTop(new VBox(10, new BackButton(), createBanner()));
        setCenter(createBody());
        BorderPane.setMargin(getCenter(), new Insets(15, 0, 0, 0));

        goalList.getSelectionModel().selectedIndexProperty().addListener(
                (obs, oldIndex, newIndex) -> showTasks(newIndex.intValue()));
        if (!goals.isEmpty()) {
            goalList.getSelectionModel().select(0);
        }
    }

    private void initSampleTasks() {
        tasksByGoal.add(FXCollections.observableArrayList(Arrays.asList(
                new String[]{"Bağlı Liste çalışması", "Yüksek", "20.11.2026", "90 dk", "Bekliyor"},
                new String[]{"Yığın ve Kuyruk örnekleri", "Orta", "22.11.2026", "90 dk", "Devam Ediyor"},
                new String[]{"Hash tablosu tekrarı", "Orta", "25.11.2026", "60 dk", "Bekliyor"},
                new String[]{"İkili arama ağacı", "Acil", "27.11.2026", "120 dk", "Bekliyor"}
        )));
        tasksByGoal.add(FXCollections.observableArrayList(Arrays.asList(
                new String[]{"Ekran taslaklarını çizmek", "Yüksek", "30.10.2026", "60 dk", "Tamamlandı"},
                new String[]{"HomeScreen yazmak", "Yüksek", "01.11.2026", "180 dk", "Tamamlandı"},
                new String[]{"GoalScreen yazmak", "Orta", "05.11.2026", "120 dk", "Devam Ediyor"}
        )));
        tasksByGoal.add(FXCollections.observableArrayList(Arrays.asList(
                new String[]{"Günlük kitap okuma", "Düşük", "15.11.2026", "30 dk", "Bekliyor"},
                new String[]{"Haftalık değerlendirme", "Düşük", "20.11.2026", "30 dk", "Bekliyor"}
        )));
    }

    public void setOnGoalAdded(Consumer<String> onGoalAdded) {
        this.onGoalAdded = onGoalAdded;
    }

    public void setOnGoalDeleted(Consumer<String> onGoalDeleted) {
        this.onGoalDeleted = onGoalDeleted;
    }

    private VBox createBanner() {
        VBox banner = new VBox(4,
                label("Hedeflerin.", 24, true, TEXT),
                label("\"Büyük hedefler küçük görevlerle biter.\"", 13, false, TEXT));
        banner.setPadding(new Insets(18, 24, 18, 24));
        banner.setStyle("-fx-background-color: " + BANNER + "; -fx-background-radius: 14;");
        return banner;
    }

    private GridPane createBody() {
        GridPane body = new GridPane();
        body.setHgap(15);
        ColumnConstraints left = new ColumnConstraints();
        left.setPercentWidth(33);
        ColumnConstraints right = new ColumnConstraints();
        right.setPercentWidth(67);
        body.getColumnConstraints().addAll(left, right);
        RowConstraints row = new RowConstraints();
        row.setVgrow(Priority.ALWAYS);
        body.getRowConstraints().add(row);

        body.add(createLeftCard(), 0, 0);
        body.add(createRightCard(), 1, 0);
        return body;
    }

    private VBox createLeftCard() {
        VBox card = createCard();
        card.getChildren().add(label("Hedeflerim", 17, true, TEXT));

        goalList.setItems(goals);
        goalList.setStyle("-fx-control-inner-background: " + INNER + ";"
                + "-fx-background-color: " + INNER + "; -fx-background-radius: 10;");
        goalList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
                setPadding(new Insets(10));
                setStyle("-fx-background-color: " + (isSelected() ? PRIMARY : "transparent") + ";"
                        + "-fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8;");
            }

            @Override
            public void updateSelected(boolean selected) {
                super.updateSelected(selected);
                updateItem(getItem(), isEmpty());
            }
        });
        VBox.setVgrow(goalList, Priority.ALWAYS);

        Button add = createButton("Hedef Ekle", PRIMARY);
        Button delete = createButton("Hedef Sil", "#F97316");

        add.setOnAction(e -> handleAddGoal());
        delete.setOnAction(e -> handleDeleteGoal());

        HBox.setHgrow(add, Priority.ALWAYS);
        HBox.setHgrow(delete, Priority.ALWAYS);

        card.getChildren().addAll(goalList, new HBox(10, add, delete));
        return card;
    }

    private void handleAddGoal() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Yeni Hedef");
        dialog.setHeaderText("Yeni bir hedef oluştur");
        dialog.setContentText("Hedef adı:");

        dialog.showAndWait().ifPresent(input -> {
            String trimmed = input.trim();
            if (!trimmed.isEmpty()) {
                goals.add(trimmed);
                tasksByGoal.add(FXCollections.observableArrayList());
                goalList.getSelectionModel().select(goals.size() - 1);
                if (onGoalAdded != null) {
                    onGoalAdded.accept(trimmed);
                }
            }
        });
    }

    private void handleDeleteGoal() {
        int selectedIndex = goalList.getSelectionModel().getSelectedIndex();
        if (selectedIndex < 0 || selectedIndex >= goals.size()) {
            Alert warning = new Alert(Alert.AlertType.WARNING);
            warning.setTitle("Uyarı");
            warning.setHeaderText(null);
            warning.setContentText("Lütfen silmek için listeden bir hedef seçin.");
            warning.showAndWait();
            return;
        }

        String removedGoal = goals.get(selectedIndex);
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Hedefi Sil");
        confirm.setHeaderText(null);
        confirm.setContentText("\"" + removedGoal + "\" hedefini silmek istediğinize emin misiniz?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                goals.remove(selectedIndex);
                tasksByGoal.remove(selectedIndex);
                if (onGoalDeleted != null) {
                    onGoalDeleted.accept(removedGoal);
                }
                if (!goals.isEmpty()) {
                    int nextIndex = Math.min(selectedIndex, goals.size() - 1);
                    goalList.getSelectionModel().select(nextIndex);
                } else {
                    showTasks(-1);
                }
            }
        });
    }

    private VBox createRightCard() {
        VBox card = createCard();
        card.getChildren().add(tasksTitle);

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setStyle("-fx-control-inner-background: " + INNER + "; -fx-background-color: " + INNER + ";"
                + "-fx-table-cell-border-color: transparent; -fx-background-radius: 10;");
        table.setPlaceholder(label("Bu hedefte görev yok", 13, false, MUTED));

        for (int i = 0; i < COLUMNS.length; i++) {
            final int index = i;
            TableColumn<String[], String> column = new TableColumn<>(COLUMNS[i]);
            column.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[index]));
            column.setSortable(false);
            column.setCellFactory(col -> index == 1 ? priorityCell() : textCell());
            table.getColumns().add(column);
        }

        // Tablo başlığını koyu maviye boyar (iskelet çizildikten sonra)
        table.skinProperty().addListener((obs, oldSkin, newSkin) -> Platform.runLater(this::styleHeader));

        VBox.setVgrow(table, Priority.ALWAYS);
        card.getChildren().add(table);
        return card;
    }

    private void styleHeader() {
        for (Node n : table.lookupAll(".column-header-background")) {
            n.setStyle("-fx-background-color: " + HEADER + ";");
        }
        for (Node n : table.lookupAll(".column-header")) {
            n.setStyle("-fx-background-color: " + HEADER + "; -fx-size: 36px;");
        }
        for (Node n : table.lookupAll(".column-header .label")) {
            n.setStyle("-fx-text-fill: " + MUTED + "; -fx-font-weight: bold;");
        }
        for (Node n : table.lookupAll(".filler")) {
            n.setStyle("-fx-background-color: " + HEADER + ";");
        }
    }

    private void showTasks(int goalIndex) {
        if (goalIndex < 0 || goalIndex >= goals.size()) {
            tasksTitle.setText("Görevler");
            table.setItems(FXCollections.observableArrayList());
            return;
        }
        tasksTitle.setText("Görevler: " + goals.get(goalIndex));
        table.setItems(tasksByGoal.get(goalIndex));
    }

    private TableCell<String[], String> textCell() {
        return new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
                setStyle("-fx-text-fill: white; -fx-font-size: 13px; -fx-padding: 8;");
            }
        };
    }

    private TableCell<String[], String> priorityCell() {
        return new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
                String color = GREEN;
                if ("Acil".equals(item) || "Yüksek".equals(item)) {
                    color = RED;
                } else if ("Orta".equals(item)) {
                    color = AMBER;
                }
                setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold;"
                        + "-fx-font-size: 13px; -fx-padding: 8;");
            }
        };
    }

    // ---------- YARDIMCI METOTLAR ----------
    private Label label(String text, int size, boolean bold, String color) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: " + color + "; -fx-font-size: " + size + "px;"
                + (bold ? "-fx-font-weight: bold;" : ""));
        return l;
    }

    private VBox createCard() {
        VBox card = new VBox(10);
        card.setPadding(new Insets(16));
        card.setStyle("-fx-background-color: " + CARD + "; -fx-background-radius: 14;");
        return card;
    }

    private Button createButton(String text, String color) {
        Button b = new Button(text);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setCursor(Cursor.HAND);
        b.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white;"
                + "-fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 9 16;");
        b.setOnMouseEntered(e -> b.setOpacity(0.88));
        b.setOnMouseExited(e -> b.setOpacity(1.0));
        return b;
    }

    // GEÇİCİ: ekranı tek başına denemek için. Main hazır olunca sileceğiz.
    public static class Preview extends Application {
        @Override
        public void start(Stage stage) {
            stage.setTitle("GoalScreen deneme");
            stage.setScene(new Scene(new GoalScreen(), 1000, 650));
            stage.show();
        }
    }
}