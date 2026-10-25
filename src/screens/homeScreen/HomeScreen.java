package screens.homeScreen;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class HomeScreen extends JPanel {

    public HomeScreen() {
        setLayout(new BorderLayout());

        // Üstteki başlık
        JLabel title = new JLabel("Ana Sayfa", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        add(title, BorderLayout.NORTH);

        // Alttaki menü butonları
        JPanel menu = new JPanel(new GridLayout(1, 0, 10, 10));
        JButton goalsButton = new JButton("Hedefler");
        JButton progressButton = new JButton("İlerleme");
        JButton addTaskButton = new JButton("Görev Ekle");
        JButton profileButton = new JButton("Profil");

        menu.add(goalsButton);
        menu.add(progressButton);
        menu.add(addTaskButton);
        menu.add(profileButton);
        add(menu, BorderLayout.SOUTH);
    }

    // GEÇİCİ: ekranı tek başına denemek için. Main hazır olunca sileceğiz.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("HomeScreen deneme");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new HomeScreen());
            frame.setSize(800, 600);
            frame.setVisible(true);
        });
    }
}