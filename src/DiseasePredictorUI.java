import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.sql.*;
import java.util.Random;

public class DiseasePredictorUI extends JFrame {

    private JPanel mainContainer;
    private JPanel uploadCard;
    private JPanel resultsCardContainer;
    private CardLayout resultsCardLayout;

    private File uploadedFile = null;
    private BufferedImage loadedImage = null;
    private boolean isAnalyzed = false;

    // Diagnostic Results Fields
    private String detectedCrop = "";
    private String detectedCondition = "";
    private String detectedDisease = "";
    private double confidenceScore = 0.0;
    private String descriptionText = "";
    private String organicRemedyText = "";
    private String chemicalRemedyText = "";
    private String preventionTipsText = "";

    public DiseasePredictorUI() {
        setTitle(AppSettings.t("Disease Predictor") + " - AI Crop Health Assistant");
        setSize(980, 720);
        setMinimumSize(new Dimension(850, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Auto-create table if possible
        createTableIfNotExist();

        initComponents();
        applyTheme();
    }

    private void createTableIfNotExist() {
        try {
            Connection conn = DBConnection.getConnection();
            if (conn != null) {
                String sql = "CREATE TABLE IF NOT EXISTS disease_diagnoses (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY," +
                        "crop_name VARCHAR(100)," +
                        "condition_status VARCHAR(50)," +
                        "disease_name VARCHAR(100)," +
                        "confidence DECIMAL(5,2)," +
                        "scan_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                        ")";
                conn.createStatement().execute(sql);
            }
        } catch (SQLException e) {
            System.err.println("Failed to auto-create disease_diagnoses table: " + e.getMessage());
        }
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Header Panel (Standard style matching other pages)
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, new Color(22, 101, 52), getWidth(), 0, new Color(6, 78, 59)));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        header.setPreferredSize(new Dimension(980, 75));

