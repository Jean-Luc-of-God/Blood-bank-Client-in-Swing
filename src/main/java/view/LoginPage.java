package view;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.GeneralPath;

public class LoginPage extends JFrame {

    // Colors
    private final Color PRIMARY_RED = new Color(190, 20, 20);
    private final Color DARK_RED = new Color(139, 0, 0);
    private final Color TEXT_GRAY = new Color(100, 100, 100);
    private final Font HEADER_FONT = new Font("SansSerif", Font.BOLD, 28);
    private final Font LABEL_FONT = new Font("SansSerif", Font.BOLD, 12);

    // Components
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField emailField; // New Field for Registration
    private JLabel emailLabel;     // Label for the email field
    private JComboBox<String> roleComboBox;
    private JButton actionButton;
    private JButton toggleButton;
    private JLabel titleLabel;

    // State
    private boolean isLoginMode = true;

    public LoginPage() {
        setTitle("Blood Bank System - Secure Access");
        setSize(1000, 700);
        setMinimumSize(new Dimension(900, 650));
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        setLayout(new GridLayout(1, 2)); // Split Screen

        // --- LEFT SIDE: Brand Panel (Restored) ---
        addBrandPanel();

        // --- RIGHT SIDE: Form Panel ---
        addFormPanel();

        // --- ACTION LISTENER (The Brains) ---
        setupActionListener();
    }

    private void addBrandPanel() {
        JPanel brandPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // 1. Gradient Background
                GradientPaint gp = new GradientPaint(0, 0, PRIMARY_RED, getWidth(), getHeight(), DARK_RED);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // 2. Decorative Circles
                g2.setColor(new Color(255, 255, 255, 50));
                g2.fillOval(-50, -50, 300, 300);
                g2.fillOval(getWidth() - 200, getHeight() - 200, 400, 400);

                // 3. Draw Blood Drop (Centered)
                int cx = getWidth() / 2;
                int cy = getHeight() / 2 - 20;
                g2.setColor(Color.WHITE);

                GeneralPath drop = new GeneralPath();
                drop.moveTo(cx, cy - 50);
                drop.curveTo(cx + 50, cy, cx + 50, cy + 70, cx, cy + 70);
                drop.curveTo(cx - 50, cy + 70, cx - 50, cy, cx, cy - 50);
                drop.closePath();
                g2.fill(drop);

                // 4. Branding Text
                g2.setFont(new Font("SansSerif", Font.BOLD, 32));
                String s1 = "BLOOD BANK";
                String s2 = "MANAGEMENT";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(s1, cx - fm.stringWidth(s1) / 2, cy + 120);
                g2.drawString(s2, cx - fm.stringWidth(s2) / 2, cy + 160);

                g2.setFont(new Font("SansSerif", Font.PLAIN, 16));
                String s3 = "Save Lives. Manage Stock.";
                fm = g2.getFontMetrics();
                g2.drawString(s3, cx - fm.stringWidth(s3) / 2, cy + 200);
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
        contentBox.setPreferredSize(new Dimension(400, 600)); // Slightly taller for Email field

        // Title
        titleLabel = new JLabel("Welcome Back");
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(PRIMARY_RED);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentBox.add(titleLabel);
        contentBox.add(Box.createRigidArea(new Dimension(0, 30)));

        // Inputs
        contentBox.add(createLabel("Username"));
        usernameField = createField();
        contentBox.add(usernameField);
        contentBox.add(Box.createRigidArea(new Dimension(0, 15)));

        // Email Field (Hidden by default)
        emailLabel = createLabel("Email Address (For OTP)");
        emailLabel.setVisible(false);
        contentBox.add(emailLabel);

        emailField = createField();
        emailField.setVisible(false);
        contentBox.add(emailField);
        // Add a rigid area that we can toggle visibility? No, just keep it simple.

        contentBox.add(createLabel("Password"));
        passwordField = new JPasswordField();
        styleField(passwordField);
        contentBox.add(passwordField);
        contentBox.add(Box.createRigidArea(new Dimension(0, 15)));

        contentBox.add(createLabel("Role"));
        roleComboBox = new JComboBox<>(new String[]{"Admin", "Nurse"});
        roleComboBox.setFont(new Font("SansSerif", Font.PLAIN, 14));
        roleComboBox.setBackground(Color.WHITE);
        roleComboBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        roleComboBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentBox.add(roleComboBox);

        contentBox.add(Box.createRigidArea(new Dimension(0, 30)));

        // Buttons
        actionButton = new JButton("LOGIN");
        stylePrimaryButton(actionButton);
        contentBox.add(actionButton);
        contentBox.add(Box.createRigidArea(new Dimension(0, 15)));

        toggleButton = new JButton("CREATE AN ACCOUNT");
        styleSecondaryButton(toggleButton);
        toggleButton.addActionListener(e -> toggleMode());
        contentBox.add(toggleButton);

        formPanel.add(contentBox);
        add(formPanel);
    }

