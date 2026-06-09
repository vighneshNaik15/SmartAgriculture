import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;

public class WeatherUI extends JFrame {

    private static final String API_KEY = "c83306e3618a3c4aa1e0538d72072806";
    private static final String API_URL = "https://api.openweathermap.org/data/2.5/weather?q=%s&appid=%s&units=metric";

    private JTextField txtSearch;
    private JPanel resultCard, cardsPanel;
    private DefaultTableModel tableModel;
    private JLabel lblStatus;

    private static final String[] DEFAULT_CITIES = {
        "Mumbai","Delhi","Bangalore","Chennai","Kolkata","Hyderabad","Pune","Jaipur","Lucknow","Ahmedabad"
    };

    private static final Object[][] STATIC_DATA = {
        {"Punjab",       "32 C","65%","20%","Partly Cloudy","Wheat, Mustard"},
        {"Maharashtra",  "38 C","55%","10%","Sunny",        "Cotton, Soybean"},
        {"West Bengal",  "28 C","85%","70%","Rainy",        "Rice, Jute"},
        {"Rajasthan",    "42 C","30%","5%", "Hot and Dry",  "Bajra, Moth Bean"},
        {"Uttar Pradesh","30 C","70%","35%","Cloudy",       "Wheat, Sugarcane"},
        {"Karnataka",    "29 C","75%","45%","Moderate",     "Ragi, Maize"},
        {"Gujarat",      "36 C","50%","15%","Sunny",        "Cotton, Groundnut"},
        {"Tamil Nadu",   "31 C","80%","55%","Humid",        "Rice, Banana"},
        {"Haryana",      "31 C","62%","22%","Clear",        "Wheat, Paddy"},
        {"Bihar",        "34 C","72%","40%","Partly Cloudy","Rice, Maize"},
    };

