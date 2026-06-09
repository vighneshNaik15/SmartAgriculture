import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class RegisterUI extends JFrame {

    private JTextField txtFullName, txtUsername, txtPhone;
    private JPasswordField txtPassword, txtConfirm;
    private JComboBox<String> cmbRole;

    public RegisterUI() {
        setTitle("Krishi Mitra - Register");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Left green panel
        JPanel leftPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(new Color(22, 101, 52));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 20));
                g2.fillOval(-60, -60, 250, 250);
                g2.fillOval(getWidth() - 100, getHeight() - 100, 200, 200);
            }
        };
        leftPanel.setPreferredSize(new Dimension(320, 600));
        leftPanel.setLayout(new GridBagLayout());

        JPanel heroContent = new JPanel();
        heroContent.setOpaque(false);
        heroContent.setLayout(new BoxLayout(heroContent, BoxLayout.Y_AXIS));
        heroContent.setBorder(BorderFactory.createEmptyBorder(0, 35, 0, 35));

        JLabel lblLogo = new JLabel("🌱");
        lblLogo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52));
        lblLogo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTitle = new JLabel("Join Krishi Mitra");
        lblTitle.setFont(AppSettings.getFont(Font.BOLD, 26));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDesc = new JLabel("<html>Create your account and start<br>managing your farm smarter<br>with AI-powered tools.</html>");
        lblDesc.setFont(AppSettings.getFont(Font.PLAIN, 13));
        lblDesc.setForeground(new Color(187, 247, 208));
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        heroContent.add(lblLogo);
        heroContent.add(Box.createVerticalStrut(12));
        heroContent.add(lblTitle);
        heroContent.add(Box.createVerticalStrut(14));
        heroContent.add(lblDesc);
        leftPanel.add(heroContent);

        // Right form panel
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(Color.WHITE);

        JPanel formBox = new JPanel(new GridBagLayout());
        formBox.setOpaque(false);
        formBox.setBorder(BorderFactory.createEmptyBorder(0, 40, 0, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 0, 4, 0);
        gbc.gridx = 0; gbc.gridwidth = 2;

        JLabel lblHead = new JLabel("Create Account");
        lblHead.setFont(AppSettings.getFont(Font.BOLD, 24));
        lblHead.setForeground(new Color(17, 24, 39));
        gbc.gridy = 0; formBox.add(lblHead, gbc);

        JLabel lblSub = new JLabel("Fill in your details to get started");
        lblSub.setFont(AppSettings.getFont(Font.PLAIN, 13));
        lblSub.setForeground(new Color(107, 114, 128));
        gbc.gridy = 1; gbc.insets = new Insets(2, 0, 14, 0);
        formBox.add(lblSub, gbc);

        gbc.insets = new Insets(4, 0, 4, 0);
        gbc.gridwidth = 1;

        // Row 1: Full Name + Username
        gbc.gridy = 2; gbc.gridx = 0; gbc.weightx = 0.5; gbc.insets = new Insets(4, 0, 2, 8);
        formBox.add(makeLabel("Full Name"), gbc);
        gbc.gridx = 1; gbc.insets = new Insets(4, 8, 2, 0);
        formBox.add(makeLabel("Username"), gbc);

        gbc.gridy = 3; gbc.gridx = 0; gbc.insets = new Insets(0, 0, 8, 8);
        txtFullName = makeField(); formBox.add(txtFullName, gbc);
        gbc.gridx = 1; gbc.insets = new Insets(0, 8, 8, 0);
        txtUsername = makeField(); formBox.add(txtUsername, gbc);

        // Row 2: Phone + Role
        gbc.gridy = 4; gbc.gridx = 0; gbc.insets = new Insets(4, 0, 2, 8);
        formBox.add(makeLabel("Phone"), gbc);
        gbc.gridx = 1; gbc.insets = new Insets(4, 8, 2, 0);
        formBox.add(makeLabel("Role"), gbc);

        gbc.gridy = 5; gbc.gridx = 0; gbc.insets = new Insets(0, 0, 8, 8);
        txtPhone = makeField(); formBox.add(txtPhone, gbc);
        gbc.gridx = 1; gbc.insets = new Insets(0, 8, 8, 0);
        cmbRole = new JComboBox<>(new String[]{"farmer", "admin"});
        cmbRole.setFont(AppSettings.getFont(Font.PLAIN, 13));
        cmbRole.setPreferredSize(new Dimension(200, 40));
        cmbRole.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219)));
        formBox.add(cmbRole, gbc);

        // Row 3: Password + Confirm
        gbc.gridy = 6; gbc.gridx = 0; gbc.insets = new Insets(4, 0, 2, 8);
        formBox.add(makeLabel("Password"), gbc);
        gbc.gridx = 1; gbc.insets = new Insets(4, 8, 2, 0);
        formBox.add(makeLabel("Confirm Password"), gbc);

        gbc.gridy = 7; gbc.gridx = 0; gbc.insets = new Insets(0, 0, 16, 8);
        txtPassword = new JPasswordField(); styleField(txtPassword); formBox.add(txtPassword, gbc);
        gbc.gridx = 1; gbc.insets = new Insets(0, 8, 16, 0);
        txtConfirm = new JPasswordField(); styleField(txtConfirm); formBox.add(txtConfirm, gbc);

        // Buttons
        gbc.gridy = 8; gbc.gridx = 0; gbc.gridwidth = 2; gbc.insets = new Insets(0, 0, 8, 0);
        JButton btnReg = new JButton("Create Account");
        btnReg.setFont(AppSettings.getFont(Font.BOLD, 14));
        btnReg.setBackground(new Color(22, 101, 52));
        btnReg.setForeground(Color.WHITE);
        btnReg.setFocusPainted(false);
        btnReg.setBorderPainted(false);
        btnReg.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnReg.setPreferredSize(new Dimension(400, 42));
        formBox.add(btnReg, gbc);

        gbc.gridy = 9;
        JPanel backRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        backRow.setOpaque(false);
        JLabel lblHave = new JLabel("Already have an account? ");
        lblHave.setFont(AppSettings.getFont(Font.PLAIN, 13));
        lblHave.setForeground(new Color(107, 114, 128));
        JButton btnBack = new JButton("Sign in");
        btnBack.setFont(AppSettings.getFont(Font.BOLD, 13));
        btnBack.setForeground(new Color(22, 101, 52));
        btnBack.setBackground(null); btnBack.setBorderPainted(false); btnBack.setContentAreaFilled(false);
        btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backRow.add(lblHave); backRow.add(btnBack);
        formBox.add(backRow, gbc);

        rightPanel.add(formBox);
        add(leftPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);

        btnReg.addActionListener(e -> register());
        btnBack.addActionListener(e -> { new LoginUI().setVisible(true); dispose(); });
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(AppSettings.getFont(Font.BOLD, 12));
        l.setForeground(new Color(55, 65, 81));
        return l;
    }

    private JTextField makeField() {
        JTextField tf = new JTextField();
        styleField(tf);
        return tf;
    }

    private void styleField(JTextField tf) {
        tf.setFont(AppSettings.getFont(Font.PLAIN, 13));
        tf.setPreferredSize(new Dimension(200, 40));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(209, 213, 219)),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        tf.setBackground(new Color(249, 250, 251));
    }

    private void register() {
        String fullName = txtFullName.getText().trim();
        String username = txtUsername.getText().trim();
        String phone = txtPhone.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String confirm = new String(txtConfirm.getPassword()).trim();
        String role = cmbRole.getSelectedItem().toString();

        if (fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Full Name, Username and Password are required.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!password.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO users (username, password, role, full_name, phone) VALUES (?,?,?,?,?)");
            ps.setString(1, username); ps.setString(2, password); ps.setString(3, role);
            ps.setString(4, fullName); ps.setString(5, phone);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Account created! Please sign in.", "Success", JOptionPane.INFORMATION_MESSAGE);
            new LoginUI().setVisible(true);
            dispose();
        } catch (SQLIntegrityConstraintViolationException e) {
            JOptionPane.showMessageDialog(this, "Username already exists.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

