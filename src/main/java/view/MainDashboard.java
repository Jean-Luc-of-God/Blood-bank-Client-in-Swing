package view;

import controller.AlertController;
import controller.BloodRequestController;
import controller.BloodUnitController;
import controller.DonorController;
import model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class MainDashboard extends JFrame {

    private final Color PRIMARY_RED = new Color(190, 20, 20);
    private final Color BG_COLOR = new Color(245, 248, 250);
    private final User currentUser;

    public MainDashboard(User user) {
        this.currentUser = user;
        setTitle("Blood Bank Management System - Main Menu");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // HEADER
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_RED);
        headerPanel.setPreferredSize(new Dimension(1000, 100));
        headerPanel.setBorder(new EmptyBorder(0, 40, 0, 40));

        JLabel titleLabel = new JLabel("Blood Bank Management System");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setIcon(new MainLogoIcon(50));

        JLabel subtitleLabel = new JLabel("Welcome, " + user.getRole() + ": " + user.getUsername());
        subtitleLabel.setFont(new Font("SansSerif", Font.ITALIC, 14));
        subtitleLabel.setForeground(new Color(255, 255, 255, 200));

        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel);
        textPanel.add(subtitleLabel);

        headerPanel.add(textPanel, BorderLayout.WEST);

        // --- LOGOUT BUTTON (FIXED) ---
        JButton logoutBtn = new JButton(new LogoutIcon(24, Color.WHITE));
        logoutBtn.setToolTipText("Logout");
        logoutBtn.setBackground(new Color(255, 255, 255, 50));
        logoutBtn.setBorderPainted(false);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setContentAreaFilled(false);

        logoutBtn.addActionListener(e -> {
            // 1. CONFIRMATION (Good User Experience)
            int choice = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to logout?",
                    "Logout",
                    JOptionPane.YES_NO_OPTION);

            if (choice == JOptionPane.YES_OPTION) {
                // 2. CLEAR SESSION (Requirement #9 - CRITICAL)
                util.UserSession.clean();

                // 3. Close Dashboard
                this.dispose();

                // 4. Return to Login Page
                new LoginPage().setVisible(true);
            }
        });
        headerPanel.add(logoutBtn, BorderLayout.EAST);
        headerPanel.add(logoutBtn, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);






        // DASHBOARD GRID
        JPanel gridPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        gridPanel.setBackground(BG_COLOR);
        gridPanel.setBorder(new EmptyBorder(40, 40, 40, 40));

        gridPanel.add(createDashboardCard("Donor Management", "Register & Manage Donors", new UserIcon(), e -> openDonorModule()));
        gridPanel.add(createDashboardCard("Blood Stock", "Manage Inventory", new DropIcon(), e -> openStockModule()));
        gridPanel.add(createDashboardCard("Blood Requests", "Process Hospital Requests", new ClipboardIcon(), e -> openRequestModule()));

        if ("Admin".equalsIgnoreCase(user.getRole())) {
            gridPanel.add(createDashboardCard("Expiry Alerts", "View Warnings & Status", new BellIcon(), e -> openAlertModule()));
        } else {
            gridPanel.add(createLockedCard("Expiry Alerts", "Restricted Access", new BellIcon()));
        }

        add(gridPanel, BorderLayout.CENTER);

        JPanel footerPanel = new JPanel();
        footerPanel.setBackground(Color.WHITE);
        footerPanel.add(new JLabel("© 2025 Blood Bank System | Developed by MANISHIMWE Kwizera Jean Luc"));
        add(footerPanel, BorderLayout.SOUTH);
    }

    // --- NAVIGATION (Fixed: Passing correct arguments to Controllers) ---
    private void openDonorModule() {
        this.dispose();
        DonorRegistrationPage view = new DonorRegistrationPage();
        new DonorController(view, currentUser); // Passing both View and User
        view.setVisible(true);
    }
    private void openStockModule() {
        this.dispose();
        BloodStockPage view = new BloodStockPage();
        new BloodUnitController(view, currentUser); // Passing both View and User
        view.setVisible(true);
    }
    private void openRequestModule() {
        this.dispose();
        BloodRequestPage view = new BloodRequestPage();
        new BloodRequestController(view, currentUser); // Passing both View and User
        view.setVisible(true);
    }
    private void openAlertModule() {
        this.dispose();
        AlertsPage view = new AlertsPage();
        new AlertController(view, currentUser); // Passing both View and User
        view.setVisible(true);
    }

    // --- Helper Methods & Icons ---
    private JPanel createDashboardCard(String title, String sub, Icon icon, ActionListener action) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(230,230,230),1), new EmptyBorder(20,20,20,20)));
        JLabel iconLabel = new JLabel(icon); card.add(iconLabel, BorderLayout.WEST);
        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 5)); textPanel.setBackground(Color.WHITE); textPanel.setBorder(new EmptyBorder(0, 20, 0, 0));
        JLabel t = new JLabel(title); t.setFont(new Font("SansSerif", Font.BOLD, 18)); t.setForeground(new Color(50,50,50));
        JLabel s = new JLabel(sub); s.setFont(new Font("SansSerif", Font.PLAIN, 12)); s.setForeground(Color.GRAY);
        textPanel.add(t); textPanel.add(s); card.add(textPanel, BorderLayout.CENTER);
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { action.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, null)); }
            public void mouseEntered(MouseEvent e) { card.setBackground(new Color(250, 240, 240)); card.setBorder(BorderFactory.createLineBorder(PRIMARY_RED, 2)); }
            public void mouseExited(MouseEvent e) { card.setBackground(Color.WHITE); card.setBorder(BorderFactory.createLineBorder(new Color(230,230,230), 1)); }
        });
        return card;
    }
    private JPanel createLockedCard(String title, String sub, Icon icon) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(245,245,245)); card.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        JLabel iconLabel = new JLabel(icon); iconLabel.setEnabled(false); card.add(iconLabel, BorderLayout.WEST);
        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 5)); textPanel.setBackground(new Color(245,245,245)); textPanel.setBorder(new EmptyBorder(0, 20, 0, 0));
        JLabel t = new JLabel(title + " (Locked)"); t.setFont(new Font("SansSerif", Font.BOLD, 18)); t.setForeground(Color.GRAY);
        JLabel s = new JLabel(sub); s.setFont(new Font("SansSerif", Font.ITALIC, 12)); s.setForeground(Color.GRAY);
        textPanel.add(t); textPanel.add(s); card.add(textPanel, BorderLayout.CENTER);
        return card;
    }

    private static class MainLogoIcon implements Icon { int s; public MainLogoIcon(int s) {this.s=s;} public int getIconWidth(){return s;} public int getIconHeight(){return s;} public void paintIcon(Component c,Graphics g,int x,int y){ Graphics2D g2=(Graphics2D)g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON); g2.translate(x,y); g2.setColor(Color.WHITE); g2.setStroke(new BasicStroke(3)); g2.drawOval(5,5,s-10,s-10); g2.fillOval(s/2-8, s/2-6, 16, 16); int[] px={s/2-8,s/2+8,s/2}; int[] py={s/2+2,s/2+2,10}; g2.fillPolygon(px,py,3); g2.dispose(); } }
    private static class UserIcon implements Icon { public int getIconWidth(){return 50;} public int getIconHeight(){return 50;} public void paintIcon(Component c,Graphics g,int x,int y){ Graphics2D g2=(Graphics2D)g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON); g2.translate(x,y); g2.setColor(new Color(190,20,20)); g2.fillOval(15,5,20,20); g2.fillArc(5,28,40,22,0,180); g2.dispose(); } }
    private static class DropIcon implements Icon { public int getIconWidth(){return 50;} public int getIconHeight(){return 50;} public void paintIcon(Component c,Graphics g,int x,int y){ Graphics2D g2=(Graphics2D)g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON); g2.translate(x,y); g2.setColor(new Color(190,20,20)); g2.fillOval(12,22,26,26); int[] px={12,38,25}; int[] py={34,34,8}; g2.fillPolygon(px,py,3); g2.dispose(); } }
    private static class ClipboardIcon implements Icon { public int getIconWidth(){return 50;} public int getIconHeight(){return 50;} public void paintIcon(Component c,Graphics g,int x,int y){ Graphics2D g2=(Graphics2D)g.create(); g2.translate(x,y); g2.setColor(new Color(190,20,20)); g2.setStroke(new BasicStroke(3)); g2.drawRect(10,12,30,30); g2.fillRect(18,5,14,10); g2.dispose(); } }
    private static class BellIcon implements Icon { public int getIconWidth(){return 50;} public int getIconHeight(){return 50;} public void paintIcon(Component c,Graphics g,int x,int y){ Graphics2D g2=(Graphics2D)g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON); g2.translate(x,y); g2.setColor(new Color(190,20,20)); g2.fillArc(10,10,30,30,0,180); g2.fillRect(10,25,30,10); g2.fillOval(22,38,6,6); g2.dispose(); } }
    private static class LogoutIcon implements Icon {
        int s; Color c; public LogoutIcon(int s, Color c) {this.s=s; this.c=c;} public int getIconWidth(){return s;} public int getIconHeight(){return s;}
        public void paintIcon(Component cp,Graphics g,int x,int y){
            Graphics2D g2=(Graphics2D)g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g2.translate(x,y); g2.setColor(c); g2.setStroke(new BasicStroke(2));
            g2.drawArc(1, 1, s-2, s-2, 60, 240); // Circle arc
            g2.drawLine(s/2, 0, s/2, s/2); // Vertical line
            g2.dispose();
        }
    }

}