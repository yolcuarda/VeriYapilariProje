package screens.goalScreen;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class GoalScreen extends JPanel {

    // Renk paleti (HomeScreen ile aynı)
    private static final Color BG = new Color(0x0F172A);
    private static final Color CARD = new Color(0x1E293B);
    private static final Color PRIMARY = new Color(0x6366F1);
    private static final Color TEXT = new Color(0xE2E8F0);
    private static final Color MUTED = new Color(0x94A3B8);
    private static final Color RED = new Color(0xEF4444);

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

    private final JList<String> goalList;
    private final DefaultTableModel tableModel;
    private final JLabel tasksTitle;

    public GoalScreen() {
        setLayout(new BorderLayout(0, 15));
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Üst başlık
        JLabel title = new JLabel("Hedefler");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(TEXT);
        add(title, BorderLayout.NORTH);

        // Sol: hedef listesi
        goalList = new JList<>(GOALS);
        goalList.setBackground(BG);
        goalList.setForeground(TEXT);
        goalList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        goalList.setSelectionBackground(PRIMARY);
        goalList.setSelectionForeground(Color.WHITE);
        goalList.setFixedCellHeight(40);
        goalList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane goalScroll = new JScrollPane(goalList);
        goalScroll.setBorder(BorderFactory.createEmptyBorder());
        goalScroll.getViewport().setBackground(BG);

        JPanel leftCard = createCard("Hedeflerim");
        leftCard.add(goalScroll, BorderLayout.CENTER);

        JPanel goalButtons = new JPanel(new GridLayout(1, 2, 10, 0));
        goalButtons.setBackground(CARD);
        goalButtons.add(createButton("Hedef Ekle", PRIMARY));
        goalButtons.add(createButton("Hedef Sil", RED));
        leftCard.add(goalButtons, BorderLayout.SOUTH);

        // Sağ: görev tablosu
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // tabloda elle düzenleme yok
            }
        };
        JTable table = createTable(tableModel);

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createEmptyBorder());
        tableScroll.getViewport().setBackground(BG);

        JPanel rightCard = createCard("Görevler");
        tasksTitle = (JLabel) ((BorderLayout) rightCard.getLayout()).getLayoutComponent(BorderLayout.NORTH);
        rightCard.add(tableScroll, BorderLayout.CENTER);

        // Sol ve sağı yan yana koy
        JPanel body = new JPanel(new GridBagLayout());
        body.setBackground(BG);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.gridx = 0; c.weightx = 1;
        c.insets = new Insets(0, 0, 0, 15);
        body.add(leftCard, c);
        c.gridx = 1; c.weightx = 2;
        c.insets = new Insets(0, 0, 0, 0);
        body.add(rightCard, c);
        add(body, BorderLayout.CENTER);

        // Bir hedef seçilince sağdaki görevleri değiştir
        goalList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showTasks(goalList.getSelectedIndex());
            }
        });
        goalList.setSelectedIndex(0); // açılışta ilk hedef seçili olsun
    }

    // Seçilen hedefin görevlerini tabloya doldurur
    private void showTasks(int goalIndex) {
        tableModel.setRowCount(0);
        if (goalIndex < 0) {
            tasksTitle.setText("Görevler");
            return;
        }
        tasksTitle.setText("Görevler: " + GOALS[goalIndex]);
        for (String[] row : TASKS[goalIndex]) {
            tableModel.addRow(row);
        }
    }

    // ---------- YARDIMCI METOTLAR ----------
    private JPanel createCard(String cardTitle) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JLabel label = new JLabel(cardTitle);
        label.setFont(new Font("Segoe UI", Font.BOLD, 17));
        label.setForeground(TEXT);
        card.add(label, BorderLayout.NORTH);
        return card;
    }

    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setPreferredSize(new Dimension(100, 38));
        // Şimdilik tıklayınca bir şey yapmıyor. Servis hazır olunca bağlanacak.
        return button;
    }

    private JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setBackground(BG);
        table.setForeground(TEXT);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(34);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(PRIMARY);
        table.setSelectionForeground(Color.WHITE);
        table.setFillsViewportHeight(true);

        // Başlık satırı
        JTableHeader header = table.getTableHeader();
        header.setBackground(CARD);
        header.setForeground(MUTED);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setReorderingAllowed(false);

        // Öncelik sütununu renklendir
        table.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                                                           boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                String p = String.valueOf(value);
                if (!selected) {
                    setForeground(switch (p) {
                        case "Acil", "Yüksek" -> new Color(0xEF4444);
                        case "Orta" -> new Color(0xF59E0B);
                        default -> new Color(0x10B981);
                    });
                }
                setFont(getFont().deriveFont(Font.BOLD));
                return this;
            }
        });
        return table;
    }

    // GEÇİCİ: ekranı tek başına denemek için. Main hazır olunca sileceğiz.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("GoalScreen deneme");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new GoalScreen());
            frame.setSize(1150, 720);
            frame.setVisible(true);
        });
    }
}