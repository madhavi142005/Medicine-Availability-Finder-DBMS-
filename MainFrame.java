package medicineavailabilityfinder;

import medicineavailabilityfinder.AdminLogin;
import medicineavailabilityfinder.AdminPanel;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private JTabbedPane tabs;

    public MainFrame() {
        setTitle("💊 MediFind — Medicine Availability Finder");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 680);
        setMinimumSize(new Dimension(900, 580));
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabs.setBackground(new Color(245, 248, 255));

        tabs.addTab("🔍 Search Medicines", new SearchPanel());

        JPanel lockScreen = new JPanel(new GridBagLayout());
        lockScreen.setBackground(new Color(245, 248, 255));
        JLabel msg = new JLabel("<html><center>🔐<br><br>Click this tab to login as Admin</center></html>");
        msg.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        msg.setForeground(new Color(100, 100, 120));
        lockScreen.add(msg);
        tabs.addTab("🔐 Admin Panel", lockScreen);

        tabs.addChangeListener(e -> {
            if (tabs.getSelectedIndex() == 1 && !(tabs.getComponentAt(1) instanceof AdminPanel)) {
                AdminLogin login = new AdminLogin(this);
                login.setVisible(true);
                if (login.isAuthenticated()) {
                    tabs.setComponentAt(1, new AdminPanel());
                } else {
                    tabs.setSelectedIndex(0);
                }
            }
        });

        add(tabs);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}