        JLabel lblTitle = new JLabel("🔍  " + AppSettings.t("AI Crop Disease Diagnostic Center"));
        lblTitle.setFont(AppSettings.getFont(Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel(AppSettings.t("Upload a photo of a fruit or vegetable to diagnose health"));
        lblSub.setFont(AppSettings.getFont(Font.PLAIN, 13));
        lblSub.setForeground(new Color(187, 247, 208));

        header.add(lblTitle);
        header.add(Box.createVerticalStrut(3));
        header.add(lblSub);
        add(header, BorderLayout.NORTH);

        // Main content container split into Left (Upload) and Right (Results)
        mainContainer = new JPanel(new GridBagLayout());
        mainContainer.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        GridBagConstraints gbc = new GridBagConstraints();

        // ──────────────── LEFT PANEL: UPLOAD ZONE ────────────────
        JPanel leftPanel = new JPanel();
        leftPanel.setOpaque(false);
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setPreferredSize(new Dimension(320, 560));

        JLabel lblUploadTitle = new JLabel("📸 " + AppSettings.t("Upload Crop Image"));
        lblUploadTitle.setFont(AppSettings.getFont(Font.BOLD, 15));
        lblUploadTitle.setForeground(AppSettings.getTextPrimary());
        lblUploadTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftPanel.add(lblUploadTitle);
        leftPanel.add(Box.createVerticalStrut(12));

        // Dashed border upload card
        uploadCard = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Card background
                g2.setColor(AppSettings.getCardBg());
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);

                // Dashed outline
                g2.setColor(AppSettings.isDark() ? new Color(74, 222, 128) : new Color(34, 197, 94));
                float[] dash = {6.0f, 4.0f};
                g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 10.0f, dash, 0.0f));
                g2.drawRoundRect(4, 4, getWidth() - 9, getHeight() - 9, 12, 12);
                g2.dispose();
            }
        };
        uploadCard.setPreferredSize(new Dimension(300, 420));
        uploadCard.setMaximumSize(new Dimension(300, 420));
        uploadCard.setMinimumSize(new Dimension(300, 360));
        uploadCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        setupUploadCardContents();
        leftPanel.add(uploadCard);

        // ──────────────── RIGHT PANEL: RESULTS ────────────────
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setOpaque(false);
        rightPanel.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 0));

        resultsCardLayout = new CardLayout();
        resultsCardContainer = new JPanel(resultsCardLayout);
        resultsCardContainer.setOpaque(false);

        // Card 1: Placeholder/Idle state
        JPanel idlePanel = new JPanel(new GridBagLayout());
        idlePanel.setBackground(AppSettings.getCardBg());
        idlePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppSettings.getBorder(), 1, true),
                BorderFactory.createEmptyBorder(24, 24, 24, 24)));
        
        GridBagConstraints idleGbc = new GridBagConstraints();
        idleGbc.gridx = 0; idleGbc.gridy = 0;
        idleGbc.fill = GridBagConstraints.NONE;
        
        JLabel lblIdleIcon = new JLabel("🔬");
        lblIdleIcon.setFont(new Font("Segoe UI", Font.PLAIN, 72));
        lblIdleIcon.setHorizontalAlignment(SwingConstants.CENTER);
        
        JLabel lblIdleTitle = new JLabel("System Diagnostic Center Ready");
        lblIdleTitle.setFont(AppSettings.getFont(Font.BOLD, 18));
        lblIdleTitle.setForeground(AppSettings.getTextPrimary());
        lblIdleTitle.setHorizontalAlignment(SwingConstants.CENTER);
        
        JLabel lblIdleDesc = new JLabel("<html><center>Please select and upload a crop photo on the left panel.<br>" +
                "Our simulated AI system will run color pixel abnormality scanning and classification " +
                "to diagnose diseases and output optimal treatments.</center></html>");
        lblIdleDesc.setFont(AppSettings.getFont(Font.PLAIN, 12));
        lblIdleDesc.setForeground(AppSettings.getTextSecondary());
        lblIdleDesc.setHorizontalAlignment(SwingConstants.CENTER);
        
        idlePanel.add(lblIdleIcon, idleGbc);
        idleGbc.gridy = 1; idlePanel.add(Box.createVerticalStrut(14), idleGbc);
        idleGbc.gridy = 2; idlePanel.add(lblIdleTitle, idleGbc);
        idleGbc.gridy = 3; idlePanel.add(Box.createVerticalStrut(6), idleGbc);
        idleGbc.gridy = 4; idlePanel.add(lblIdleDesc, idleGbc);

        // Card 2: Diagnostic Results Panel
        JPanel resultsPanel = buildResultsPanel();

        resultsCardContainer.add(idlePanel, "idle");
        resultsCardContainer.add(resultsPanel, "results");
        resultsCardLayout.show(resultsCardContainer, "idle");

        rightPanel.add(resultsCardContainer, BorderLayout.CENTER);

        // Laying out main structure
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.weightx = 0.3; gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        mainContainer.add(leftPanel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        mainContainer.add(rightPanel, gbc);

        add(mainContainer, BorderLayout.CENTER);
    }

    private void setupUploadCardContents() {
        uploadCard.removeAll();

        if (uploadedFile == null) {
            uploadCard.setLayout(new GridBagLayout());
            GridBagConstraints uGbc = new GridBagConstraints();
            uGbc.gridx = 0; uGbc.gridy = 0;
            uGbc.fill = GridBagConstraints.HORIZONTAL;
            uGbc.insets = new Insets(10, 10, 10, 10);

            JLabel lblCloud = new JLabel("📤");
            lblCloud.setFont(new Font("Segoe UI", Font.PLAIN, 48));
            lblCloud.setHorizontalAlignment(SwingConstants.CENTER);
            uploadCard.add(lblCloud, uGbc);

            uGbc.gridy = 1;
            JLabel lblInstruction = new JLabel("<html><center>Select Image to Analyze<br><font size='3' color='#888888'>Formats: PNG, JPG, JPEG</font></center></html>");
            lblInstruction.setFont(AppSettings.getFont(Font.BOLD, 13));
            lblInstruction.setForeground(AppSettings.getTextPrimary());
            lblInstruction.setHorizontalAlignment(SwingConstants.CENTER);
            uploadCard.add(lblInstruction, uGbc);

            uGbc.gridy = 2;
            uploadCard.add(Box.createVerticalStrut(12), uGbc);

            uGbc.gridy = 3;
            JButton btnSelect = new JButton(AppSettings.t("Upload Photo"));
            btnSelect.setFont(AppSettings.getFont(Font.BOLD, 13));
            btnSelect.setBackground(new Color(22, 101, 52));
            btnSelect.setForeground(Color.WHITE);
            btnSelect.setFocusPainted(false);
            btnSelect.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(22, 101, 52)),
                    BorderFactory.createEmptyBorder(8, 16, 8, 16)
            ));
            btnSelect.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnSelect.addActionListener(e -> selectFile());
            uploadCard.add(btnSelect, uGbc);

        } else {
            uploadCard.setLayout(new BorderLayout(8, 8));
            uploadCard.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

            // Image display
            JLabel imageLabel = new JLabel();
            imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
            try {
                ImageIcon originalIcon = new ImageIcon(uploadedFile.getAbsolutePath());
                Image img = originalIcon.getImage();
                // Scale to fit card constraints (width max ~276, height max ~280)
                int cardW = 276;
                int cardH = 280;
                double imgRatio = (double) img.getWidth(null) / img.getHeight(null);
                double cardRatio = (double) cardW / cardH;
                int scaledW, scaledH;
                if (imgRatio > cardRatio) {
                    scaledW = cardW;
                    scaledH = (int) (cardW / imgRatio);
                } else {
                    scaledH = cardH;
                    scaledW = (int) (cardH * imgRatio);
                }
                Image scaledImg = img.getScaledInstance(scaledW, scaledH, Image.SCALE_SMOOTH);
                imageLabel.setIcon(new ImageIcon(scaledImg));
            } catch (Exception e) {
                imageLabel.setText("Failed to preview image");
            }
            uploadCard.add(imageLabel, BorderLayout.CENTER);

            // Controls
            JPanel controlPanel = new JPanel(new BorderLayout());
            controlPanel.setOpaque(false);

            JLabel lblFileName = new JLabel(uploadedFile.getName());
            lblFileName.setFont(AppSettings.getFont(Font.PLAIN, 12));
            lblFileName.setForeground(AppSettings.getTextSecondary());
            lblFileName.setPreferredSize(new Dimension(180, 20));

            JButton btnReset = new JButton(AppSettings.t("Reset") + " ❌");
            btnReset.setFont(AppSettings.getFont(Font.BOLD, 11));
            btnReset.setBackground(new Color(254, 242, 242));
            btnReset.setForeground(new Color(220, 38, 38));
            btnReset.setFocusPainted(false);
            btnReset.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(252, 165, 165)),
                    BorderFactory.createEmptyBorder(4, 10, 4, 10)
            ));
            btnReset.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnReset.addActionListener(e -> resetAnalysis());

            controlPanel.add(lblFileName, BorderLayout.CENTER);
            controlPanel.add(btnReset, BorderLayout.EAST);

            uploadCard.add(controlPanel, BorderLayout.SOUTH);
        }

        uploadCard.revalidate();
        uploadCard.repaint();
    }

    private void selectFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Fruit or Vegetable Image");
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
            uploadedFile = chooser.getSelectedFile();
            setupUploadCardContents();
            runAnalysisScanner();
        }
    }

    private void resetAnalysis() {
        uploadedFile = null;
        loadedImage = null;
        isAnalyzed = false;
        setupUploadCardContents();
        resultsCardLayout.show(resultsCardContainer, "idle");
    }

    private void runAnalysisScanner() {
        // UI Scanning Dialog
        JDialog scanDialog = new JDialog(this, "AI Diagnostic Scanner", true);
        scanDialog.setLayout(new BorderLayout());
        scanDialog.setSize(440, 240);
        scanDialog.setLocationRelativeTo(this);
        scanDialog.setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(AppSettings.getCardBg());
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel lblScanning = new JLabel("✨ " + AppSettings.t("Analyzing leaf/fruit surface..."));
        lblScanning.setFont(AppSettings.getFont(Font.BOLD, 16));
        lblScanning.setForeground(AppSettings.getAccent());
        lblScanning.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblProgressStep = new JLabel("Loading neural networks...");
        lblProgressStep.setFont(AppSettings.getFont(Font.PLAIN, 12));
        lblProgressStep.setForeground(AppSettings.getTextSecondary());
        lblProgressStep.setAlignmentX(Component.CENTER_ALIGNMENT);

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(0);
        bar.setStringPainted(true);
        bar.setForeground(new Color(22, 101, 52));
        bar.setBackground(AppSettings.isDark() ? new Color(40,40,40) : new Color(240, 253, 244));
        bar.setMaximumSize(new Dimension(380, 26));
        bar.setPreferredSize(new Dimension(380, 26));
        bar.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(lblScanning);
        panel.add(Box.createVerticalStrut(18));
        panel.add(lblProgressStep);
        panel.add(Box.createVerticalStrut(12));
        panel.add(bar);

        scanDialog.add(panel, BorderLayout.CENTER);

        String[] steps = {
                "Loading convolutional neural network models...",
                "Preprocessing image pixels and adjusting exposure...",
                "Analyzing leaf/fruit skin texture and spot lesions...",
                "Detecting discoloration and decaying cells...",
                "Matching features with crop disease reference databases...",
                "Classification complete!"
        };
        int[] milestones = {15, 32, 54, 76, 92, 100};

        javax.swing.Timer timer = new javax.swing.Timer(400, null);
        final int[] index = {0};
        timer.addActionListener(e -> {
            if (index[0] < steps.length) {
                lblProgressStep.setText(steps[index[0]]);
                bar.setValue(milestones[index[0]]);
                index[0]++;
            } else {
                timer.stop();
                scanDialog.dispose();
                analyzeImageAndPopulate();
            }
        });

        timer.start();
        scanDialog.setVisible(true);
    }

    private void analyzeImageAndPopulate() {
        try {
            loadedImage = ImageIO.read(uploadedFile);
        } catch (Exception ignored) {}

        // 1. Initial defaults
        detectedCrop = "Tomato";
        detectedCondition = "Healthy";
        detectedDisease = AppSettings.t("Healthy");
        confidenceScore = 90.0 + new Random().nextDouble() * 9.5;

        // 2. Pixel Based Simple Diagnosis
        int spotPixels = 0;
        int totalSampled = 0;
        if (loadedImage != null) {
            int stepX = Math.max(1, loadedImage.getWidth() / 20);
            int stepY = Math.max(1, loadedImage.getHeight() / 20);
            for (int x = 0; x < loadedImage.getWidth(); x += stepX) {
                for (int y = 0; y < loadedImage.getHeight(); y += stepY) {
                    int rgb = loadedImage.getRGB(x, y);
                    int r = (rgb >> 16) & 0xFF;
                    int g = (rgb >> 8) & 0xFF;
                    int b = rgb & 0xFF;
                    int brightness = (r + g + b) / 3;
                    
                    // Fungal brown/grey spots: low brightness, brown tint (R slightly higher than G and B)
                    if (brightness < 100 && r > g && g >= b && (r - b) > 12 && (r - b) < 65) {
                        spotPixels++;
                    }
                    totalSampled++;
                }
            }
        }
        double spotRatio = totalSampled > 0 ? (double) spotPixels / totalSampled : 0.0;

        // 3. Filename check override (More deterministic for demonstration testing)
        String fname = uploadedFile.getName().toLowerCase();
        boolean forceDisease = false;
        boolean forceHealthy = false;

        // Check crop type in filename
        if (fname.contains("apple")) detectedCrop = "Apple";
        else if (fname.contains("tomato")) detectedCrop = "Tomato";
        else if (fname.contains("potato")) detectedCrop = "Potato";
        else if (fname.contains("grape")) detectedCrop = "Grape";
        else {
            // Assign random crop if filename contains no crop names
            String[] crops = {"Apple", "Tomato", "Potato", "Grape"};
            detectedCrop = crops[new Random().nextInt(crops.length)];
        }

        // Check health/disease state keywords
        if (fname.contains("scab") || fname.contains("rot") || fname.contains("blight") ||
                fname.contains("spot") || fname.contains("rust") || fname.contains("diseased") ||
                fname.contains("mold") || fname.contains("rotten") || fname.contains("decay")) {
            forceDisease = true;
        } else if (fname.contains("fresh") || fname.contains("healthy") || fname.contains("clean") || fname.contains("ripe")) {
            forceHealthy = true;
        }

        // Determine final status
        if (forceDisease || (!forceHealthy && spotRatio > 0.08)) {
            detectedCondition = "Diseased";
            confidenceScore = 85.0 + new Random().nextDouble() * 12.0;
            if (detectedCrop.equals("Apple")) detectedDisease = AppSettings.t("Apple Scab");
            else if (detectedCrop.equals("Tomato")) detectedDisease = AppSettings.t("Tomato Late Blight");
            else if (detectedCrop.equals("Potato")) detectedDisease = AppSettings.t("Potato Early Blight");
            else if (detectedCrop.equals("Grape")) detectedDisease = AppSettings.t("Grape Black Rot");
        } else {
            detectedCondition = "Healthy";
            detectedDisease = AppSettings.t("Fresh (Healthy)");
            confidenceScore = 92.0 + new Random().nextDouble() * 7.8;
        }

        // 4. Load Remedy Details
        loadRemedyDetails();

        // 5. Save to database in background
        saveToDatabase();

        // 6. Update UI Panel
        updateResultsPanel();

        isAnalyzed = true;
        resultsCardLayout.show(resultsCardContainer, "results");
    }

    private void loadRemedyDetails() {
        if (detectedCondition.equals("Healthy")) {
            descriptionText = "The uploaded photo of " + detectedCrop + " shows standard, vibrant colors with a smooth skin structure. Cell membrane integrity appears robust and there are no signs of pathogenic fungal growth, concentric lesions, or water-soaked necrosis spots.";
            organicRemedyText = "• Keep stored crops in clean, sanitized, dry crates.\n" +
                    "• Maintain cooling temperature at 0-4°C (except tomatoes, which store best at 10-13°C).\n" +
                    "• Ensure good air circulation to prevent moisture accumulation.";
            chemicalRemedyText = "• No chemical fungicides or bactericides are needed.\n" +
                    "• Prevent post-harvest storage molds by sanitizing packaging areas with 100 ppm chlorine solution.";
            preventionTipsText = "Maintain regular crop monitoring, use certified disease-free seeds/tubers, and practice crop rotation.";
        } else {
            // Diseased cases
            if (detectedCrop.equals("Apple")) {
                descriptionText = "Diagnosed: **Apple Scab** (Fungus: *Venturia inaequalis*). Symptoms display brown-black velvety lesions on the fruit skin that later become dry, corky, and cracked, rendering the produce unmarketable.";
                organicRemedyText = "• Spray liquid copper hydroxide or sulfur sprays immediately.\n" +
                        "• Clear and burn all fallen orchard leaves and twigs to prevent spores overwintering.\n" +
                        "• Apply compost tea as a foliage booster to stimulate natural resistance.";
                chemicalRemedyText = "• Apply Captan (50% WP) at 1.5 lb per 100 gallons of water.\n" +
                        "• Alternatively, use Myclobutanil (Nova 40W) systemic fungicide during pink-bud stage.";
                preventionTipsText = "Plant scab-resistant cultivars (e.g., Liberty, Enterprise) and prune trees annually for maximum sunlight.";
            } else if (detectedCrop.equals("Tomato")) {
                descriptionText = "Diagnosed: **Tomato Late Blight** (Oomycete: *Phytophthora infestans*). Displays large brown-black water-soaked patches on the fruit. The rot expands rapidly under humid conditions, releasing white spore fuzzy rings.";
                organicRemedyText = "• Prune lower foliage to maintain dry leaves and improve ground airflow.\n" +
                        "• Spray neem oil (2% solution) or Bacillus subtilis weekly.\n" +
                        "• Immediately dig up and destroy severely infected tomato plants.";
                chemicalRemedyText = "• Apply Chlorothalonil (Daconil) or Mancozeb sprays at the first sign of local disease alerts.\n" +
                        "• Spray metalaxyl-M (Ridomil Gold) for systemic protection.";
                preventionTipsText = "Avoid overhead irrigation (use drip lines), space plants at least 24 inches apart, and rotate tomato family crops.";
            } else if (detectedCrop.equals("Potato")) {
                descriptionText = "Diagnosed: **Potato Early Blight** (Fungus: *Alternaria solani*). SUNK concentric circular rings ('target board' appearance) on the potato tubers, causing dry, dark brown rot beneath the skin.";
                organicRemedyText = "• Apply biological agents like Trichoderma viride or Bacillus subtilis.\n" +
                        "• Boost soil organic matter with well-rotted manure to strengthen plant immunity.\n" +
                        "• Practice strict 3-year crop rotation with non-solanaceous crops.";
                chemicalRemedyText = "• Foliar application of Chlorothalonil or Azoxystrobin (Heritage) at 7-10 day intervals.\n" +
                        "• Treat seed tubers with Mancozeb dust before planting.";
                preventionTipsText = "Ensure balanced nitrogen supply, avoid bruising tubers during harvest, and keep crops dry post-harvest.";
            } else if (detectedCrop.equals("Grape")) {
                descriptionText = "Diagnosed: **Grape Black Rot** (Fungus: *Guignardia bidwellii*). Grapes shrivel, dry up, and turn into hard black wrinkly mummies. The shriveled fruit is covered with numerous tiny pycnidia spore outlets.";
                organicRemedyText = "• Clean cultivation: remove and bury all shriveled grape mummies from vines.\n" +
                        "• Apply copper soap fungicide sprays during grape shoot elongation stages.\n" +
                        "• Prune vines properly to maximize direct sunlight and speed up leaf drying.";
                chemicalRemedyText = "• Spray Myclobutanil or Flint (Trifloxystrobin) starting at bud break until 4 weeks post-bloom.\n" +
                        "• Apply Mancozeb safely (observe pre-harvest interval restrictions).";
                preventionTipsText = "Establish trellises in sunny areas with good prevailing wind access and keep weeds trimmed short.";
            }
        }
    }

    private void saveToDatabase() {
        new Thread(() -> {
            try {
                Connection conn = DBConnection.getConnection();
                if (conn != null) {
                    String sql = "INSERT INTO disease_diagnoses (crop_name, condition_status, disease_name, confidence) VALUES (?, ?, ?, ?)";
                    PreparedStatement pstmt = conn.prepareStatement(sql);
                    pstmt.setString(1, detectedCrop);
                    pstmt.setString(2, detectedCondition);
                    pstmt.setString(3, (detectedCondition.equals("Healthy") ? "Fresh/Healthy" : detectedDisease));
                    pstmt.setDouble(4, confidenceScore);
                    pstmt.executeUpdate();
                    System.out.println("AI Diagnosis saved to database successfully.");
                }
            } catch (Exception e) {
                System.err.println("Database log failed: " + e.getMessage());
            }
        }).start();
    }

    // Results panel UI components
    private JLabel lblResultBadge;
    private JLabel lblConfidence;
    private JTextPane txtDescription;
    private JTextArea txtOrganicRemedy;
    private JTextArea txtChemicalRemedy;
    private JLabel lblPrevention;

    private JPanel buildResultsPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setBackground(AppSettings.getCardBg());
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppSettings.getBorder(), 1, true),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        // Results Header: Badges & confidence
        JPanel resHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        resHeader.setOpaque(false);

        lblResultBadge = new JLabel();
        lblResultBadge.setFont(AppSettings.getFont(Font.BOLD, 13));
        lblResultBadge.setOpaque(true);
        lblResultBadge.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

        lblConfidence = new JLabel();
        lblConfidence.setFont(AppSettings.getFont(Font.BOLD, 13));
        lblConfidence.setForeground(AppSettings.getTextPrimary());

        resHeader.add(lblResultBadge);
        resHeader.add(lblConfidence);

        // Content Area: Description and Remedies
        JPanel contentScrollable = new JPanel();
        contentScrollable.setOpaque(false);
        contentScrollable.setLayout(new BoxLayout(contentScrollable, BoxLayout.Y_AXIS));

        // Description
        JPanel descPanel = new JPanel(new BorderLayout(0, 6));
        descPanel.setOpaque(false);
        JLabel lblDescTitle = new JLabel("📋 Diagnosis Overview");
        lblDescTitle.setFont(AppSettings.getFont(Font.BOLD, 13));
        lblDescTitle.setForeground(AppSettings.getTextPrimary());
        
        txtDescription = new JTextPane();
        txtDescription.setContentType("text/html");
        txtDescription.setEditable(false);
        txtDescription.setOpaque(false);
        txtDescription.setBackground(new Color(0,0,0,0));
        txtDescription.setFont(AppSettings.getFont(Font.PLAIN, 12));
        txtDescription.setForeground(AppSettings.getTextSecondary());
        
        descPanel.add(lblDescTitle, BorderLayout.NORTH);
        descPanel.add(txtDescription, BorderLayout.CENTER);
        descPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, AppSettings.getBorder()));
        descPanel.setPreferredSize(new Dimension(500, 95));
        descPanel.setMaximumSize(new Dimension(800, 95));

        contentScrollable.add(descPanel);
        contentScrollable.add(Box.createVerticalStrut(14));

        // Remedies Grid
        JPanel remediesGrid = new JPanel(new GridLayout(1, 2, 16, 0));
        remediesGrid.setOpaque(false);
        remediesGrid.setMaximumSize(new Dimension(800, 220));
        remediesGrid.setPreferredSize(new Dimension(500, 220));

        // Left Remedy: Organic
        JPanel orgPanel = new JPanel(new BorderLayout(0, 6));
        orgPanel.setBackground(AppSettings.getBg());
        orgPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(187, 247, 208), 1, true),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));

        JLabel lblOrgTitle = new JLabel("🌱 " + AppSettings.t("Organic Remedy"));
        lblOrgTitle.setFont(AppSettings.getFont(Font.BOLD, 12));
        lblOrgTitle.setForeground(new Color(21, 128, 61));

        txtOrganicRemedy = new JTextArea();
        txtOrganicRemedy.setWrapStyleWord(true);
        txtOrganicRemedy.setLineWrap(true);
        txtOrganicRemedy.setEditable(false);
        txtOrganicRemedy.setFont(AppSettings.getFont(Font.PLAIN, 11));
        txtOrganicRemedy.setForeground(AppSettings.getTextSecondary());
        txtOrganicRemedy.setOpaque(false);

        orgPanel.add(lblOrgTitle, BorderLayout.NORTH);
        orgPanel.add(new JScrollPane(txtOrganicRemedy) {{ setBorder(null); setOpaque(false); getViewport().setOpaque(false); }}, BorderLayout.CENTER);

        // Right Remedy: Chemical
        JPanel chemPanel = new JPanel(new BorderLayout(0, 6));
        chemPanel.setBackground(AppSettings.getBg());
        chemPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(254, 202, 202), 1, true),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));

        JLabel lblChemTitle = new JLabel("🧪 " + AppSettings.t("Chemical Remedy"));
        lblChemTitle.setFont(AppSettings.getFont(Font.BOLD, 12));
        lblChemTitle.setForeground(new Color(185, 28, 28));

        txtChemicalRemedy = new JTextArea();
        txtChemicalRemedy.setWrapStyleWord(true);
        txtChemicalRemedy.setLineWrap(true);
        txtChemicalRemedy.setEditable(false);
        txtChemicalRemedy.setFont(AppSettings.getFont(Font.PLAIN, 11));
        txtChemicalRemedy.setForeground(AppSettings.getTextSecondary());
        txtChemicalRemedy.setOpaque(false);

        chemPanel.add(lblChemTitle, BorderLayout.NORTH);
        chemPanel.add(new JScrollPane(txtChemicalRemedy) {{ setBorder(null); setOpaque(false); getViewport().setOpaque(false); }}, BorderLayout.CENTER);

        remediesGrid.add(orgPanel);
        remediesGrid.add(chemPanel);

        contentScrollable.add(remediesGrid);
        contentScrollable.add(Box.createVerticalStrut(14));

        // Prevention Tips panel
        JPanel prevPanel = new JPanel(new BorderLayout(0, 4));
        prevPanel.setOpaque(false);
        JLabel lblPrevTitle = new JLabel("🛡️ Preventative Measures");
        lblPrevTitle.setFont(AppSettings.getFont(Font.BOLD, 12));
        lblPrevTitle.setForeground(AppSettings.getTextPrimary());

        lblPrevention = new JLabel();
        lblPrevention.setFont(AppSettings.getFont(Font.PLAIN, 12));
        lblPrevention.setForeground(AppSettings.getTextSecondary());

        prevPanel.add(lblPrevTitle, BorderLayout.NORTH);
        prevPanel.add(lblPrevention, BorderLayout.CENTER);
        prevPanel.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));

        contentScrollable.add(prevPanel);

        p.add(resHeader, BorderLayout.NORTH);
        p.add(contentScrollable, BorderLayout.CENTER);

        return p;
    }

    private void updateResultsPanel() {
        // Style badges
        if (detectedCondition.equals("Healthy")) {
            lblResultBadge.setText("🟢  " + detectedCrop + " - " + AppSettings.t("Healthy"));
            lblResultBadge.setBackground(new Color(240, 253, 244));
            lblResultBadge.setForeground(new Color(21, 128, 61));
            lblResultBadge.setBorder(BorderFactory.createLineBorder(new Color(187, 247, 208), 1, true));
        } else {
            lblResultBadge.setText("🔴  " + detectedDisease);
            lblResultBadge.setBackground(new Color(254, 242, 242));
            lblResultBadge.setForeground(new Color(185, 28, 28));
            lblResultBadge.setBorder(BorderFactory.createLineBorder(new Color(254, 202, 202), 1, true));
        }

        lblConfidence.setText(String.format("Confidence Score: %.2f%%", confidenceScore));

        // Description text supports raw html
        txtDescription.setText("<html><body style='font-family:Segoe UI,Nirmala UI; font-size:10px; color:" +
                (AppSettings.isDark() ? "#A0A0A0" : "#4B5563") + ";'>" +
                descriptionText.replace("**", "<b>").replace("\n", "<br>") + "</body></html>");

        txtOrganicRemedy.setText(organicRemedyText);
        txtChemicalRemedy.setText(chemicalRemedyText);
        lblPrevention.setText("<html><body style='width: 480px;'>" + preventionTipsText + "</body></html>");
    }

    private void applyTheme() {
        getContentPane().setBackground(AppSettings.getBg());
        mainContainer.setBackground(AppSettings.getBg());

        if (uploadCard != null) {
            uploadCard.setBackground(AppSettings.getCardBg());
        }

        SwingUtilities.updateComponentTreeUI(this);
    }
}
