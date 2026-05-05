package view;

import model.Alert;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AlertsPage extends JFrame {

    private final Color PRIMARY_RED = new Color(190, 20, 20);
    private final Color DARK_GREY = new Color(50, 50, 50);
    private final Color LIGHT_BG = new Color(245, 248, 250);
    private JButton refreshButton, deleteButton, backButton, exportButton, printButton;
    private JTable alertsTable;
    private DefaultTableModel tableModel;

    public AlertsPage() {
        setTitle("System Alerts");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Full Screen
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY_RED);
        header.setPreferredSize(new Dimension(1000, 80));
        header.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        backButton = new JButton(" DASHBOARD");
        backButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        backButton.setForeground(PRIMARY_RED);
        backButton.setBackground(Color.WHITE);
        backButton.setFocusPainted(false);
        // backButton.setIcon(new BackIcon(14, PRIMARY_RED));
        backButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        JPanel btnWrapper = new JPanel(new GridBagLayout()); btnWrapper.setOpaque(false); btnWrapper.add(backButton);
        header.add(btnWrapper, BorderLayout.WEST);

        JLabel title = new JLabel("Expiry Alerts", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.CENTER);
        header.add(new JPanel(){{setOpaque(false);setPreferredSize(new Dimension(135,10));}}, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(250, 700));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        sidebar.setBackground(Color.WHITE);

        refreshButton = createBigButton("SCAN FOR ALERTS", new Color(46, 139, 87));
        sidebar.add(refreshButton);
        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));
        deleteButton = createBigButton("DISCARD UNIT", DARK_GREY);
        sidebar.add(deleteButton);
        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));

        printButton = createBigButton("PRINT ALERTS", Color.BLACK);
        sidebar.add(printButton);
        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));

        exportButton = createBigButton("EXPORT ALERTS", new Color(0, 102, 204));
        sidebar.add(exportButton);

        add(sidebar, BorderLayout.WEST);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(LIGHT_BG);
        JPanel heroPanel = new JPanel(); heroPanel.setBackground(LIGHT_BG); heroPanel.setPreferredSize(new Dimension(100,20));
        mainPanel.add(heroPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"ID", "Blood Unit", "Blood Type", "Alert Type", "Date", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        alertsTable = new JTable(tableModel);
        alertsTable.setRowHeight(30);
        alertsTable.getTableHeader().setBackground(DARK_GREY);
        alertsTable.getTableHeader().setForeground(Color.WHITE);
        alertsTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean isSel, boolean hasFoc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, isSel, hasFoc, r, c);
                String type = (String) t.getModel().getValueAt(r, 3);
                if (!isSel) {
                    if ("Expired".equals(type)) comp.setBackground(new Color(255, 200, 200));
                    else if ("Near Expiry".equals(type)) comp.setBackground(new Color(255, 255, 200));
                    else comp.setBackground(Color.WHITE);
                }
                return comp;
            }
        });
        mainPanel.add(new JScrollPane(alertsTable), BorderLayout.CENTER);
        add(mainPanel, BorderLayout.CENTER);
    }

    // --- SECURITY METHOD ---
    public void enableNurseMode() {
        deleteButton.setVisible(false);
        refreshButton.setText("REFRESH VIEW");
        exportButton.setEnabled(false);
        exportButton.setToolTipText("Admin Access Only");

        // NEW: Lock Print as well
        printButton.setEnabled(false);
        printButton.setToolTipText("Admin Access Only");
    }

    public JButton getRefreshButton() { return refreshButton; }
    public JButton getDeleteButton() { return deleteButton; }
    public JButton getExportButton() { return exportButton; }
    public JButton getPrintButton() { return printButton; }
    public JButton getBackButton() { return backButton; }
    public JTable getAlertsTable() { return alertsTable; }
    public void showMessage(String m) { JOptionPane.showMessageDialog(this, m); }
    public void refreshTable(List<Alert> list) {
        tableModel.setRowCount(0);
        for(Alert a:list) {
            tableModel.addRow(new Object[]{
                    a.getAlertId(), a.getBloodId(), a.getBloodTypeDetails(), a.getAlertType(), a.getDateGenerated(), a.getStatus()
            });
        }
    }
    private JButton createBigButton(String t, Color bg) { JButton b=new JButton(t); b.setFont(new Font("SansSerif",Font.BOLD,12)); b.setBackground(bg); b.setForeground(Color.WHITE); b.setMaximumSize(new Dimension(Integer.MAX_VALUE,45)); b.setAlignmentX(Component.CENTER_ALIGNMENT); return b; }
}