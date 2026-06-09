import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.sql.*;

public class DashboardUI extends JFrame {

    private int userId;
    private String role, fullName;
    private BufferedImage cropsImage;

    public DashboardUI(int userId, String role, String fullName) {
        this.userId = userId; this.role = role; this.fullName = fullName;
        setTitle("AgriSmart - Smart Agriculture Management System");
        setSize(1200, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        loadImages();
        applyTheme();
        initComponents();
    }

    private void applyTheme() {
        getContentPane().setBackground(AppSettings.getBg());
    }

    private void loadImages() {
        String[] attempts = {
            "src/images/webpage image.png", "SmartAgriculture/src/images/webpage image.png"
        };
        for (String path : attempts) {
            try {
                File f = new File(path);
                if (f.exists()) { cropsImage = ImageIO.read(f); return; }
            } catch (Exception ignored) {}
        }
    }

    private void initComponents() {
        getContentPane().removeAll();
        setLayout(new BorderLayout());
        getContentPane().setBackground(AppSettings.getBg());

        // ── Navbar ───────────────────────────────────────────────
        JPanel navbar = new JPanel(new BorderLayout());
        navbar.setBackground(AppSettings.getNavBg());
        navbar.setPreferredSize(new Dimension(1200, 60));
        navbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, AppSettings.getBorder()),
                BorderFactory.createEmptyBorder(0, 20, 0, 20)));

        // Logo
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        logoPanel.setOpaque(false);
        JLabel lblBrand = new JLabel("AgriSmart");
        lblBrand.setFont(AppSettings.getFont(Font.BOLD, 18));
        lblBrand.setForeground(AppSettings.getAccent());
        logoPanel.add(lblBrand);

        // Nav links
        JPanel navLinks = new JPanel(new FlowLayout(FlowLayout.CENTER, 2, 18));
        navLinks.setOpaque(false);
        String[] links = {
            AppSettings.t("Home"), AppSettings.t("Crop Management"),
            AppSettings.t("Crop Suggestion"), AppSettings.t("Market Prices"),
            AppSettings.t("Weather"), AppSettings.t("Equipment"),
            AppSettings.t("Disease Predictor")
        };
        String[] keys = {"Home","Crop Management","Crop Suggestion","Market Prices","Weather","Equipment","Disease Predictor"};
        for (int i = 0; i < links.length; i++) {
            JButton btn = makeNavBtn(links[i]);
            final String key = keys[i];
            btn.addActionListener(e -> handleNav(key));
            navLinks.add(btn);
        }

        // Right side: language + theme + user + logout
        JPanel rightNav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        rightNav.setOpaque(false);

        // Language switcher pill
        JPanel langPill = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        langPill.setBackground(AppSettings.isDark() ? new Color(40, 40, 40) : new Color(240, 240, 240));
        langPill.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppSettings.getBorder(), 1),
                BorderFactory.createEmptyBorder(3, 6, 3, 6)));

        JButton btnEN = makeLangBtn("EN",  AppSettings.getLanguage() == AppSettings.Language.ENGLISH);
        JButton btnHI = makeLangBtn("HI",  AppSettings.getLanguage() == AppSettings.Language.HINDI);
        JButton btnMR = makeLangBtn("MR",  AppSettings.getLanguage() == AppSettings.Language.MARATHI);

        langPill.add(btnEN); langPill.add(btnHI); langPill.add(btnMR);

        // Dark/Light toggle button
        JButton btnTheme = new JButton(AppSettings.isDark() ? "Light" : "Dark");
        btnTheme.setFont(AppSettings.getFont(Font.BOLD, 12));
        btnTheme.setBackground(AppSettings.isDark() ? new Color(255, 193, 7) : new Color(30, 30, 30));
        btnTheme.setForeground(AppSettings.isDark() ? new Color(17, 24, 39) : Color.WHITE);
        btnTheme.setFocusPainted(false); btnTheme.setBorderPainted(false);
        btnTheme.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnTheme.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));

        JLabel lblUser = new JLabel(fullName);
        lblUser.setFont(AppSettings.getFont(Font.PLAIN, 13));
        lblUser.setForeground(AppSettings.getTextSecondary());

        JButton btnLogout = new JButton(AppSettings.t("Logout"));
        btnLogout.setFont(AppSettings.getFont(Font.PLAIN, 12));
        btnLogout.setForeground(AppSettings.getTextSecondary());
        btnLogout.setBackground(AppSettings.getNavBg());
        btnLogout.setFocusPainted(false);
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppSettings.getBorder()),
                BorderFactory.createEmptyBorder(5, 12, 5, 12)));

        rightNav.add(langPill);
        rightNav.add(btnTheme);
        rightNav.add(lblUser);
        rightNav.add(btnLogout);

        navbar.add(logoPanel, BorderLayout.WEST);
        navbar.add(navLinks, BorderLayout.CENTER);
        navbar.add(rightNav, BorderLayout.EAST);

        // ── Hero Section ─────────────────────────────────────────
        JPanel heroSection = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                if (cropsImage != null) {
                    // Crop the white feathered borders (approx 10% from all edges) to get a crisp, solid rectangular photo
                    int cropX = (int) (cropsImage.getWidth() * 0.10);
                    int cropY = (int) (cropsImage.getHeight() * 0.10);
                    int cropW = cropsImage.getWidth() - 2 * cropX;
                    int cropH = cropsImage.getHeight() - 2 * cropY;

                    int panelW = getWidth();
                    int panelH = getHeight();

                    // Calculate scale to fill the banner using Cover scaling (aspect-ratio preserved)
                    double scaleX = (double) panelW / cropW;
                    double scaleY = (double) panelH / cropH;
                    double scale = Math.max(scaleX, scaleY);

                    int scaledW = (int) (cropW * scale);
                    int scaledH = (int) (cropH * scale);

                    // Center horizontally
                    int x = (panelW - scaledW) / 2;
                    // Smart vertical positioning to avoid cutting off the farmer's head/turban
                    int y = 0;
                    if (scaledH > panelH) {
                        y = (int) ((panelH - scaledH) * 0.15); // Crop 15% from the top, 85% from the bottom
                    } else {
                        y = (panelH - scaledH) / 2;
                    }

                    g2.drawImage(cropsImage, x, y, scaledW, scaledH, cropX, cropY, cropX + cropW, cropY + cropH, null);

                    // Fade overlay to blend the image background with the text and maintain high contrast readability
                    Color startColor = AppSettings.isDark() ? new Color(18, 18, 18, 235) : new Color(240, 253, 244, 235);
                    Color endColor = AppSettings.isDark() ? new Color(18, 18, 18, 0) : new Color(240, 253, 244, 0);
                    GradientPaint fade = new GradientPaint(0, 0, startColor, getWidth() * 3 / 5, 0, endColor);
                    g2.setPaint(fade);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                } else {
                    GradientPaint gp = new GradientPaint(0, 0, AppSettings.getHeroBg1(),
                            getWidth(), getHeight(), AppSettings.getHeroBg2());
                    g2.setPaint(gp); g2.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        heroSection.setPreferredSize(new Dimension(1200, 380));
        heroSection.setMaximumSize(new Dimension(Integer.MAX_VALUE, 380));
        heroSection.setBorder(null);

        JPanel heroLeft = new JPanel();
        heroLeft.setOpaque(false);
        heroLeft.setLayout(new BoxLayout(heroLeft, BoxLayout.Y_AXIS));
        heroLeft.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 20));

        JLabel lblBadge = new JLabel("AI POWERED AGRICULTURE");
        lblBadge.setFont(AppSettings.getFont(Font.BOLD, 11));
        lblBadge.setForeground(AppSettings.getAccent());
        lblBadge.setBackground(AppSettings.getAccentLight());
        lblBadge.setOpaque(true);
        lblBadge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(134, 239, 172)),
                BorderFactory.createEmptyBorder(5, 12, 5, 12)));
        lblBadge.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblH1 = new JLabel(AppSettings.t("Smart Agriculture"));
        lblH1.setFont(AppSettings.getFont(Font.BOLD, 38));
        lblH1.setForeground(AppSettings.getTextPrimary());
        lblH1.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblH2 = new JLabel(AppSettings.t("for a Better Tomorrow"));
        lblH2.setFont(AppSettings.getFont(Font.BOLD, 38));
        lblH2.setForeground(AppSettings.getAccent());
        lblH2.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDesc = new JLabel("<html><div style='width:400px'>" +
                "AI-driven insights and real-time data to help farmers increase productivity. " +
                AppSettings.t("Welcome Back") + ", <b>" + fullName + "</b>!</div></html>");
        lblDesc.setFont(AppSettings.getFont(Font.PLAIN, 14));
        lblDesc.setForeground(AppSettings.getTextSecondary());
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel heroBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        heroBtns.setOpaque(false);
        heroBtns.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnStart = new JButton(AppSettings.t("Get Started") + " >");
        btnStart.setFont(AppSettings.getFont(Font.BOLD, 14));
        btnStart.setBackground(AppSettings.getAccent());
        btnStart.setForeground(Color.WHITE);
        btnStart.setFocusPainted(false); btnStart.setBorderPainted(false);
        btnStart.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnStart.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));

        JButton btnSuggest = new JButton(AppSettings.t("Crop Suggestion"));
        btnSuggest.setFont(AppSettings.getFont(Font.BOLD, 14));
        btnSuggest.setBackground(AppSettings.getCardBg());
        btnSuggest.setForeground(AppSettings.getTextPrimary());
        btnSuggest.setFocusPainted(false);
        btnSuggest.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSuggest.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppSettings.getBorder()),
                BorderFactory.createEmptyBorder(10, 22, 10, 22)));

        heroBtns.add(btnStart); heroBtns.add(btnSuggest);

        heroLeft.add(lblBadge);
        heroLeft.add(Box.createVerticalStrut(16));
        heroLeft.add(lblH1); heroLeft.add(lblH2);
        heroLeft.add(Box.createVerticalStrut(14));
        heroLeft.add(lblDesc);
        heroLeft.add(Box.createVerticalStrut(24));
        heroLeft.add(heroBtns);

        JPanel floatCards = new JPanel(new GridLayout(3, 1, 0, 10));
        floatCards.setOpaque(false);
        floatCards.setBorder(BorderFactory.createEmptyBorder(40, 10, 40, 24));
        floatCards.setPreferredSize(new Dimension(250, 380));
        int[] stats = loadStats();
        floatCards.add(makeFloatCard(AppSettings.t("Total Crops"), String.valueOf(stats[0]), "Registered", new Color(22,101,52)));
        floatCards.add(makeFloatCard("Soil Status", "Optimal", "60% moisture", new Color(37,99,235)));
        floatCards.add(makeFloatCard(AppSettings.t("Weather"), "24 C", "Partly Cloudy", new Color(180,83,9)));

        heroSection.add(heroLeft, BorderLayout.CENTER);
        heroSection.add(floatCards, BorderLayout.EAST);

        // ── Feature Cards ─────────────────────────────────────────
        JPanel featuresSection = new JPanel(new GridLayout(1, 4, 14, 0));
        featuresSection.setBackground(AppSettings.getBg());
        featuresSection.setBorder(BorderFactory.createEmptyBorder(24, 40, 16, 40));
        featuresSection.setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));

        featuresSection.add(makeFeatureCard("AI", AppSettings.t("AI Crop Recommendation"), "Best crop suggestions based on soil, weather & season.", "Crop Suggestion"));
        featuresSection.add(makeFeatureCard("W",  AppSettings.t("Real-time Weather"),       "Accurate weather updates to plan your farming better.",  "Weather Info"));
        featuresSection.add(makeFeatureCard("M",  AppSettings.t("Market Insights"),         "Live market prices and demand trends.",                   "Market Prices"));
        featuresSection.add(makeFeatureCard("E",  AppSettings.t("Expert Guidance"),         "Best practices for higher yield.",                        "Fertilizer"));

        // ── Stats Row ─────────────────────────────────────────────
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 0, 0));
        statsRow.setBackground(AppSettings.getAccentLight());
        statsRow.setBorder(BorderFactory.createEmptyBorder(22, 40, 22, 40));
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 95));
        statsRow.add(makeStatItem("500K+", AppSettings.t("Farmers Connected")));
        statsRow.add(makeStatItem("150+",  AppSettings.t("Crops Analyzed")));
        statsRow.add(makeStatItem("25K+",  AppSettings.t("Villages Covered")));
        statsRow.add(makeStatItem("30%",   AppSettings.t("Average Yield Increase")));

        // ── Modules Grid ──────────────────────────────────────────
        JPanel actionsSection = new JPanel(new BorderLayout());
        actionsSection.setBackground(AppSettings.getBg());
        actionsSection.setBorder(BorderFactory.createEmptyBorder(24, 40, 28, 40));

        JPanel moduleHeader = new JPanel();
        moduleHeader.setOpaque(false);
        moduleHeader.setLayout(new BoxLayout(moduleHeader, BoxLayout.Y_AXIS));
        JLabel lblMod = new JLabel(AppSettings.t("Quick Access Modules"));
        lblMod.setFont(AppSettings.getFont(Font.BOLD, 20));
        lblMod.setForeground(AppSettings.getTextPrimary());
        JLabel lblModSub = new JLabel("Manage every aspect of your farm from one place");
        lblModSub.setFont(AppSettings.getFont(Font.PLAIN, 13));
        lblModSub.setForeground(AppSettings.getTextSecondary());
        moduleHeader.add(lblMod); moduleHeader.add(Box.createVerticalStrut(4)); moduleHeader.add(lblModSub);

        JPanel modulesGrid = new JPanel(new GridLayout(3, 3, 14, 14));
        modulesGrid.setBackground(AppSettings.getBg());
        modulesGrid.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));

        String[][] modules = {
            {"Crop Management",  AppSettings.t("Crop Management"),  "Add, update & track crops"},
            {"Crop Suggestion",  AppSettings.t("Crop Suggestion"),  "AI-powered recommendations"},
            {"Weather Info",     AppSettings.t("Weather Info"),     "Regional weather data"},
            {"Fertilizer",       AppSettings.t("Fertilizer"),       "Smart fertilizer guide"},
            {"Market Prices",    AppSettings.t("Market Prices"),    "Live crop market prices"},
            {"Equipment",        AppSettings.t("Equipment"),        "Tools & rental info"},
            {"Reports",          AppSettings.t("Reports"),          "Farm performance reports"},
            {"Disease Predictor",AppSettings.t("Disease Predictor"), "Diagnose fruit & vegetable diseases"},
            {"Admin Panel",      AppSettings.t("Admin Panel"),      "System administration"}
        };

        for (String[] m : modules) {
            if (m[0].equals("Admin Panel") && !role.equals("admin")) {
                modulesGrid.add(new JPanel() {{ setOpaque(false); }});
                continue;
            }
            modulesGrid.add(makeModuleCard(m[0], m[1], m[2]));
        }

        actionsSection.add(moduleHeader, BorderLayout.NORTH);
        actionsSection.add(modulesGrid, BorderLayout.CENTER);

        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setBackground(AppSettings.getBg());
        mainContent.add(heroSection);
        mainContent.add(featuresSection);
        mainContent.add(statsRow);
        mainContent.add(actionsSection);

        JScrollPane scrollPane = new JScrollPane(mainContent);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getViewport().setBackground(AppSettings.getBg());

        add(navbar, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        revalidate(); repaint();

        // ── Button actions ────────────────────────────────────────
        btnStart.addActionListener(e -> new CropManagementUI(userId, role).setVisible(true));
        btnSuggest.addActionListener(e -> new CropSuggestionUI().setVisible(true));
        btnLogout.addActionListener(e -> { new LoginUI().setVisible(true); dispose(); });

        btnEN.addActionListener(e -> { AppSettings.setLanguage(AppSettings.Language.ENGLISH); refresh(); });
        btnHI.addActionListener(e -> { AppSettings.setLanguage(AppSettings.Language.HINDI);   refresh(); });
        btnMR.addActionListener(e -> { AppSettings.setLanguage(AppSettings.Language.MARATHI); refresh(); });

        btnTheme.addActionListener(e -> { AppSettings.toggleTheme(); refresh(); });
    }

    private void refresh() {
        getContentPane().removeAll();
        initComponents();
        revalidate(); repaint();
    }

    // ── UI Helpers ────────────────────────────────────────────────

    private JButton makeNavBtn(String text) {
        JButton btn = new JButton(text);
        btn.setFont(AppSettings.getFont(Font.PLAIN, 12));
        btn.setForeground(AppSettings.getTextSecondary());
        btn.setBackground(AppSettings.getNavBg());
        btn.setFocusPainted(false); btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setForeground(AppSettings.getAccent()); }
            public void mouseExited(java.awt.event.MouseEvent e)  { btn.setForeground(AppSettings.getTextSecondary()); }
        });
        return btn;
    }

    private JButton makeLangBtn(String text, boolean active) {
        JButton btn = new JButton(text);
        btn.setFont(AppSettings.getFont(Font.BOLD, 12));
        btn.setBackground(active ? new Color(234, 88, 12) : (AppSettings.isDark() ? new Color(40,40,40) : new Color(240,240,240)));
        btn.setForeground(active ? Color.WHITE : AppSettings.getTextSecondary());
        btn.setFocusPainted(false); btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        return btn;
    }

    private JPanel makeFloatCard(String title, String value, String sub, Color color) {
        JPanel card = new JPanel(new BorderLayout(8, 0));
        card.setBackground(AppSettings.isDark() ? new Color(30,30,30,220) : new Color(255,255,255,220));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppSettings.getBorder()),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        JPanel strip = new JPanel(); strip.setBackground(color); strip.setPreferredSize(new Dimension(4, 40));
        JLabel lblT = new JLabel(title); lblT.setFont(AppSettings.getFont(Font.PLAIN,11)); lblT.setForeground(AppSettings.getTextSecondary());
        JLabel lblV = new JLabel(value); lblV.setFont(AppSettings.getFont(Font.BOLD,15)); lblV.setForeground(color);
        JLabel lblS = new JLabel(sub);   lblS.setFont(AppSettings.getFont(Font.PLAIN,10)); lblS.setForeground(AppSettings.getTextSecondary());
        JPanel t = new JPanel(new GridLayout(3,1,0,1)); t.setOpaque(false);
        t.add(lblT); t.add(lblV); t.add(lblS);
        card.add(strip, BorderLayout.WEST); card.add(t, BorderLayout.CENTER);
        return card;
    }

    private JPanel makeFeatureCard(String icon, String title, String desc, String navKey) {
        JPanel card = new JPanel(new BorderLayout(10, 0));
        card.setBackground(AppSettings.getCardBg());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppSettings.getBorder()),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel lblIcon = new JLabel(icon);
        lblIcon.setFont(AppSettings.getFont(Font.BOLD, 16));
        lblIcon.setForeground(AppSettings.getAccent());
        lblIcon.setHorizontalAlignment(SwingConstants.CENTER);
        lblIcon.setPreferredSize(new Dimension(32, 32));
        lblIcon.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(134,239,172)),
                BorderFactory.createEmptyBorder(4,6,4,6)));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(AppSettings.getFont(Font.BOLD, 12));
        lblTitle.setForeground(AppSettings.getTextPrimary());

        JLabel lblDesc = new JLabel("<html><div style='width:150px'>"+desc+"</div></html>");
        lblDesc.setFont(AppSettings.getFont(Font.PLAIN, 11));
        lblDesc.setForeground(AppSettings.getTextSecondary());

        JPanel t = new JPanel(); t.setOpaque(false);
        t.setLayout(new BoxLayout(t, BoxLayout.Y_AXIS));
        t.add(lblTitle); t.add(Box.createVerticalStrut(3)); t.add(lblDesc);
        card.add(lblIcon, BorderLayout.WEST); card.add(t, BorderLayout.CENTER);

        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                card.setBackground(AppSettings.getAccentLight());
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(134,239,172)),
                        BorderFactory.createEmptyBorder(14,14,14,14)));
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                card.setBackground(AppSettings.getCardBg());
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(AppSettings.getBorder()),
                        BorderFactory.createEmptyBorder(14,14,14,14)));
            }
            public void mouseClicked(java.awt.event.MouseEvent e) { handleNav(navKey); }
        });
        return card;
    }

    private JPanel makeStatItem(String value, String label) {
        JPanel p = new JPanel(); p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(0,20,0,20));
        JLabel v = new JLabel(value); v.setFont(AppSettings.getFont(Font.BOLD,26)); v.setForeground(AppSettings.getAccent()); v.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel l = new JLabel(label); l.setFont(AppSettings.getFont(Font.PLAIN,12)); l.setForeground(AppSettings.getTextSecondary()); l.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(v); p.add(Box.createVerticalStrut(2)); p.add(l);
        return p;
    }

    private JPanel makeModuleCard(String key, String title, String desc) {
        JPanel card = new JPanel(new BorderLayout(12, 0));
        card.setBackground(AppSettings.getCardBg());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppSettings.getBorder()),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel lblTitle = new JLabel(title); lblTitle.setFont(AppSettings.getFont(Font.BOLD,13)); lblTitle.setForeground(AppSettings.getTextPrimary());
        JLabel lblDesc = new JLabel(desc); lblDesc.setFont(AppSettings.getFont(Font.PLAIN,11)); lblDesc.setForeground(AppSettings.getTextSecondary());

        JPanel t = new JPanel(); t.setOpaque(false); t.setLayout(new BoxLayout(t, BoxLayout.Y_AXIS));
        t.add(lblTitle); t.add(Box.createVerticalStrut(3)); t.add(lblDesc);
        card.add(t, BorderLayout.CENTER);

        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                card.setBackground(AppSettings.getAccentLight());
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(134,239,172)),
                        BorderFactory.createEmptyBorder(16,16,16,16)));
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                card.setBackground(AppSettings.getCardBg());
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(AppSettings.getBorder()),
                        BorderFactory.createEmptyBorder(16,16,16,16)));
            }
            public void mouseClicked(java.awt.event.MouseEvent e) { handleNav(key); }
        });
        return card;
    }

    private int[] loadStats() {
        int[] s = new int[4];
        try {
            Connection conn = DBConnection.getConnection();
            ResultSet r;
            r = conn.createStatement().executeQuery("SELECT COUNT(*) FROM crops");         if (r.next()) s[0]=r.getInt(1);
            r = conn.createStatement().executeQuery("SELECT COUNT(*) FROM equipment");     if (r.next()) s[1]=r.getInt(1);
            r = conn.createStatement().executeQuery("SELECT COUNT(*) FROM market_prices"); if (r.next()) s[2]=r.getInt(1);
            r = conn.createStatement().executeQuery("SELECT COUNT(*) FROM users WHERE role='farmer'"); if (r.next()) s[3]=r.getInt(1);
        } catch (SQLException e) { System.err.println(e.getMessage()); }
        return s;
    }

    private void handleNav(String module) {
        switch (module) {
            case "Crop Management": new CropManagementUI(userId, role).setVisible(true); break;
            case "Crop Suggestion": new CropSuggestionUI().setVisible(true); break;
            case "Weather Info": case "Weather": new WeatherUI().setVisible(true); break;
            case "Fertilizer": new FertilizerUI().setVisible(true); break;
            case "Market Prices": new MarketUI(role).setVisible(true); break;
            case "Equipment": new EquipmentUI(userId, role).setVisible(true); break;
            case "Reports": new ReportUI(userId, role).setVisible(true); break;
            case "Disease Predictor": new DiseasePredictorUI().setVisible(true); break;
            case "Admin Panel": if (role.equals("admin")) new AdminUI().setVisible(true); break;
            case "Home": refresh(); break;
        }
    }
}

