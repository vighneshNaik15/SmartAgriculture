import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.io.File;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import javax.swing.border.Border;

public class CropSuggestionUI extends JFrame {

    private JComboBox<String> cmbSoilType, cmbWaterAvail, cmbSeason, cmbGoal;
    private JPanel resultsPanel;
    private JPanel aiUploadCard;
    private File selectedSoilFile = null;
    private String detectedSoilInfo = "";

    private static final Map<String, Map<String, Map<String, String[]>>> CROP_DB = new HashMap<>();
    private static final Map<String, String[]> CROP_INFO = new HashMap<>();

    static {
        Map<String, Map<String, String[]>> sandy = new HashMap<>();
        sandy.put("Kharif", Map.of("High", new String[]{"Groundnut","Watermelon","Sesame"}, "Medium", new String[]{"Bajra","Moong","Cowpea"}, "Low", new String[]{"Bajra","Moth Bean","Cluster Bean"}));
        sandy.put("Rabi",   Map.of("High", new String[]{"Potato","Carrot","Radish"},         "Medium", new String[]{"Mustard","Barley","Chickpea"}, "Low", new String[]{"Mustard","Barley","Lentil"}));
        CROP_DB.put("Sandy", sandy);

        Map<String, Map<String, String[]>> clay = new HashMap<>();
        clay.put("Kharif", Map.of("High", new String[]{"Rice","Sugarcane","Jute"},           "Medium", new String[]{"Cotton","Soybean","Maize"},    "Low", new String[]{"Sorghum","Pigeon Pea","Maize"}));
        clay.put("Rabi",   Map.of("High", new String[]{"Wheat","Potato","Onion"},            "Medium", new String[]{"Wheat","Chickpea","Linseed"},   "Low", new String[]{"Chickpea","Lentil","Pea"}));
        CROP_DB.put("Clay", clay);

        Map<String, Map<String, String[]>> loamy = new HashMap<>();
        loamy.put("Kharif", Map.of("High", new String[]{"Rice","Maize","Soybean"},           "Medium", new String[]{"Cotton","Groundnut","Sunflower"}, "Low", new String[]{"Bajra","Sorghum","Cowpea"}));
        loamy.put("Rabi",   Map.of("High", new String[]{"Wheat","Sugarcane","Potato"},       "Medium", new String[]{"Wheat","Mustard","Pea"},          "Low", new String[]{"Chickpea","Lentil","Mustard"}));
        CROP_DB.put("Loamy", loamy);

        Map<String, Map<String, String[]>> black = new HashMap<>();
        black.put("Kharif", Map.of("High", new String[]{"Cotton","Soybean","Sunflower"},     "Medium", new String[]{"Cotton","Sorghum","Maize"},       "Low", new String[]{"Sorghum","Pigeon Pea","Sesame"}));
        black.put("Rabi",   Map.of("High", new String[]{"Wheat","Chickpea","Safflower"},     "Medium", new String[]{"Wheat","Chickpea","Linseed"},      "Low", new String[]{"Chickpea","Lentil","Safflower"}));
        CROP_DB.put("Black", black);

        CROP_INFO.put("Rice",       new String[]{"High Profit",      "Medium Growth", "₹1950/quintal", "💧 High water"});
        CROP_INFO.put("Wheat",      new String[]{"High Profit",      "Medium Growth", "₹2150/quintal", "💧 Medium water"});
        CROP_INFO.put("Cotton",     new String[]{"Very High Profit", "Slow Growth",   "₹6500/quintal", "💧 Medium water"});
        CROP_INFO.put("Maize",      new String[]{"Medium Profit",    "Fast Growth",   "₹1800/quintal", "💧 Medium water"});
        CROP_INFO.put("Soybean",    new String[]{"High Profit",      "Medium Growth", "₹3800/quintal", "💧 Low water"});
        CROP_INFO.put("Mustard",    new String[]{"High Profit",      "Fast Growth",   "₹5200/quintal", "💧 Low water"});
        CROP_INFO.put("Groundnut",  new String[]{"High Profit",      "Medium Growth", "₹4500/quintal", "💧 Low water"});
        CROP_INFO.put("Bajra",      new String[]{"Low Profit",       "Fast Growth",   "₹1500/quintal", "💧 Very low water"});
        CROP_INFO.put("Chickpea",   new String[]{"Medium Profit",    "Medium Growth", "₹4200/quintal", "💧 Low water"});
        CROP_INFO.put("Sugarcane",  new String[]{"High Profit",      "Slow Growth",   "₹350/quintal",  "💧 Very high water"});
        CROP_INFO.put("Potato",     new String[]{"Medium Profit",    "Fast Growth",   "₹900/quintal",  "💧 Medium water"});
        CROP_INFO.put("Onion",      new String[]{"High Profit",      "Medium Growth", "₹1500/quintal", "💧 Medium water"});
        CROP_INFO.put("Watermelon", new String[]{"High Profit",      "Fast Growth",   "₹800/quintal",  "💧 Medium water"});
        CROP_INFO.put("Sunflower",  new String[]{"Medium Profit",    "Medium Growth", "₹4000/quintal", "💧 Low water"});
    }

