import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.sql.*;

public class LoginUI extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private BufferedImage farmerImage;

    public LoginUI() {
        setTitle("AgriSmart - Smart Agriculture Management");
        setSize(1100, 660);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setBackground(Color.WHITE);
        loadImages();
        initComponents();
    }

    private void loadImages() {
        String[] attempts = {
            "src/images/farmer.jpg.png", "SmartAgriculture/src/images/farmer.jpg.png",
            "src/images/farmer.jpg",     "SmartAgriculture/src/images/farmer.jpg",
            "../src/images/farmer.jpg"
        };
        for (String path : attempts) {
            try {
                File f = new File(path);
                if (f.exists()) {
                    farmerImage = ImageIO.read(f);
                    System.out.println("Login image loaded: " + f.getAbsolutePath());
                    return;
                }
            } catch (Exception ignored) {}
        }
        System.err.println("farmer image not found. Working dir: " + new File("").getAbsolutePath());
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // ── Navbar ───────────────────────────────────────────────
        JPanel navbar = new JPanel(new BorderLayout());
        navbar.setBackground(Color.WHITE);
        navbar.setPreferredSize(new Dimension(1100, 58));
        navbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(229, 231, 235)),
                BorderFactory.createEmptyBorder(0, 28, 0, 28)));

        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 14));
        logoPanel.setOpaque(false);
        JLabel lblLeaf = new JLabel("🌿");
        lblLeaf.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        JLabel lblBrand = new JLabel("AgriSmart");
        lblBrand.setFont(AppSettings.getFont(Font.BOLD, 18));
        lblBrand.setForeground(new Color(22, 101, 52));
        logoPanel.add(lblLeaf); logoPanel.add(lblBrand);

        JPanel navLinks = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 18));
        navLinks.setOpaque(false);
        for (String link : new String[]{"Home", "Features", "Crop Recommendation", "Market Prices", "Weather", "About Us"}) {
            JLabel lbl = new JLabel(link);
            lbl.setFont(AppSettings.getFont(Font.PLAIN, 13));
            lbl.setForeground(new Color(55, 65, 81));
            lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            navLinks.add(lbl);
        }

        JPanel rightNav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 14));
        rightNav.setOpaque(false);
        JButton btnGetStarted = new JButton("Get Started →");
        btnGetStarted.setFont(AppSettings.getFont(Font.BOLD, 13));
        btnGetStarted.setBackground(new Color(22, 101, 52));
        btnGetStarted.setForeground(Color.WHITE);
        btnGetStarted.setFocusPainted(false); btnGetStarted.setBorderPainted(false);
        btnGetStarted.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGetStarted.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        rightNav.add(btnGetStarted);

        navbar.add(logoPanel, BorderLayout.WEST);
        navbar.add(navLinks, BorderLayout.CENTER);
        navbar.add(rightNav, BorderLayout.EAST);

        // ── Body: Left hero image + Right form ───────────────────
        JPanel body = new JPanel(new GridLayout(1, 2, 0, 0));
        body.setBackground(Color.WHITE);

        // Left - farmer image with overlay text
        JPanel heroPanel = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

                if (farmerImage != null) {
                    // Draw image scaled to fill
                    g2.drawImage(farmerImage, 0, 0, getWidth(), getHeight(), null);
                    // Dark green overlay for text readability
                    g2.setColor(new Color(0, 0, 0, 120));
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    // Green gradient at bottom
                    GradientPaint gp = new GradientPaint(0, getHeight() / 2f, new Color(0, 0, 0, 0),
                            0, getHeight(), new Color(22, 101, 52, 200));
                    g2.setPaint(gp);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                } else {
                    // Fallback gradient
                    GradientPaint gp = new GradientPaint(0, 0, new Color(22, 101, 52),
                            0, getHeight(), new Color(15, 70, 36));
                    g2.setPaint(gp); g2.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        heroPanel.setLayout(new BoxLayout(heroPanel, BoxLayout.Y_AXIS));
        heroPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        // Overlay content at bottom of image
        JPanel overlayContent = new JPanel();
        overlayContent.setOpaque(false);
        overlayContent.setLayout(new BoxLayout(overlayContent, BoxLayout.Y_AXIS));
        overlayContent.setBorder(BorderFactory.createEmptyBorder(0, 40, 50, 40));

        JLabel lblBadge = new JLabel("🌱  AI POWERED AGRICULTURE");
        lblBadge.setFont(AppSettings.getFont(Font.BOLD, 11));
        lblBadge.setForeground(new Color(134, 239, 172));
        lblBadge.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblH1 = new JLabel("Smart Agriculture");
        lblH1.setFont(AppSettings.getFont(Font.BOLD, 34));
        lblH1.setForeground(Color.WHITE);
        lblH1.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblH2 = new JLabel("for a Better Tomorrow");
        lblH2.setFont(AppSettings.getFont(Font.BOLD, 34));
        lblH2.setForeground(new Color(134, 239, 172));
        lblH2.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDesc = new JLabel("<html><div style='width:340px; color:white'>AI-driven insights to help farmers increase productivity, reduce risks, and build a sustainable future.</div></html>");
        lblDesc.setFont(AppSettings.getFont(Font.PLAIN, 14));
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Mini stats row
        JPanel miniStats = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        miniStats.setOpaque(false);
        miniStats.setAlignmentX(Component.LEFT_ALIGNMENT);
        miniStats.add(makeMiniStat("500K+", "Farmers"));
        miniStats.add(makeMiniStat("150+", "Crops"));
        miniStats.add(makeMiniStat("30%", "Yield Boost"));

        overlayContent.add(Box.createVerticalGlue());
        overlayContent.add(lblBadge);
        overlayContent.add(Box.createVerticalStrut(12));
        overlayContent.add(lblH1); overlayContent.add(lblH2);
        overlayContent.add(Box.createVerticalStrut(12));
        overlayContent.add(lblDesc);
        overlayContent.add(Box.createVerticalStrut(20));
        overlayContent.add(miniStats);

        heroPanel.add(Box.createVerticalGlue());
        heroPanel.add(overlayContent);

        // Right - login form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);

        JPanel formBox = new JPanel();
        formBox.setOpaque(false);
        formBox.setLayout(new BoxLayout(formBox, BoxLayout.Y_AXIS));
        formBox.setBorder(BorderFactory.createEmptyBorder(0, 55, 0, 55));

        JLabel lblWelcome = new JLabel("Welcome Back 👋");
        lblWelcome.setFont(AppSettings.getFont(Font.BOLD, 26));
        lblWelcome.setForeground(new Color(17, 24, 39));
        lblWelcome.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel("Sign in to manage your farm");
        lblSub.setFont(AppSettings.getFont(Font.PLAIN, 14));
        lblSub.setForeground(new Color(107, 114, 128));
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        formBox.add(lblWelcome);
        formBox.add(Box.createVerticalStrut(4));
        formBox.add(lblSub);
        formBox.add(Box.createVerticalStrut(28));

        formBox.add(makeLabel("Username"));
        formBox.add(Box.createVerticalStrut(6));
        txtUsername = makeField();
        formBox.add(txtUsername);
        formBox.add(Box.createVerticalStrut(16));

        formBox.add(makeLabel("Password"));
        formBox.add(Box.createVerticalStrut(6));
        txtPassword = new JPasswordField();
        styleField(txtPassword);
        formBox.add(txtPassword);
        formBox.add(Box.createVerticalStrut(24));

        JButton btnLogin = new JButton("Sign In →");
        btnLogin.setFont(AppSettings.getFont(Font.BOLD, 15));
        btnLogin.setBackground(new Color(22, 101, 52));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false); btnLogin.setBorderPainted(false);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.setMaximumSize(new Dimension(360, 46));
        btnLogin.setPreferredSize(new Dimension(360, 46));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        formBox.add(btnLogin);
        formBox.add(Box.createVerticalStrut(16));

        JButton btnReg = new JButton("Register here");
        btnReg.setFont(AppSettings.getFont(Font.BOLD, 13));
        btnReg.setForeground(new Color(22, 101, 52));
        btnReg.setBackground(null); btnReg.setBorderPainted(false); btnReg.setContentAreaFilled(false);
        btnReg.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnReg.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnReg.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        btnReg.setMargin(new Insets(0, 0, 0, 0));

        JLabel lblNo = new JLabel("Don't have an account?");
        lblNo.setFont(AppSettings.getFont(Font.PLAIN, 13));
        lblNo.setForeground(new Color(107, 114, 128));
        lblNo.setAlignmentX(Component.LEFT_ALIGNMENT);

        formBox.add(btnReg);
        formBox.add(Box.createVerticalStrut(6));
        formBox.add(lblNo);

        formBox.add(Box.createVerticalStrut(20));
        JPanel hintBox = new JPanel(new BorderLayout());
        hintBox.setBackground(new Color(240, 253, 244));
        hintBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(134, 239, 172)),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        hintBox.setMaximumSize(new Dimension(360, 55));
        hintBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblHint = new JLabel("<html><b>Default Admin:</b> username: <b>admin</b> | password: <b>admin123</b></html>");
        lblHint.setFont(AppSettings.getFont(Font.PLAIN, 12));
        lblHint.setForeground(new Color(22, 101, 52));
        hintBox.add(lblHint);
        formBox.add(hintBox);

        formPanel.add(formBox);

        body.add(heroPanel);
        body.add(formPanel);

        add(navbar, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);

        btnLogin.addActionListener(e -> login());
        btnReg.addActionListener(e -> { new RegisterUI().setVisible(true); dispose(); });
        txtPassword.addActionListener(e -> login());
    }

    private JPanel makeMiniStat(String value, String label) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(255, 255, 255, 40));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 255, 255, 80)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        JLabel v = new JLabel(value);
        v.setFont(AppSettings.getFont(Font.BOLD, 18));
        v.setForeground(Color.WHITE);
        JLabel l = new JLabel(label);
        l.setFont(AppSettings.getFont(Font.PLAIN, 11));
        l.setForeground(new Color(187, 247, 208));
        JPanel t = new JPanel(new GridLayout(2, 1)); t.setOpaque(false);
        t.add(v); t.add(l);
        p.add(t);
        return p;
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(AppSettings.getFont(Font.BOLD, 13));
        l.setForeground(new Color(55, 65, 81));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JTextField makeField() {
        JTextField tf = new JTextField();
        styleField(tf);
        return tf;
    }

    private void styleField(JTextField tf) {
        tf.setFont(AppSettings.getFont(Font.PLAIN, 14));
        tf.setPreferredSize(new Dimension(360, 44));
        tf.setMaximumSize(new Dimension(360, 44));
        tf.setAlignmentX(Component.LEFT_ALIGNMENT);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(209, 213, 219)),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)));
        tf.setBackground(new Color(249, 250, 251));
    }

    private void login() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE username=? AND password=?");
            ps.setString(1, username); ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                new DashboardUI(rs.getInt("id"), rs.getString("role"), rs.getString("full_name")).setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new LoginUI().setVisible(true));
    }
}

