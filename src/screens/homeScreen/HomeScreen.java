package screens.homeScreen;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class HomeScreen extends JPanel {

    // Renk paleti (tasarımdan)
    private static final Color BG = new Color(0x0F172A);
    private static final Color CARD = new Color(0x1E293B);
    private static final Color PRIMARY = new Color(0x6366F1);
    private static final Color PURPLE = new Color(0x8B5CF6);
    private static final Color TEXT = new Color(0xE2E8F0);
    private static final Color MUTED = new Color(0x94A3B8);
    private static final Color RED = new Color(0xEF4444);
    private static final Color AMBER = new Color(0xF59E0B);
    private static final Color GREEN = new Color(0x10B981);

    public HomeScreen() {
        setLayout(new BorderLayout(0, 15));
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(createBanner(), BorderLayout.NORTH);
        add(createBody(), BorderLayout.CENTER);
    }

    // ---------- ÜST BANT: motivasyon yazısı ----------
    private JPanel createBanner() {
        JPanel banner = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, new Color(0x1E1B4B),
                        getWidth(), 0, new Color(0x9A4A3A)));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        banner.setLayout(new GridLayout(2, 1, 0, 5));
        banner.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        banner.setPreferredSize(new Dimension(100, 120));

        JLabel big = new JLabel("Hedeflerine giden yol planla başla.");
        big.setFont(new Font("Segoe UI", Font.BOLD, 26));
        big.setForeground(Color.WHITE);

        JLabel quote = new JLabel("\"Küçük adımlar, büyük sonuçlar doğurur.\"");
        quote.setFont(new Font("Segoe UI", Font.ITALIC, 15));
        quote.setForeground(new Color(0xE2E8F0));

        banner.add(big);
        banner.add(quote);
        return banner;
    }

    // ---------- ORTA ALAN: 3 sütun ----------
    private JPanel createBody() {
        JPanel body = new JPanel(new GridBagLayout());
        body.setBackground(BG);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.insets = new Insets(0, 0, 0, 15);

        c.gridx = 0; c.weightx = 3;
        body.add(createPlanCard(), c);

        c.gridx = 1; c.weightx = 2;
        body.add(createMiddleColumn(), c);

        c.gridx = 2; c.weightx = 2;
        c.insets = new Insets(0, 0, 0, 0);
        body.add(createRightColumn(), c);
        return body;
    }

    // Bugünün Planı
    // GEÇİCİ: örnek veriler. Servisler hazır olunca StudyPlanService'ten gelecek.
    private JPanel createPlanCard() {
        JPanel card = createCard("Bugünün Planı");
        JPanel rows = new JPanel(new GridLayout(0, 1, 0, 8));
        rows.setBackground(CARD);
        rows.add(createTaskRow("Veri Yapıları - Bağlı Liste çalışması", "09:00 - 10:30", "Yüksek", RED, true));
        rows.add(createTaskRow("Yığın ve Kuyruk örnekleri", "11:00 - 12:30", "Orta", AMBER, false));
        rows.add(createTaskRow("Kütüphane ödevi (rapor taslağı)", "14:00 - 16:00", "Orta", AMBER, false));
        rows.add(createTaskRow("Günlük değerlendirme", "16:30 - 17:00", "Düşük", GREEN, false));
        card.add(rows, BorderLayout.CENTER);
        return card;
    }

    // Orta sütun: En Acil Görev + Hızlı Erişim
    private JPanel createMiddleColumn() {
        JPanel col = new JPanel(new GridLayout(2, 1, 0, 15));
        col.setBackground(BG);

        // En Acil Görev (GEÇİCİ örnek veri; TaskService'ten gelecek)
        JPanel urgent = createCard("En Acil Görev");
        JPanel inner = new JPanel(new GridLayout(3, 1, 0, 8));
        inner.setBackground(BG);
        inner.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setBackground(BG);
        JLabel name = new JLabel("Yığın ve Kuyruk örnekleri");
        name.setFont(new Font("Segoe UI", Font.BOLD, 15));
        name.setForeground(TEXT);
        top.add(name, BorderLayout.CENTER);
        top.add(createBadge("Orta", AMBER), BorderLayout.EAST);
        JLabel when = new JLabel("Bugün • 11:00 - 12:30");
        when.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        when.setForeground(MUTED);
        inner.add(top);
        inner.add(when);
        inner.add(createButton("Göreve Git"));
        urgent.add(inner, BorderLayout.CENTER);

        // Hızlı Erişim
        JPanel quick = createCard("Hızlı Erişim");
        JPanel buttons = new JPanel(new GridLayout(1, 3, 10, 0));
        buttons.setBackground(CARD);
        buttons.add(createButton("Yeni Hedef"));
        buttons.add(createButton("Görev Ekle"));
        buttons.add(createButton("Zamanlayıcı"));
        quick.add(buttons, BorderLayout.CENTER);

        col.add(urgent);
        col.add(quick);
        return col;
    }

    // Sağ sütun: Genel İlerleme + Son Aktiviteler
    private JPanel createRightColumn() {
        JPanel col = new JPanel(new GridLayout(2, 1, 0, 15));
        col.setBackground(BG);

        // Genel İlerleme (GEÇİCİ örnek veri; ProgressService'ten gelecek)
        JPanel progress = createCard("Genel İlerleme");
        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setBackground(CARD);
        content.add(new ProgressRing(42), BorderLayout.CENTER);
        JPanel bars = new JPanel(new GridLayout(3, 1, 0, 6));
        bars.setBackground(CARD);
        bars.add(createProgressItem("Veri Yapıları", 60, PRIMARY));
        bars.add(createProgressItem("Proje Geliştirme", 30, PRIMARY));
        bars.add(createProgressItem("Diğer", 20, GREEN));
        content.add(bars, BorderLayout.SOUTH);
        progress.add(content, BorderLayout.CENTER);

        // Son Aktiviteler (GEÇİCİ örnek veri)
        JPanel activity = createCard("Son Aktiviteler");
        JPanel list = new JPanel(new GridLayout(3, 1, 0, 6));
        list.setBackground(CARD);
        list.add(createActivity("Yığın ve Kuyruk görevi eklendi", "2 saat önce"));
        list.add(createActivity("Hedef oluşturuldu: Veri Yapıları", "5 saat önce"));
        list.add(createActivity("Profil güncellendi", "1 gün önce"));
        activity.add(list, BorderLayout.CENTER);

        col.add(progress);
        col.add(activity);
        return col;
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

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(PRIMARY);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setPreferredSize(new Dimension(100, 38));
        return button;
    }

    private JLabel createBadge(String text, Color color) {
        JLabel badge = new JLabel(text, SwingConstants.CENTER);
        badge.setForeground(Color.WHITE);
        badge.setBackground(color);
        badge.setOpaque(true);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        badge.setPreferredSize(new Dimension(70, 24));
        return badge;
    }

    private JPanel createTaskRow(String name, String time, String priority, Color color, boolean done) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setBackground(BG);
        row.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 12));

        JCheckBox check = new JCheckBox();
        check.setSelected(done);
        check.setBackground(BG);

        JPanel texts = new JPanel(new GridLayout(2, 1));
        texts.setBackground(BG);
        JLabel nameLabel = new JLabel(name);
        nameLabel.setForeground(TEXT);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        JLabel timeLabel = new JLabel(time);
        timeLabel.setForeground(MUTED);
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        texts.add(nameLabel);
        texts.add(timeLabel);

        row.add(check, BorderLayout.WEST);
        row.add(texts, BorderLayout.CENTER);
        row.add(createBadge(priority, color), BorderLayout.EAST);
        return row;
    }

    private JPanel createProgressItem(String name, int percent, Color color) {
        JPanel item = new JPanel(new BorderLayout(0, 2));
        item.setBackground(CARD);

        JPanel head = new JPanel(new BorderLayout());
        head.setBackground(CARD);
        JLabel n = new JLabel(name);
        n.setForeground(TEXT);
        n.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JLabel p = new JLabel("%" + percent);
        p.setForeground(MUTED);
        p.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        head.add(n, BorderLayout.WEST);
        head.add(p, BorderLayout.EAST);

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(percent);
        bar.setForeground(color);
        bar.setBackground(BG);
        bar.setBorderPainted(false);
        bar.setPreferredSize(new Dimension(100, 8));

        item.add(head, BorderLayout.NORTH);
        item.add(bar, BorderLayout.CENTER);
        return item;
    }

    private JPanel createActivity(String text, String time) {
        JPanel p = new JPanel(new GridLayout(2, 1));
        p.setBackground(CARD);
        JLabel t = new JLabel(text);
        t.setForeground(TEXT);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JLabel tm = new JLabel(time);
        tm.setForeground(MUTED);
        tm.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        p.add(t);
        p.add(tm);
        return p;
    }

    // Yuvarlak ilerleme halkası (ortada %42 gibi)
    private static class ProgressRing extends JComponent {
        private final int percent;

        ProgressRing(int percent) {
            this.percent = percent;
            setPreferredSize(new Dimension(130, 130));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int size = Math.min(getWidth(), getHeight()) - 20;
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;

            g2.setStroke(new BasicStroke(10, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(0x0F172A));
            g2.drawOval(x, y, size, size);
            g2.setColor(new Color(0x10B981));
            g2.drawArc(x, y, size, size, 90, -(360 * percent / 100));

            g2.setColor(new Color(0xE2E8F0));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
            String text = "%" + percent;
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, (getWidth() - fm.stringWidth(text)) / 2, getHeight() / 2 + 2);

            g2.setColor(new Color(0x94A3B8));
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            fm = g2.getFontMetrics();
            String sub = "Tamamlandı";
            g2.drawString(sub, (getWidth() - fm.stringWidth(sub)) / 2, getHeight() / 2 + 18);
            g2.dispose();
        }
    }

    // GEÇİCİ: ekranı tek başına denemek için. Main hazır olunca sileceğiz.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("HomeScreen deneme");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new HomeScreen());
            frame.setSize(1150, 720);
            frame.setVisible(true);
        });
    }
}