    private void setupActionListener() {
        actionButton.addActionListener(e -> {
            String user = getUsername().trim();
            String pass = getPassword();
            String role = getSelectedRole();
            String email = emailField.getText().trim(); // Get Email

            try {
                java.rmi.registry.Registry registry = java.rmi.registry.LocateRegistry.getRegistry("localhost", 3000);
                service.BloodBankService stub = (service.BloodBankService) registry.lookup("BloodBankService");

                if (isLoginMode()) {
                    // --- LOGIN LOGIC ---
                    model.User loggedUser = stub.login(user, pass, role);

                    if (loggedUser == null) {
                        showMessage("Invalid Username, Password, or Role.");
                        return;
                    }

                    // Attempt to clear old messages from queue (Best Effort)
                    try { new messaging.OTPReceiver().fetchOTP(user); } catch (Exception ignored) {}

                    // Prompt for OTP
                    String enteredOtp = JOptionPane.showInputDialog(this,
                            "An OTP has been sent to your Email/ActiveMQ.\nPlease enter it below:",
                            "Two-Factor Authentication",
                            JOptionPane.WARNING_MESSAGE);

                    // Verify with Server (Secure Check)
                    boolean isValid = stub.verifyOTP(user, enteredOtp);

                    if (isValid) {
                        util.UserSession.setInstance(loggedUser);
                        showMessage("Login Successful!");
                        new MainDashboard(loggedUser).setVisible(true);
                        this.dispose();
                    } else {
                        showMessage("Invalid OTP. Access Denied.");
                    }

                } else {
                    // --- REGISTER LOGIC ---
                    if (email.isEmpty()) {
                        showMessage("Please enter a valid email address for OTPs.");
                        return;
                    }

                    model.User newUser = new model.User(user, pass, role);
                    newUser.setEmail(email); // Save the email!

                    if (stub.registerUser(newUser)) {
                        showMessage("Registration Successful! Please Login.");
                        toggleMode();
                    } else {
                        showMessage("Registration Failed (Username might exist).");
                    }
                }
            } catch (Exception ex) {
                showMessage("System Error: " + ex.getMessage());
                ex.printStackTrace();
            }
        });
    }

    private void toggleMode() {
        isLoginMode = !isLoginMode;
        if (isLoginMode) {
            titleLabel.setText("Welcome Back");
            actionButton.setText("LOGIN");
            toggleButton.setText("CREATE AN ACCOUNT");

            // Hide Email
            emailLabel.setVisible(false);
            emailField.setVisible(false);
        } else {
            titleLabel.setText("Create Account");
            actionButton.setText("REGISTER");
            toggleButton.setText("BACK TO LOGIN");

            // Show Email
            emailLabel.setVisible(true);
            emailField.setVisible(true);
        }
        revalidate(); // Refresh layout
        repaint();
    }

    // --- STYLING HELPERS ---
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
        t.setFont(new Font("SansSerif", Font.PLAIN, 14));
        t.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        t.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
    }

    private void stylePrimaryButton(JButton b) {
        b.setFont(new Font("SansSerif", Font.BOLD, 14));
        b.setBackground(PRIMARY_RED);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void styleSecondaryButton(JButton b) {
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setBackground(Color.WHITE);
        b.setForeground(PRIMARY_RED);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_RED, 2),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    public String getUsername() { return usernameField.getText(); }
    public String getPassword() { return new String(passwordField.getPassword()); }
    public String getSelectedRole() { return (String) roleComboBox.getSelectedItem(); }
    public boolean isLoginMode() { return isLoginMode; }
    public void showMessage(String msg) { JOptionPane.showMessageDialog(this, msg); }
}
