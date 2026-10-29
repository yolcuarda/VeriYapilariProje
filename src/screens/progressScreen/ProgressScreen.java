package screens.progressScreen;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;

public class ProgressScreen extends JPanel {

    // Renk paleti (HomeScreen ve GoalScreen ile aynı)
    private static final Color BG = new Color(0x0F172A);
    private static final Color CARD = new Color(0x1E293B);
    private static final Color PRIMARY = new Color(0x6366F1);
    private static final Color TEXT = new Color(0xE2E8F0);
    private static final Color MUTED = new Color(0x94A3B8);
    private static final Color RED = new Color(0xEF4444);
    private static final Color AMBER = new Color(0xF59E0B);
    private static final Color GREEN = new Color(0x10B981);

    // GEÇİCİ: örnek veriler. Servisler hazır olunca ProgressService'ten gelecek.
    private static final int TOTAL_GOALS = 3;
    private static final int COMPLETED_TASKS = 5;
    private static final String TOTAL_STUDY_TIME = "12.5 saat";
    private static final int OVERDUE_TASKS = 0;
    private static final int OVERALL_PERCENT = 42;

    private static final String[] GOAL_NAMES = {
            "Finale kadar 40 saat Veri Yapıları çalışmak",
            "Java Projesi Geliştirmek",
            "Kişisel Gelişim"
    };
    private static final int[] GOAL_PERCENTS = {60, 30, 20};
    private static final Color[] GOAL_COLORS = {PRIMARY, new Color(0x06B6D4), AMBER};

    public ProgressScreen() {
        setLayout(new BorderLayout(0, 15));
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Üst başlık
        JLabel title = new JLabel("İlerleme");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(TEXT);
        add(title, BorderLayout.NORTH);

        // Başlığın altındaki her şey
        JPanel content = new JPanel(new BorderLayout(0, 15));
        content.setBackground(BG);
        content.add(createStatRow(), BorderLayout.NORTH);
        content.add(createBottom(), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    // ---------- ÜST SATIR: 4 özet kartı ----------
    private JPanel createStatRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, 15, 0));
        row.setBackground(BG);
        row.add(createStatCard("Toplam Hedef", String.valueOf(TOTAL_GOALS), PRIMARY));
        row.add(createStatCard("Tamamlanan Görev", String.valueOf(COMPLETED_TASKS), GREEN));
        row.add(createStatCard("Toplam Çalışma Süresi", TOTAL_STUDY_TIME, AMBER));
        row.add(createStatCard("Geciken Görev", String.valueOf(OVERDUE_TASKS),
                OVERDUE_TASKS > 0 ? RED : GREEN));
        return row;
    }

    private JPanel createStatCard(String label, String value, Color valueColor) {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 4));
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));

        JLabel name = new JLabel(label);
        name.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        name.setForeground(MUTED);

        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 28));
        val.setForeground(valueColor);

        card.add(name);
        card.add(val);
        return card;
    }

    // ---------- ALT ALAN: halka + hedef bazlı ilerleme ----------
    private JPanel createBottom() {
        JPanel bottom = new JPanel(new GridBagLayout());
        bottom.setBackground(BG);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;

        // Sol: genel ilerleme halkası
        JPanel left = createCard("Genel İlerleme");
        left.add(new ProgressRing(OVERALL_PERCENT), BorderLayout.CENTER);
        c.gridx = 0; c.weightx = 1;
        c.insets = new Insets(0, 0, 0, 15);
        bottom.add(left, c);

        // Sağ: her hedefin ilerleme çubuğu
        JPanel right = createCard("Hedef Bazlı İlerleme");
        JPanel list = new JPanel(new GridLayout(0, 1, 0, 18));
        list.setBackground(CARD);
        list.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        for (int i = 0; i < GOAL_NAMES.length; i++) {
            list.add(createGoalItem(GOAL_NAMES[i], GOAL_PERCENTS[i], GOAL_COLORS[i]));
        }
        right.add(list, BorderLayout.CENTER);
        c.gridx = 1; c.weightx = 2;
        c.insets = new Insets(0, 0, 0, 0);
        bottom.add(right, c);

        return bottom;
    }

    // Bir hedefin adı, yüzdesi ve ilerleme çubuğu
    private JPanel createGoalItem(String name, int percent, Color color) {
        JPanel item = new JPanel(new BorderLayout(0, 6));
        item.setBackground(CARD);

        JPanel head = new JPanel(new BorderLayout());
        head.setBackground(CARD);
        JLabel n = new JLabel(name);
        n.setForeground(TEXT);
        n.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JLabel p = new JLabel("%" + percent);
        p.setForeground(MUTED);
        p.setFont(new Font("Segoe UI", Font.BOLD, 14));
        head.add(n, BorderLayout.WEST);
        head.add(p, BorderLayout.EAST);

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(percent);
        bar.setForeground(color);
        bar.setBackground(BG);
        bar.setBorderPainted(false);
        bar.setPreferredSize(new Dimension(100, 10));

        item.add(head, BorderLayout.NORTH);
        item.add(bar, BorderLayout.CENTER);
        return item;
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

    // Yuvarlak ilerleme halkası (ortada %42 gibi)
    private static class ProgressRing extends JComponent {
        private final int percent;

        ProgressRing(int percent) {
            this.percent = percent;
            setPreferredSize(new Dimension(200, 200));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int size = Math.min(getWidth(), getHeight()) - 30;
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;

            g2.setStroke(new BasicStroke(14, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(0x0F172A));
            g2.drawOval(x, y, size, size);
            g2.setColor(new Color(0x10B981));
            g2.drawArc(x, y, size, size, 90, -(360 * percent / 100));

            g2.setColor(new Color(0xE2E8F0));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 32));
            String text = "%" + percent;
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, (getWidth() - fm.stringWidth(text)) / 2, getHeight() / 2 + 6);

            g2.setColor(new Color(0x94A3B8));
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            fm = g2.getFontMetrics();
            String sub = "Toplam İlerleme";
            g2.drawString(sub, (getWidth() - fm.stringWidth(sub)) / 2, getHeight() / 2 + 28);
            g2.dispose();
        }
    }

    // GEÇİCİ: ekranı tek başına denemek için. Main hazır olunca sileceğiz.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("ProgressScreen deneme");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new ProgressScreen());
            frame.setSize(1150, 720);
            frame.setVisible(true);
        });
    }
}