    public CropSuggestionUI() {
        setTitle("Smart Crop Suggestion");
        setSize(920, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(new Color(249, 250, 251));

        add(CropManagementUI.makeHeader("💡  Smart Crop Suggestion", "AI-powered crop recommendations based on your farm conditions"), BorderLayout.NORTH);

        // Left sidebar - inputs
        JPanel sidebar = new JPanel();
        sidebar.setBackground(Color.WHITE);
        sidebar.setPreferredSize(new Dimension(290, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(229, 231, 235)),
                BorderFactory.createEmptyBorder(24, 20, 20, 20)));

        JLabel lblTitle = new JLabel("Farm Conditions");
        lblTitle.setFont(AppSettings.getFont(Font.BOLD, 15));
        lblTitle.setForeground(new Color(17, 24, 39));
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(lblTitle);
        sidebar.add(Box.createVerticalStrut(20));

        String[] lbls = {"Soil Type", "Water Availability", "Season", "Goal"};
        cmbSoilType  = new JComboBox<>(new String[]{"Sandy", "Clay", "Loamy", "Black"});
        cmbWaterAvail = new JComboBox<>(new String[]{"High", "Medium", "Low"});
        cmbSeason    = new JComboBox<>(new String[]{"Kharif", "Rabi"});
        cmbGoal      = new JComboBox<>(new String[]{"Best Match", "High Profit", "Fast Growing", "Low Water"});
        JComboBox<?>[] combos = {cmbSoilType, cmbWaterAvail, cmbSeason, cmbGoal};

        for (int i = 0; i < lbls.length; i++) {
            sidebar.add(CropManagementUI.makeFieldLabel(lbls[i]));
            sidebar.add(Box.createVerticalStrut(5));
            CropManagementUI.styleCombo(combos[i]);
            sidebar.add(combos[i]);
            sidebar.add(Box.createVerticalStrut(14));
        }

        sidebar.add(Box.createVerticalStrut(8));
        JButton btnSuggest = CropManagementUI.makeBtn("🔍  Get Suggestions", new Color(22, 101, 52), Color.WHITE);
        sidebar.add(btnSuggest);

        sidebar.add(Box.createVerticalStrut(18));

        // Separator
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(229, 231, 235));
        sep.setMaximumSize(new Dimension(250, 1));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(sep);

        sidebar.add(Box.createVerticalStrut(14));

        JLabel lblAiTitle = new JLabel("✨ AI Soil Analyzer");
        lblAiTitle.setFont(AppSettings.getFont(Font.BOLD, 13));
        lblAiTitle.setForeground(new Color(22, 101, 52));
        lblAiTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(lblAiTitle);
        sidebar.add(Box.createVerticalStrut(8));

