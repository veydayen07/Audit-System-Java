package view;

import java.awt.*;
import java.io.File;
import javax.swing.*;
import util.Refreshable;
import util.Theme;

/**
 * Modul About Us (meniru page/about-us/index.php).
 */
public class AboutUsPanel extends JPanel implements Refreshable {

    private static final String[][] MEMBERS = {
        {"Veydayen Fatzla Al Fiansyach", "Ketua Tim (Full Stack Developer)", "202343501481", "dayen.jpg"},
        {"Chandra Wijaya purba", "Anggota", "202343501330", "chandra.jpeg"},
        {"Mochammad Akbar Ramadhani", "Anggota", "202343501401", "akbar.jpeg"},
        {"Jehosaphat Wisdom", "Anggota", "202343501516", "wisdom.jpeg"},
        {"Theresa Maria", "Anggota", "202343501330", "theresa.jpeg"},
        {"Arif Suheryanto", "Anggota", "202343501330", ""},
        {"Muhammad Dewanto", "Anggota", "202343501370", "dewa.jpeg"},
        {"Danish Rafi", "Anggota", "202343501486", ""}
    };

    public AboutUsPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_SURFACE);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Theme.BG_SURFACE);
        content.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));

        JLabel title = new JLabel("Meet Our Team", SwingConstants.CENTER);
        title.setFont(Theme.font(Font.BOLD, 28));
        title.setForeground(Theme.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Mengenal lebih dekat para anggota tim pengembang Audit System.", SwingConstants.CENTER);
        sub.setFont(Theme.font(Font.PLAIN, 14));
        sub.setForeground(Theme.SECONDARY);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        content.add(title);
        content.add(Box.createVerticalStrut(6));
        content.add(sub);
        content.add(Box.createVerticalStrut(24));

        JPanel grid = new JPanel(new GridLayout(2, 4, 16, 16));
        grid.setOpaque(false);
        grid.setMaximumSize(new Dimension(1100, 480));

        for (String[] m : MEMBERS) {
            grid.add(memberCard(m[0], m[1], m[2], m[3]));
        }
        content.add(grid);

        JScrollPane outer = new JScrollPane(content);
        outer.setBorder(BorderFactory.createEmptyBorder());
        outer.getVerticalScrollBar().setUnitIncrement(16);
        add(outer, BorderLayout.CENTER);
    }

    private JPanel memberCard(String name, String role, String nim, String photoFile) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_CARD, 1),
                BorderFactory.createEmptyBorder(18, 14, 18, 14)));

        JLabel avatar = new JLabel("", SwingConstants.CENTER);
        avatar.setPreferredSize(new Dimension(88, 88));
        avatar.setMaximumSize(new Dimension(88, 88));
        avatar.setAlignmentX(Component.CENTER_ALIGNMENT);
        avatar.setOpaque(true);
        avatar.setBackground(Theme.PRIMARY_SOFT);
        avatar.setForeground(Theme.PRIMARY);
        avatar.setFont(Theme.font(Font.BOLD, 22));
        avatar.setBorder(BorderFactory.createLineBorder(Theme.BORDER_CARD, 1));

        boolean loadedImg = false;
        if (!photoFile.isEmpty()) {
            File f = findPhotoFile(photoFile);
            if (f != null && f.exists()) {
                ImageIcon raw = new ImageIcon(f.getAbsolutePath());
                Image scaled = raw.getImage().getScaledInstance(88, 88, Image.SCALE_SMOOTH);
                avatar.setIcon(new ImageIcon(scaled));
                loadedImg = true;
            }
        }
        if (!loadedImg) {
            String initials = name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase();
            avatar.setText(initials);
        }

        JLabel lblName = new JLabel("<html><div style='text-align:center;'>" + name + "</div></html>", SwingConstants.CENTER);
        lblName.setFont(Theme.font(Font.BOLD, 14));
        lblName.setForeground(Theme.TEXT_PRIMARY);
        lblName.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblRole = new JLabel("<html><div style='text-align:center;'>" + role + "</div></html>", SwingConstants.CENTER);
        lblRole.setFont(Theme.font(Font.BOLD, 12));
        lblRole.setForeground(Theme.PRIMARY);
        lblRole.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblNim = new JLabel(nim, SwingConstants.CENTER);
        lblNim.setFont(Theme.font(Font.PLAIN, 12));
        lblNim.setForeground(Theme.SECONDARY);
        lblNim.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(avatar);
        card.add(Box.createVerticalStrut(12));
        card.add(lblName);
        card.add(Box.createVerticalStrut(4));
        card.add(lblRole);
        card.add(Box.createVerticalStrut(4));
        card.add(lblNim);
        return card;
    }

    private File findPhotoFile(String filename) {
        File[] candidates = {
            new File("assets/img/foto-kelompok/" + filename),
            new File("../../assets/img/foto-kelompok/" + filename),
            new File("c:/laragon/www/Audit-System/assets/img/foto-kelompok/" + filename)
        };
        for (File f : candidates) {
            if (f.exists()) return f;
        }
        return null;
    }

    @Override
    public void refreshData() {
    }
}
