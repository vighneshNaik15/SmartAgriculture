import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ReportUI extends JFrame {

    private JTable reportTable;
    private DefaultTableModel tableModel;
    private JPanel summaryPanel;
    private int userId; private String role;

    public ReportUI(int userId, String role) {
        this.userId = userId; this.role = role;
        setTitle("Reports");
        setSize(1000, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initComponents();
        loadReports();
        buildSummary();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(new Color(249, 250, 251));

        add(CropManagementUI.makeHeader("📊  Report Module", "Generate and view your farming performance reports"), BorderLayout.NORTH);

        // Summary cards panel
        summaryPanel = new JPanel(new GridLayout(1, 4, 14, 0));
        summaryPanel.setBackground(new Color(249, 250, 251));
        summaryPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 12, 20));

        // Table
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(new Color(249, 250, 251));
        tablePanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 16, 20));

        JLabel lblHead = new JLabel("Report History");
        lblHead.setFont(AppSettings.getFont(Font.BOLD, 14));
        lblHead.setForeground(new Color(17, 24, 39));
        lblHead.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        String[] cols = {"ID", "Farmer ID", "Total Crops", "Total Production", "Est. Profit (₹)", "Report Date"};
        tableModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        reportTable = new JTable(tableModel);
        CropManagementUI.styleTable(reportTable);
        reportTable.getColumnModel().getColumn(0).setMaxWidth(40);

        JScrollPane scroll = new JScrollPane(reportTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235)));
        scroll.getViewport().setBackground(Color.WHITE);

        tablePanel.add(lblHead, BorderLayout.NORTH);
        tablePanel.add(scroll, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(229, 231, 235)));

        JButton btnGenerate = makeBtn("📋 Generate Report", new Color(22, 101, 52));
        JButton btnRefresh = makeBtn("🔄 Refresh", new Color(37, 99, 235));
        JButton btnDelete = makeBtn("🗑 Delete", new Color(220, 38, 38));

        btnPanel.add(btnGenerate); btnPanel.add(btnRefresh); btnPanel.add(btnDelete);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(new Color(249, 250, 251));
        centerPanel.add(summaryPanel, BorderLayout.NORTH);
        centerPanel.add(tablePanel, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        btnGenerate.addActionListener(e -> generateReport());
        btnRefresh.addActionListener(e -> { loadReports(); buildSummary(); });
        btnDelete.addActionListener(e -> deleteReport());
    }

    private void buildSummary() {
        summaryPanel.removeAll();
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps;
            ResultSet rs;

            ps = conn.prepareStatement("SELECT COUNT(*) FROM crops WHERE farmer_id=?"); ps.setInt(1, userId);
            rs = ps.executeQuery(); int crops = rs.next() ? rs.getInt(1) : 0;

            ps = conn.prepareStatement("SELECT COUNT(*) FROM reports WHERE farmer_id=?"); ps.setInt(1, userId);
            rs = ps.executeQuery(); int reports = rs.next() ? rs.getInt(1) : 0;

            ps = conn.prepareStatement("SELECT SUM(estimated_profit) FROM reports WHERE farmer_id=?"); ps.setInt(1, userId);
            rs = ps.executeQuery(); double profit = rs.next() ? rs.getDouble(1) : 0;

            rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM equipment WHERE availability='Available'");
            int equip = rs.next() ? rs.getInt(1) : 0;

            summaryPanel.add(makeStatCard("Total Crops", String.valueOf(crops), "🌾", new Color(22, 101, 52)));
            summaryPanel.add(makeStatCard("Reports", String.valueOf(reports), "📊", new Color(37, 99, 235)));
            summaryPanel.add(makeStatCard("Est. Profit", "₹" + String.format("%.0f", profit), "💰", new Color(180, 83, 9)));
            summaryPanel.add(makeStatCard("Equipment", String.valueOf(equip), "🚜", new Color(124, 58, 237)));
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        summaryPanel.revalidate(); summaryPanel.repaint();
    }

    private JPanel makeStatCard(String title, String value, String icon, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 235)),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));

        JLabel lblIcon = new JLabel(icon); lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
        JLabel lblVal = new JLabel(value); lblVal.setFont(AppSettings.getFont(Font.BOLD, 24)); lblVal.setForeground(color);
        JLabel lblTitle = new JLabel(title); lblTitle.setFont(AppSettings.getFont(Font.PLAIN, 12)); lblTitle.setForeground(new Color(107, 114, 128));

        JPanel text = new JPanel(); text.setOpaque(false); text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(lblTitle); text.add(lblVal);

        JPanel strip = new JPanel(); strip.setBackground(color); strip.setPreferredSize(new Dimension(4, 10));
        card.add(strip, BorderLayout.WEST); card.add(lblIcon, BorderLayout.EAST); card.add(text, BorderLayout.CENTER);
        return card;
    }

    private void loadReports() {
        tableModel.setRowCount(0);
        try {
            Connection conn = DBConnection.getConnection();
            String sql = role.equals("admin")
                    ? "SELECT id, farmer_id, total_crops, total_production, estimated_profit, report_date FROM reports ORDER BY report_date DESC"
                    : "SELECT id, farmer_id, total_crops, total_production, estimated_profit, report_date FROM reports WHERE farmer_id=? ORDER BY report_date DESC";
            PreparedStatement ps = conn.prepareStatement(sql);
            if (!role.equals("admin")) ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{rs.getInt("id"), rs.getInt("farmer_id"), rs.getInt("total_crops"),
                        rs.getString("total_production"), "₹" + rs.getDouble("estimated_profit"), rs.getString("report_date")});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void generateReport() {
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM crops WHERE farmer_id=?");
            ps.setInt(1, userId); ResultSet rs = ps.executeQuery();
            int totalCrops = rs.next() ? rs.getInt(1) : 0;
            String totalProduction = (totalCrops * 25) + " quintals (estimated)";

            ps = conn.prepareStatement("SELECT c.crop_name, m.current_price FROM crops c LEFT JOIN market_prices m ON c.crop_name=m.crop_name WHERE c.farmer_id=?");
            ps.setInt(1, userId); rs = ps.executeQuery();
            double profit = 0;
            while (rs.next()) { double p = rs.getDouble("current_price"); profit += (p > 0 ? p : 2000) * 25; }

            ps = conn.prepareStatement("INSERT INTO reports (farmer_id, total_crops, total_production, estimated_profit) VALUES (?,?,?,?)");
            ps.setInt(1, userId); ps.setInt(2, totalCrops); ps.setString(3, totalProduction); ps.setDouble(4, profit);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,
                    "Report generated!\nCrops: " + totalCrops + "\nProduction: " + totalProduction + "\nProfit: ₹" + String.format("%.2f", profit),
                    "Report Generated", JOptionPane.INFORMATION_MESSAGE);
            loadReports(); buildSummary();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteReport() {
        int row = reportTable.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a report to delete."); return; }
        int id = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        if (JOptionPane.showConfirmDialog(this, "Delete this report?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                PreparedStatement ps = DBConnection.getConnection().prepareStatement("DELETE FROM reports WHERE id=?");
                ps.setInt(1, id); ps.executeUpdate(); loadReports(); buildSummary();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JButton makeBtn(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(AppSettings.getFont(Font.BOLD, 13)); btn.setBackground(color); btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false); btn.setBorderPainted(false); btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(180, 36));
        return btn;
    }
}