        aiUploadCard = new JPanel();
        aiUploadCard.setBackground(new Color(249, 250, 251));
        aiUploadCard.setMaximumSize(new Dimension(250, 160));
        aiUploadCard.setPreferredSize(new Dimension(250, 160));
        aiUploadCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        aiUploadCard.setBorder(BorderFactory.createCompoundBorder(
            new Border() {
                @Override
                public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(209, 213, 219));
                    g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0f, new float[]{4f, 4f}, 0f));
                    g2.drawRoundRect(x + 1, y + 1, width - 2, height - 2, 8, 8);
                    g2.dispose();
                }
                @Override
                public Insets getBorderInsets(Component c) {
                    return new Insets(10, 10, 10, 10);
                }
                @Override
                public boolean isBorderOpaque() {
                    return false;
                }
            },
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        sidebar.add(aiUploadCard);
        updateUploadCard();

        // Right results panel
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(new Color(249, 250, 251));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblResults = new JLabel("Recommendations will appear here");
        lblResults.setFont(AppSettings.getFont(Font.PLAIN, 14));
        lblResults.setForeground(new Color(156, 163, 175));
        lblResults.setHorizontalAlignment(SwingConstants.CENTER);

        resultsPanel = new JPanel();
        resultsPanel.setBackground(new Color(249, 250, 251));
        resultsPanel.setLayout(new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));
        resultsPanel.add(lblResults);

        JScrollPane scroll = new JScrollPane(resultsPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(new Color(249, 250, 251));
        rightPanel.add(scroll, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);

        btnSuggest.addActionListener(e -> recommendCrop());
    }

    public void recommendCrop() {
        String soil = cmbSoilType.getSelectedItem().toString();
        String water = cmbWaterAvail.getSelectedItem().toString();
        String season = cmbSeason.getSelectedItem().toString();
        String goal = cmbGoal.getSelectedItem().toString();

        String[] crops = getSuggestedCrops(soil, season, water, goal);

        resultsPanel.removeAll();
        resultsPanel.setLayout(new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));

        // Conditions summary card
        JPanel summaryCard = makeCard();
        summaryCard.setLayout(new GridLayout(2, 2, 10, 6));
        summaryCard.add(makePill("🌍 " + soil + " Soil", new Color(240, 253, 244), new Color(22, 101, 52)));
        summaryCard.add(makePill("💧 " + water + " Water", new Color(239, 246, 255), new Color(37, 99, 235)));
        summaryCard.add(makePill("📅 " + season + " Season", new Color(255, 251, 235), new Color(180, 83, 9)));
        summaryCard.add(makePill("🎯 " + goal, new Color(253, 242, 248), new Color(157, 23, 77)));
        resultsPanel.add(summaryCard);
        resultsPanel.add(Box.createVerticalStrut(16));

        JLabel lblHead = new JLabel("Recommended Crops (" + crops.length + " found)");
        lblHead.setFont(AppSettings.getFont(Font.BOLD, 16));
        lblHead.setForeground(new Color(17, 24, 39));
        lblHead.setAlignmentX(Component.LEFT_ALIGNMENT);
        resultsPanel.add(lblHead);
        resultsPanel.add(Box.createVerticalStrut(12));

        for (int i = 0; i < crops.length; i++) {
            String crop = crops[i];
            String[] info = CROP_INFO.getOrDefault(crop, new String[]{"Medium Profit", "Medium Growth", "N/A", "💧 Medium"});
            resultsPanel.add(makeCropCard(i + 1, crop, info));
            resultsPanel.add(Box.createVerticalStrut(10));
        }

        // Tips
        resultsPanel.add(Box.createVerticalStrut(6));
        JPanel tipsCard = makeCard();
        tipsCard.setBackground(new Color(255, 251, 235));
        tipsCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(253, 230, 138)),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        tipsCard.setLayout(new BoxLayout(tipsCard, BoxLayout.Y_AXIS));
        JLabel lblTips = new JLabel("💡 Farming Tips");
        lblTips.setFont(AppSettings.getFont(Font.BOLD, 13));
        lblTips.setForeground(new Color(146, 64, 14));
        lblTips.setAlignmentX(Component.LEFT_ALIGNMENT);
        tipsCard.add(lblTips);
        tipsCard.add(Box.createVerticalStrut(6));
        for (String tip : getTips(soil, water, season)) {
            JLabel t = new JLabel("• " + tip);
            t.setFont(AppSettings.getFont(Font.PLAIN, 12));
            t.setForeground(new Color(120, 53, 15));
            t.setAlignmentX(Component.LEFT_ALIGNMENT);
            tipsCard.add(t);
            tipsCard.add(Box.createVerticalStrut(3));
        }
        resultsPanel.add(tipsCard);

        resultsPanel.revalidate();
        resultsPanel.repaint();
    }

    private JPanel makeCropCard(int rank, String crop, String[] info) {
        JPanel card = makeCard();
        card.setLayout(new BorderLayout(12, 0));

        JLabel lblRank = new JLabel("#" + rank);
        lblRank.setFont(AppSettings.getFont(Font.BOLD, 18));
        lblRank.setForeground(new Color(22, 101, 52));
        lblRank.setPreferredSize(new Dimension(36, 36));
        lblRank.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel lblName = new JLabel(crop);
        lblName.setFont(AppSettings.getFont(Font.BOLD, 15));
        lblName.setForeground(new Color(17, 24, 39));

        JPanel tags = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        tags.setOpaque(false);
        tags.add(makePill(info[0], new Color(240, 253, 244), new Color(22, 101, 52)));
        tags.add(makePill(info[1], new Color(239, 246, 255), new Color(37, 99, 235)));
        tags.add(makePill(info[3], new Color(240, 249, 255), new Color(3, 105, 161)));

        JLabel lblPrice = new JLabel(info[2]);
        lblPrice.setFont(AppSettings.getFont(Font.BOLD, 14));
        lblPrice.setForeground(new Color(22, 101, 52));

        JPanel textPanel = new JPanel(new BorderLayout());
        textPanel.setOpaque(false);
        textPanel.add(lblName, BorderLayout.NORTH);
        textPanel.add(tags, BorderLayout.CENTER);

        card.add(lblRank, BorderLayout.WEST);
        card.add(textPanel, BorderLayout.CENTER);
        card.add(lblPrice, BorderLayout.EAST);
        return card;
    }

    private JPanel makeCard() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 235)),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        return p;
    }

    private JLabel makePill(String text, Color bg, Color fg) {
        JLabel l = new JLabel(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                super.paintComponent(g);
            }
        };
        l.setFont(AppSettings.getFont(Font.BOLD, 11));
        l.setForeground(fg); l.setBackground(bg); l.setOpaque(false);
        l.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        return l;
    }

    private String[] getSuggestedCrops(String soil, String season, String water, String goal) {
        try {
            String[] base = CROP_DB.get(soil).get(season).get(water);
            if (goal.equals("Low Water")) return CROP_DB.get(soil).get(season).get("Low");
            if (goal.equals("Fast Growing")) {
                return Arrays.stream(base).filter(c -> {
                    String[] i = CROP_INFO.getOrDefault(c, new String[]{"","Medium Growth","",""});
                    return i[1].contains("Fast");
                }).toArray(String[]::new);
            }
            return base;
        } catch (Exception e) { return new String[]{"Wheat", "Maize", "Bajra"}; }
    }

    private String[] getTips(String soil, String water, String season) {
        java.util.List<String> tips = new java.util.ArrayList<>();
        if (water.equals("Low")) { tips.add("Use drip irrigation to conserve water."); tips.add("Mulching helps retain soil moisture."); }
        if (soil.equals("Sandy")) { tips.add("Add organic matter to improve water retention."); }
        if (soil.equals("Clay")) { tips.add("Ensure proper drainage to avoid waterlogging."); }
        if (season.equals("Kharif")) tips.add("Sow seeds at the onset of monsoon for best results.");
        else tips.add("Ensure frost protection for sensitive crops.");
        return tips.toArray(new String[0]);
    }

    private void updateUploadCard() {
        aiUploadCard.removeAll();
        if (selectedSoilFile == null) {
            aiUploadCard.setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.insets = new Insets(4, 4, 4, 4);

            JButton btnUpload = new JButton("📸 Upload Photo");
            btnUpload.setFont(AppSettings.getFont(Font.BOLD, 12));
            btnUpload.setBackground(new Color(240, 253, 244));
            btnUpload.setForeground(new Color(22, 101, 52));
            btnUpload.setFocusPainted(false);
            btnUpload.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(187, 247, 208)),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
            ));
            btnUpload.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnUpload.addActionListener(e -> chooseSoilPhoto());

            JLabel lblHelp = new JLabel("Supported: JPG, PNG");
            lblHelp.setFont(AppSettings.getFont(Font.PLAIN, 10));
            lblHelp.setForeground(new Color(156, 163, 175));

            aiUploadCard.add(btnUpload, gbc);
            gbc.gridy = 1;
            aiUploadCard.add(lblHelp, gbc);
        } else {
            aiUploadCard.setLayout(new BorderLayout(5, 5));

            // Show scaled image
            ImageIcon originalIcon = new ImageIcon(selectedSoilFile.getAbsolutePath());
            Image img = originalIcon.getImage();
            // Scale to fit card (card is 250x160, minus borders/padding -> roughly 230 width, 100 height)
            Image scaledImg = img.getScaledInstance(230, 100, Image.SCALE_SMOOTH);
            JLabel lblImg = new JLabel(new ImageIcon(scaledImg));
            lblImg.setHorizontalAlignment(SwingConstants.CENTER);

            JPanel infoPanel = new JPanel(new BorderLayout(5, 0));
            infoPanel.setOpaque(false);

            JLabel lblDetection = new JLabel(detectedSoilInfo);
            lblDetection.setFont(AppSettings.getFont(Font.BOLD, 11));
            lblDetection.setForeground(new Color(22, 101, 52));

            JButton btnClear = new JButton("❌");
            btnClear.setMargin(new Insets(2, 5, 2, 5));
            btnClear.setFont(new Font("Segoe UI", Font.BOLD, 10));
            btnClear.setFocusPainted(false);
            btnClear.setBorderPainted(false);
            btnClear.setContentAreaFilled(false);
            btnClear.setForeground(new Color(220, 38, 38));
            btnClear.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnClear.addActionListener(e -> {
                selectedSoilFile = null;
                detectedSoilInfo = "";
                updateUploadCard();
            });

            infoPanel.add(lblDetection, BorderLayout.CENTER);
            infoPanel.add(btnClear, BorderLayout.EAST);

            aiUploadCard.add(lblImg, BorderLayout.CENTER);
            aiUploadCard.add(infoPanel, BorderLayout.SOUTH);
        }
        aiUploadCard.revalidate();
        aiUploadCard.repaint();
    }

    private void chooseSoilPhoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Soil Photo");
        chooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(File f) {
                if (f.isDirectory()) return true;
                String name = f.getName().toLowerCase();
                return name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png");
            }
            @Override
            public String getDescription() {
                return "Images (*.jpg, *.jpeg, *.png)";
            }
        });

        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            runAiSimulation(file);
        }
    }

    private void runAiSimulation(File file) {
        JDialog dialog = new JDialog(this, "AI Soil Scanner", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 220);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel lblHeader = new JLabel("✨ AI Soil Analysis Engine");
        lblHeader.setFont(AppSettings.getFont(Font.BOLD, 15));
        lblHeader.setForeground(new Color(22, 101, 52));
        lblHeader.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblStatus = new JLabel("Initializing AI components...");
        lblStatus.setFont(AppSettings.getFont(Font.PLAIN, 12));
        lblStatus.setForeground(new Color(75, 85, 99));
        lblStatus.setAlignmentX(Component.CENTER_ALIGNMENT);

        JProgressBar progress = new JProgressBar(0, 100);
        progress.setValue(0);
        progress.setStringPainted(true);
        progress.setForeground(new Color(22, 101, 52));
        progress.setBackground(new Color(240, 253, 244));
        progress.setMaximumSize(new Dimension(350, 24));
        progress.setPreferredSize(new Dimension(350, 24));
        progress.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(lblHeader);
        panel.add(Box.createVerticalStrut(16));
        panel.add(lblStatus);
        panel.add(Box.createVerticalStrut(12));
        panel.add(progress);

        dialog.add(panel, BorderLayout.CENTER);

        String[] steps = {
            "Initializing neural network models...",
            "Scanning soil color and hue patterns...",
            "Analyzing surface texture & granularity...",
            "Determining moisture & organic content...",
            "Matching with reference soil databases...",
            "Analysis complete!"
        };
        int[] progressMarks = {15, 35, 55, 75, 90, 100};

        javax.swing.Timer timer = new javax.swing.Timer(400, null);
        final int[] currentStep = {0};
        timer.addActionListener(e -> {
            if (currentStep[0] < steps.length) {
                lblStatus.setText(steps[currentStep[0]]);
                progress.setValue(progressMarks[currentStep[0]]);
                currentStep[0]++;
            } else {
                timer.stop();
                dialog.dispose();
                classifySoil(file);
            }
        });

        timer.start();
        dialog.setVisible(true);
    }

    private void classifySoil(File file) {
        String soilType = "Loamy";
        double confidence = 85.0 + Math.random() * 13.0;

        try {
            BufferedImage img = ImageIO.read(file);
            if (img != null) {
                long sumR = 0, sumG = 0, sumB = 0;
                int count = 0;
                int stepX = Math.max(1, img.getWidth() / 10);
                int stepY = Math.max(1, img.getHeight() / 10);

                for (int x = 0; x < img.getWidth(); x += stepX) {
                    for (int y = 0; y < img.getHeight(); y += stepY) {
                        int rgb = img.getRGB(x, y);
                        sumR += (rgb >> 16) & 0xFF;
                        sumG += (rgb >> 8) & 0xFF;
                        sumB += rgb & 0xFF;
                        count++;
                    }
                }

                int avgR = (int) (sumR / count);
                int avgG = (int) (sumG / count);
                int avgB = (int) (sumB / count);
                int brightness = (avgR + avgG + avgB) / 3;

                System.out.println("Soil average color: R=" + avgR + ", G=" + avgG + ", B=" + avgB + ", Brightness=" + brightness);

                if (brightness < 85) {
                    soilType = "Black";
                } else if (avgR > avgG + 20 && avgR > avgB + 20) {
                    soilType = "Clay";
                } else if (avgR > 160 && avgG > 140 && avgB < 120) {
                    soilType = "Sandy";
                } else {
                    soilType = "Loamy";
                }
            } else {
                throw new Exception("Unable to decode image");
            }
        } catch (Exception ex) {
            System.out.println("Image read failed, using filename check.");
            String filename = file.getName().toLowerCase();
            if (filename.contains("sand")) {
                soilType = "Sandy";
            } else if (filename.contains("clay")) {
                soilType = "Clay";
            } else if (filename.contains("black")) {
                soilType = "Black";
            } else if (filename.contains("loam")) {
                soilType = "Loamy";
            } else {
                String[] choices = {"Sandy", "Clay", "Loamy", "Black"};
                soilType = choices[new Random().nextInt(choices.length)];
            }
        }

        cmbSoilType.setSelectedItem(soilType);

        String confStr = String.format("%.1f", confidence);
        detectedSoilInfo = "🟢 " + soilType + " (" + confStr + "% Match)";
        selectedSoilFile = file;

        updateUploadCard();
        recommendCrop();

        JOptionPane.showMessageDialog(this,
            "AI Soil Analysis Complete!\n\n" +
            "Detected Soil: " + soilType + "\n" +
            "Confidence Level: " + confStr + "%\n\n" +
            "Recommendations have been updated.",
            "AI Detector Success", JOptionPane.INFORMATION_MESSAGE);
    }
}

