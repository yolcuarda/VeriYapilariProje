package screens.goalScreen;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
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

    // Renkler (Alaaddin'in ekranlarına göre)
    private static final String BG = "linear-gradient(to bottom right, #34478A, #4A62AE)";
    private static final String BANNER = "linear-gradient(to right, #5B6EE1, #FF6A00)";
    private static final String CARD = "rgba(255,255,255,0.10)";
    private static final String INNER = "#2A3868";
    private static final String HEADER = "#232F5A";
    private static final String TEXT = "#FFFFFF";
    private static final String MUTED = "#C7D2F0";
    private static final String PRIMARY = "#5BB8F5";
    private static final String RED = "#EF4444";
    private static final String AMBER = "#F59E0B";
    private static final String GREEN = "#10B981";

    // GEÇİCİ örnek veri: GoalService ve TaskService'ten gelecek
    private static final String[] GOALS = {
            "Finale kadar 40 saat Veri Yapıları çalışmak",
            "Java Projesi Geliştirmek",
            "Kişisel Gelişim"
    };

    private static final String[][][] TASKS = {
            {
                    {"Bağlı Liste çalışması", "Yüksek", "20.11.2026", "90 dk", "Bekliyor"},
                    {"Yığın ve Kuyruk örnekleri", "Orta", "22.11.2026", "90 dk", "Devam Ediyor"},
                    {"Hash tablosu tekrarı", "Orta", "25.11.2026", "60 dk", "Bekliyor"},
                    {"İkili arama ağacı", "Acil", "27.11.2026", "120 dk", "Bekliyor"}
            },
            {
                    {"Ekran taslaklarını çizmek", "Yüksek", "30.10.2026", "60 dk", "Tamamlandı"},
                    {"HomeScreen yazmak", "Yüksek", "01.11.2026", "180 dk", "Tamamlandı"},
                    {"GoalScreen yazmak", "Orta", "05.11.2026", "120 dk", "Devam Ediyor"}
            },
            {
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
        setTop(createBanner());
        setCenter(createBody());
        BorderPane.setMargin(getCenter(), new Insets(15, 0, 0, 0));

        goalList.getSelectionModel().selectedIndexProperty().addListener(
                (obs, oldIndex, newIndex) -> showTasks(newIndex.intValue()));
        goalList.getSelectionModel().select(0);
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

        goalList.setItems(FXCollections.observableArrayList(GOALS));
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

        // Butonlar şimdilik boş. GoalService hazır olunca bağlanacak.
        Button add = createButton("Hedef Ekle", PRIMARY);
        Button delete = createButton("Hedef Sil", "#F97316");
        HBox.setHgrow(add, Priority.ALWAYS);
        HBox.setHgrow(delete, Priority.ALWAYS);

        card.getChildren().addAll(goalList, new HBox(10, add, delete));
        return card;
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
        if (goalIndex < 0) {
            tasksTitle.setText("Görevler");
            table.getItems().clear();
            return;
        }
        tasksTitle.setText("Görevler: " + GOALS[goalIndex]);
        table.setItems(FXCollections.observableArrayList(TASKS[goalIndex]));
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
        b.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white;"
                + "-fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 9 16;");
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