package screens.goalScreen;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class GoalScreen extends BorderPane {

    // Renk paleti (HomeScreen ile aynı)
    private static final String BG = "#0F172A";
    private static final String CARD = "#1E293B";
    private static final String PRIMARY = "#6366F1";
    private static final String TEXT = "#E2E8F0";
    private static final String MUTED = "#94A3B8";
    private static final String RED = "#EF4444";
    private static final String AMBER = "#F59E0B";
    private static final String GREEN = "#10B981";

    // GEÇİCİ: örnek veriler. Servisler hazır olunca GoalService ve TaskService'ten gelecek.
    private static final String[] GOALS = {
            "Finale kadar 40 saat Veri Yapıları çalışmak",
            "Java Projesi Geliştirmek",
            "Kişisel Gelişim"
    };

    private static final String[][][] TASKS = {
            { // Hedef 1
                    {"Bağlı Liste çalışması", "Yüksek", "20.11.2026", "90 dk", "Bekliyor"},
                    {"Yığın ve Kuyruk örnekleri", "Orta", "22.11.2026", "90 dk", "Devam Ediyor"},
                    {"Hash tablosu tekrarı", "Orta", "25.11.2026", "60 dk", "Bekliyor"},
                    {"İkili arama ağacı", "Acil", "27.11.2026", "120 dk", "Bekliyor"}
            },
            { // Hedef 2
                    {"Ekran taslaklarını çizmek", "Yüksek", "30.10.2026", "60 dk", "Tamamlandı"},
                    {"HomeScreen yazmak", "Yüksek", "01.11.2026", "180 dk", "Tamamlandı"},
                    {"GoalScreen yazmak", "Orta", "05.11.2026", "120 dk", "Devam Ediyor"}
            },
            { // Hedef 3
                    {"Günlük kitap okuma", "Düşük", "15.11.2026", "30 dk", "Bekliyor"},
                    {"Haftalık değerlendirme", "Düşük", "20.11.2026", "30 dk", "Bekliyor"}
            }
    };

    private static final String[] COLUMNS = {"Görev", "Öncelik", "Son Tarih", "Süre", "Durum"};

    private final ListView<String> goalList = new ListView<>();
    private final TableView<String[]> table = new TableView<>();
    private final Label tasksTitle = label("Görevler", 17, true, TEXT);

    public GoalScreen() {
        setStyle("-fx-background-color: " + BG + "; -fx-font-family: 'Segoe UI';");
        setPadding(new Insets(20));

        setTop(label("Hedefler", 26, true, TEXT));
        BorderPane.setMargin(getTop(), new Insets(0, 0, 15, 0));
        setCenter(createBody());

        // Bir hedef seçilince sağdaki görevleri değiştir
        goalList.getSelectionModel().selectedIndexProperty().addListener(
                (obs, oldIndex, newIndex) -> showTasks(newIndex.intValue()));
        goalList.getSelectionModel().select(0); // açılışta ilk hedef seçili olsun
    }

    // Sol (hedefler) ve sağ (görevler) kartları yan yana koyar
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

    // Sol kart: hedef listesi + Ekle / Sil butonları
    private VBox createLeftCard() {
        VBox card = createCard();
        card.getChildren().add(label("Hedeflerim", 17, true, TEXT));

        goalList.setItems(FXCollections.observableArrayList(GOALS));
        goalList.setStyle("-fx-control-inner-background: " + BG + ";"
                + "-fx-background-color: " + BG + "; -fx-background-radius: 8;");
        goalList.setCellFactory(lv -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
                setPadding(new Insets(10));
                String bg = isSelected() ? PRIMARY : BG;
                setStyle("-fx-background-color: " + bg + "; -fx-text-fill: "
                        + (isSelected() ? "white" : TEXT) + "; -fx-font-size: 14px;");
            }

            @Override
            public void updateSelected(boolean selected) {
                super.updateSelected(selected);
                updateItem(getItem(), isEmpty());
            }
        });
        VBox.setVgrow(goalList, Priority.ALWAYS);

        // Butonlar şimdilik tıklayınca bir şey yapmıyor. Servis hazır olunca bağlanacak.
        Button add = createButton("Hedef Ekle", PRIMARY);
        Button delete = createButton("Hedef Sil", RED);
        HBox.setHgrow(add, Priority.ALWAYS);
        HBox.setHgrow(delete, Priority.ALWAYS);
        HBox buttons = new HBox(10, add, delete);

        card.getChildren().addAll(goalList, buttons);
        return card;
    }

    // Sağ kart: seçili hedefin görev tablosu
    private VBox createRightCard() {
        VBox card = createCard();
        card.getChildren().add(tasksTitle);

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setStyle("-fx-control-inner-background: " + BG + "; -fx-background-color: " + BG + ";"
                + "-fx-table-cell-border-color: transparent; -fx-background-radius: 8;");
        table.setPlaceholder(label("Bu hedefte görev yok", 13, false, MUTED));

        for (int i = 0; i < COLUMNS.length; i++) {
            final int index = i;
            TableColumn<String[], String> column = new TableColumn<>(COLUMNS[i]);
            column.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[index]));
            column.setSortable(false);
            if (index == 1) {
                column.setCellFactory(col -> priorityCell());
            } else {
                column.setCellFactory(col -> textCell());
            }
            table.getColumns().add(column);
        }

        VBox.setVgrow(table, Priority.ALWAYS);
        card.getChildren().add(table);
        return card;
    }

    // Seçilen hedefin görevlerini tabloya doldurur
    private void showTasks(int goalIndex) {
        if (goalIndex < 0) {
            tasksTitle.setText("Görevler");
            table.getItems().clear();
            return;
        }
        tasksTitle.setText("Görevler: " + GOALS[goalIndex]);
        table.setItems(FXCollections.observableArrayList(TASKS[goalIndex]));
    }

    // Normal metin hücresi
    private TableCell<String[], String> textCell() {
        return new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
                setStyle("-fx-text-fill: " + TEXT + "; -fx-font-size: 13px; -fx-padding: 8;");
            }
        };
    }

    // Öncelik hücresi: renkli ve kalın yazı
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
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: " + CARD + "; -fx-background-radius: 10;");
        return card;
    }

    private Button createButton(String text, String color) {
        Button b = new Button(text);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white;"
                + "-fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 9 16;");
        return b;
    }

    // GEÇİCİ: ekranı tek başına denemek için. Main hazır olunca sileceğiz.
    public static class Preview extends Application {
        @Override
        public void start(Stage stage) {
            stage.setTitle("GoalScreen deneme");
            stage.setScene(new Scene(new GoalScreen(), 1150, 720));
            stage.show();
        }
    }
}