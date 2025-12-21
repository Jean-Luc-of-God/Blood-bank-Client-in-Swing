package view;

import javax.swing.*;
import java.awt.*;

public class LoginPage extends JFrame {

    private final Color PRIMARY_RED = new Color(190, 20, 20);
    private final Color DARK_RED = new Color(139, 0, 0);
    private final Color TEXT_GRAY = new Color(100, 100, 100);

    private final Font HEADER_FONT = new Font("SansSerif", Font.BOLD, 28);
    private final Font LABEL_FONT = new Font("SansSerif", Font.BOLD, 12);

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleComboBox;
    private JButton actionButton;
    private JButton toggleButton;
    private JLabel titleLabel;

    private boolean isLoginMode = true;

    public LoginPage() {
        setTitle("Blood Bank System - Secure Access");
        setSize(1000, 700);
        setMinimumSize(new Dimension(900, 650));
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        setLayout(new GridLayout(1,2));
        addBrandPanel();
        addFormPanel();
    }

    private void addBrandPanel() {
        JPanel brandPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gp = new GradientPaint(0,0,PRIMARY_RED,getWidth(),getHeight(),DARK_RED);
                g2.setPaint(gp);
                g2.fillRect(0,0,getWidth(),getHeight());
            }
        };
        add(brandPanel);
    }

    private void addFormPanel() {
        JPanel formPanel = new JPanel();
        formPanel.setBackground(Color.WHITE);
        formPanel.setLayout(new GridBagLayout());

        JPanel contentBox = new JPanel();
        contentBox.setLayout(new BoxLayout(contentBox, BoxLayout.Y_AXIS));
        contentBox.setBackground(Color.WHITE);
        contentBox.setPreferredSize(new Dimension(400,550));

        titleLabel = new JLabel("Welcome Back");
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(PRIMARY_RED);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentBox.add(titleLabel);

        contentBox.add(createLabel("Username"));
        usernameField = createField();
        contentBox.add(usernameField);
        contentBox.add(Box.createRigidArea(new Dimension(0,20)));

        contentBox.add(createLabel("Password"));
        passwordField = new JPasswordField();
        styleField(passwordField);
        contentBox.add(passwordField);
        contentBox.add(Box.createRigidArea(new Dimension(0,20)));

        contentBox.add(createLabel("Role"));
        roleComboBox = new JComboBox<>(new String[]{"Admin","Nurse"});
        roleComboBox.setFont(new Font("SansSerif",Font.PLAIN,14));
        roleComboBox.setBackground(Color.WHITE);
        roleComboBox.setMaximumSize(new Dimension(Integer.MAX_VALUE,40));
        roleComboBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentBox.add(roleComboBox);

        contentBox.add(Box.createRigidArea(new Dimension(0,40)));

        actionButton = new JButton("LOGIN");
        stylePrimaryButton(actionButton);
        contentBox.add(actionButton);
        contentBox.add(Box.createRigidArea(new Dimension(0,15)));

        toggleButton = new JButton("CREATE AN ACCOUNT");
        styleSecondaryButton(toggleButton);
        toggleButton.addActionListener(e -> toggleMode());
        contentBox.add(toggleButton);

        formPanel.add(contentBox);
        add(formPanel);
    }

    private void toggleMode() {
        isLoginMode = !isLoginMode;
        if (isLoginMode) {
            titleLabel.setText("Welcome Back");
            actionButton.setText("LOGIN");
            toggleButton.setText("CREATE AN ACCOUNT");
        } else {
            titleLabel.setText("Create Account");
            actionButton.setText("REGISTER");
            toggleButton.setText("BACK TO LOGIN");
        }
    }

    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(LABEL_FONT);
        l.setForeground(TEXT_GRAY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JTextField createField() {
        JTextField t = new JTextField();
        styleField(t);
        return t;
    }

    private void styleField(JTextField t) {
        t.setFont(new Font("SansSerif",Font.PLAIN,14));
        t.setMaximumSize(new Dimension(Integer.MAX_VALUE,40));
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        t.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0,0,2,0,new Color(200,200,200)),
                BorderFactory.createEmptyBorder(5,5,5,5)
        ));
    }

    private void stylePrimaryButton(JButton b) {
        b.setFont(new Font("SansSerif",Font.BOLD,14));
        b.setBackground(PRIMARY_RED);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE,45));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void styleSecondaryButton(JButton b) {
        b.setFont(new Font("SansSerif",Font.BOLD,12));
        b.setBackground(Color.WHITE);
        b.setForeground(PRIMARY_RED);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_RED,2),
                BorderFactory.createEmptyBorder(10,10,10,10)
        ));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE,45));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    public String getUsername() { return usernameField.getText(); }
    public String getPassword() { return new String(passwordField.getPassword()); }
    public String getSelectedRole() { return (String) roleComboBox.getSelectedItem(); }
    public boolean isLoginMode() { return isLoginMode; }
    public JButton getActionButton() { return actionButton; }
    public void showMessage(String msg) { JOptionPane.showMessageDialog(this,msg); }
    public void clearFields() { usernameField.setText(""); passwordField.setText(""); }
}