    public WeatherUI() {
        setTitle("Weather Information");
        setSize(1050, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBackground(Color.WHITE);
        initComponents();
        loadDefault();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        JPanel header = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0,0,new Color(22,101,52),getWidth(),0,new Color(21,128,61));
                g2.setPaint(gp); g2.fillRect(0,0,getWidth(),getHeight());
            }
        };
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(18,28,18,28));

        JLabel lblTitle = new JLabel("Weather Information - Live Data");
        lblTitle.setFont(AppSettings.getFont(Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel("Search any city worldwide for live temperature, humidity and farming advice");
        lblSub.setFont(AppSettings.getFont(Font.PLAIN, 13));
        lblSub.setForeground(new Color(187,247,208));
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        searchRow.setOpaque(false);
        searchRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtSearch = new JTextField(28);
        txtSearch.setFont(AppSettings.getFont(Font.PLAIN, 14));
        txtSearch.setPreferredSize(new Dimension(380, 42));
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(134,239,172)),
                BorderFactory.createEmptyBorder(8,14,8,14)));
        txtSearch.setBackground(Color.WHITE);

        JButton btnSearch = new JButton("Search");
        btnSearch.setFont(AppSettings.getFont(Font.BOLD, 13));
        btnSearch.setBackground(new Color(255,193,7));
        btnSearch.setForeground(new Color(17,24,39));
        btnSearch.setFocusPainted(false); btnSearch.setBorderPainted(false);
        btnSearch.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSearch.setPreferredSize(new Dimension(110, 42));

        lblStatus = new JLabel("  ");
        lblStatus.setFont(AppSettings.getFont(Font.ITALIC, 12));
        lblStatus.setForeground(new Color(187,247,208));

        searchRow.add(txtSearch); searchRow.add(btnSearch);
        searchRow.add(Box.createHorizontalStrut(10)); searchRow.add(lblStatus);

        header.add(lblTitle); header.add(Box.createVerticalStrut(4));
        header.add(lblSub);   header.add(Box.createVerticalStrut(12));
        header.add(searchRow);

        resultCard = new JPanel(new BorderLayout());
        resultCard.setBackground(new Color(240,253,244));
        resultCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(134,239,172)),
                BorderFactory.createEmptyBorder(16,20,16,20)));
        resultCard.setVisible(false);

        JPanel resultWrapper = new JPanel(new BorderLayout());
        resultWrapper.setBackground(Color.WHITE);
        resultWrapper.setBorder(BorderFactory.createEmptyBorder(12,20,0,20));
        resultWrapper.add(resultCard, BorderLayout.CENTER);

        cardsPanel = new JPanel(new GridLayout(0,5,12,12));
        cardsPanel.setBackground(Color.WHITE);
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(16,20,12,20));

        String[] cols = {"City","Temperature","Feels Like","Humidity","Wind (m/s)","Condition","Crop Advice"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r,int c){return false;}
        };
        JTable table = new JTable(tableModel);
        CropManagementUI.styleTable(table);
        table.setRowHeight(30);

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createLineBorder(new Color(229,231,235)));
        tableScroll.getViewport().setBackground(Color.WHITE);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createEmptyBorder(0,20,16,20));
        JLabel lblTbl = new JLabel("Weather Data Table");
        lblTbl.setFont(AppSettings.getFont(Font.BOLD, 14));
        lblTbl.setForeground(new Color(17,24,39));
        lblTbl.setBorder(BorderFactory.createEmptyBorder(8,0,8,0));
        tablePanel.add(lblTbl, BorderLayout.NORTH);
        tablePanel.add(tableScroll, BorderLayout.CENTER);

        JPanel notePanel = new JPanel(new FlowLayout(FlowLayout.LEFT,16,8));
        notePanel.setBackground(new Color(240,253,244));
        notePanel.setBorder(BorderFactory.createMatteBorder(1,0,0,0,new Color(134,239,172)));
        JLabel note = new JLabel("Live weather powered by OpenWeatherMap API. Search any city worldwide.");
        note.setFont(AppSettings.getFont(Font.ITALIC, 12));
        note.setForeground(new Color(22,101,52));
        notePanel.add(note);

        JPanel scrollContent = new JPanel();
        scrollContent.setLayout(new BoxLayout(scrollContent, BoxLayout.Y_AXIS));
        scrollContent.setBackground(Color.WHITE);
        scrollContent.add(resultWrapper);
        scrollContent.add(cardsPanel);
        scrollContent.add(tablePanel);

        JScrollPane mainScroll = new JScrollPane(scrollContent);
        mainScroll.setBorder(null);
        mainScroll.getVerticalScrollBar().setUnitIncrement(16);
        mainScroll.getViewport().setBackground(Color.WHITE);

        add(header, BorderLayout.NORTH);
        add(mainScroll, BorderLayout.CENTER);
        add(notePanel, BorderLayout.SOUTH);

        btnSearch.addActionListener(e -> searchWeather());
        txtSearch.addActionListener(e -> searchWeather());
    }

    private void loadDefault() {
        lblStatus.setText("Loading live data...");
        new Thread(() -> {
            for (String city : DEFAULT_CITIES) {
                String[] d = fetchWeather(city);
                if (d != null) {
                    SwingUtilities.invokeLater(() -> {
                        cardsPanel.add(makeLiveCard(d));
                        tableModel.addRow(new Object[]{d[0],d[1]+" C",d[2]+" C",d[3]+"%",d[4],d[5],getCropAdvice(d[5],d[3])});
                        cardsPanel.revalidate(); cardsPanel.repaint();
                    });
                }
                try { Thread.sleep(300); } catch (Exception ignored) {}
            }
            SwingUtilities.invokeLater(() -> lblStatus.setText("Loaded"));
        }).start();
    }

    private void searchWeather() {
        String city = txtSearch.getText().trim();
        if (city.isEmpty()) return;
        lblStatus.setText("Searching...");
        resultCard.setVisible(false);
        new Thread(() -> {
            String[] d = fetchWeather(city);
            SwingUtilities.invokeLater(() -> {
                if (d != null) { showResult(d); lblStatus.setText("Found: " + d[0]); }
                else { showError("City not found: " + city); lblStatus.setText("Not found"); }
            });
        }).start();
    }

    private String[] fetchWeather(String city) {
        try {
            String urlStr = String.format(API_URL, URLEncoder.encode(city,"UTF-8"), API_KEY);
            HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(6000); conn.setReadTimeout(6000);
            if (conn.getResponseCode() != 200) return null;
            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder sb = new StringBuilder(); String line;
            while ((line = br.readLine()) != null) sb.append(line);
            br.close();
            String json = sb.toString();
            String name    = extract(json, "\"name\"");
            String temp    = round(extract(json, "\"temp\""));
            String feels   = round(extract(json, "\"feels_like\""));
            String hum     = extract(json, "\"humidity\"");
            String wind    = extract(json, "\"speed\"");
            String main    = extract(json, "\"main\"");
            String desc    = extract(json, "\"description\"");
            String country = extract(json, "\"country\"");
            return new String[]{name, temp, feels, hum, wind, main, country, desc};
        } catch (Exception e) { return null; }
    }

    private String extract(String json, String key) {
        try {
            int i = json.indexOf(key); if (i < 0) return "N/A";
            int c = json.indexOf(":", i) + 1;
            while (c < json.length() && json.charAt(c) == ' ') c++;
            if (json.charAt(c) == '"') {
                int s = c+1, e = json.indexOf('"', s); return json.substring(s, e);
            } else {
                int e = c;
                while (e < json.length() && json.charAt(e) != ',' && json.charAt(e) != '}') e++;
                return json.substring(c, e).trim();
            }
        } catch (Exception e) { return "N/A"; }
    }

    private String round(String val) {
        try { return String.valueOf(Math.round(Double.parseDouble(val))); } catch (Exception e) { return val; }
    }

    private void showResult(String[] d) {
        resultCard.removeAll();
        resultCard.setBackground(new Color(240,253,244));
        resultCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(134,239,172)),
                BorderFactory.createEmptyBorder(16,20,16,20)));

        JPanel left = new JPanel(); left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        JLabel lCity = new JLabel(d[0] + ", " + d[6]);
        lCity.setFont(AppSettings.getFont(Font.BOLD, 20)); lCity.setForeground(new Color(17,24,39));
        JLabel lTemp = new JLabel(d[1] + " C");
        lTemp.setFont(AppSettings.getFont(Font.BOLD, 52)); lTemp.setForeground(new Color(22,101,52));
        JLabel lDesc = new JLabel(d[7]);
        lDesc.setFont(AppSettings.getFont(Font.PLAIN, 15)); lDesc.setForeground(new Color(75,85,99));
        left.add(lCity); left.add(Box.createVerticalStrut(4)); left.add(lTemp); left.add(lDesc);

        JPanel right = new JPanel(new GridLayout(2,2,14,10)); right.setOpaque(false);
        right.add(detailBox("Feels Like",  d[2]+" C",               new Color(220,38,38)));
        right.add(detailBox("Humidity",    d[3]+"%",                new Color(37,99,235)));
        right.add(detailBox("Wind Speed",  d[4]+" m/s",             new Color(3,105,161)));
        right.add(detailBox("Crop Advice", getCropAdvice(d[5],d[3]),new Color(22,101,52)));

        resultCard.add(left, BorderLayout.WEST);
        resultCard.add(right, BorderLayout.CENTER);
        resultCard.setVisible(true);
        resultCard.revalidate(); resultCard.repaint();
    }

    private void showError(String msg) {
        resultCard.removeAll();
        resultCard.setBackground(new Color(255,241,242));
        resultCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(252,165,165)),
                BorderFactory.createEmptyBorder(14,20,14,20)));
        JLabel lbl = new JLabel(msg);
        lbl.setFont(AppSettings.getFont(Font.PLAIN, 14)); lbl.setForeground(new Color(185,28,28));
        resultCard.add(lbl);
        resultCard.setVisible(true); resultCard.revalidate(); resultCard.repaint();
    }

    private JPanel makeLiveCard(String[] d) {
        JPanel card = new JPanel(new BorderLayout(0,4));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229,231,235)),
                BorderFactory.createEmptyBorder(12,12,12,12)));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel lCity = new JLabel(d[0]); lCity.setFont(AppSettings.getFont(Font.BOLD,13)); lCity.setForeground(new Color(17,24,39));
        JLabel lCond = new JLabel(d[5], SwingConstants.CENTER); lCond.setFont(AppSettings.getFont(Font.BOLD,12)); lCond.setForeground(new Color(37,99,235));
        JLabel lTemp = new JLabel(d[1]+" C", SwingConstants.CENTER); lTemp.setFont(AppSettings.getFont(Font.BOLD,22)); lTemp.setForeground(new Color(220,38,38));
        JLabel lHum  = new JLabel("Humidity: "+d[3]+"%  Wind: "+d[4]+"m/s", SwingConstants.CENTER); lHum.setFont(AppSettings.getFont(Font.PLAIN,10)); lHum.setForeground(new Color(107,114,128));
        JLabel lCrop = new JLabel(getCropAdvice(d[5],d[3]), SwingConstants.CENTER); lCrop.setFont(AppSettings.getFont(Font.PLAIN,10)); lCrop.setForeground(new Color(22,101,52));

        JPanel center = new JPanel(new GridLayout(4,1,0,2)); center.setOpaque(false);
        center.add(lCond); center.add(lTemp); center.add(lHum); center.add(lCrop);
        card.add(lCity, BorderLayout.NORTH); card.add(center, BorderLayout.CENTER);

        card.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                card.setBackground(new Color(240,253,244));
                card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(134,239,172)),BorderFactory.createEmptyBorder(12,12,12,12)));
            }
            public void mouseExited(MouseEvent e) {
                card.setBackground(Color.WHITE);
                card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(229,231,235)),BorderFactory.createEmptyBorder(12,12,12,12)));
            }
            public void mouseClicked(MouseEvent e) { showResult(d); }
        });
        return card;
    }

    private JPanel detailBox(String label, String value, Color color) {
        JPanel box = new JPanel(new BorderLayout()); box.setBackground(Color.WHITE);
        box.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(229,231,235)),BorderFactory.createEmptyBorder(10,12,10,12)));
        JLabel lbl = new JLabel(label); lbl.setFont(AppSettings.getFont(Font.PLAIN,11)); lbl.setForeground(new Color(107,114,128));
        JLabel val = new JLabel(value); val.setFont(AppSettings.getFont(Font.BOLD,14)); val.setForeground(color);
        JPanel t = new JPanel(new GridLayout(2,1,0,2)); t.setOpaque(false); t.add(lbl); t.add(val);
        box.add(t); return box;
    }

    private String getCropAdvice(String condition, String humidity) {
        if (condition == null) return "General crops";
        String c = condition.toLowerCase();
        if (c.contains("rain")||c.contains("drizzle")) return "Rice, Jute, Tea";
        if (c.contains("clear"))  return "Cotton, Groundnut";
        if (c.contains("cloud"))  return "Wheat, Maize";
        if (c.contains("snow"))   return "Barley, Pea";
        if (c.contains("thunder")) return "Avoid sowing";
        try {
            int h = Integer.parseInt(humidity.replace("%","").trim());
            if (h > 75) return "Rice, Sugarcane";
            if (h < 40) return "Bajra, Mustard";
        } catch (Exception ignored) {}
        return "Wheat, Soybean";
    }
}
