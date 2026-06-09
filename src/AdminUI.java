import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class AdminUI extends JFrame {

    private JTabbedPane tabbedPane;
    private JTable farmersTable, allCropsTable;
    private DefaultTableModel farmersModel, allCropsModel;
    private JPanel statsPanel;

    public AdminUI() {
        setTitle("Admin Panel");
        setSize(1000, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(new Color(249, 250, 251));

        add(CropManagementUI.makeHeader("⚙  Admin Control Panel", "Manage farmers, crops, and system data"), BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(AppSettings.getFont(Font.BOLD, 13));
        tabbedPane.setBackground(new Color(249, 250, 251));
        tabbedPane.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        tabbedPane.addTab("👨‍🌾  Manage Farmers", createFarmersTab());
        tabbedPane.addTab("🌾  All Crop Records", createAllCropsTab());
        tabbedPane.addTab("📊  System Statistics", createStatsTab());

        add(tabbedPane, BorderLayout.CENTER);

        loadFarmers();
        loadAllCrops();
        loadStats();
    }

    private JPanel createFarmersTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(249, 250, 251));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        String[] cols = {"ID", "Username", "Full Name", "Phone", "Role", "Registered"};
        farmersModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        farmersTable = new JTable(farmersModel);
        CropManagementUI.styleTable(farmersTable);
        farmersTable.getColumnModel().getColumn(0).setMaxWidth(40);

        JScrollPane scroll = new JScrollPane(farmersTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235)));
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(229, 231, 235)));

        JButton btnRefresh = makeBtn("🔄 Refresh", new Color(37, 99, 235));
        JButton btnDelete = makeBtn("🗑 Delete Farmer", new Color(220, 38, 38));
        JButton btnToggle = makeBtn("🔄 Toggle Role", new Color(124, 58, 237));

        btnPanel.add(btnRefresh); btnPanel.add(btnDelete); btnPanel.add(btnToggle);

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> loadFarmers());
        btnDelete.addActionListener(e -> deleteFarmer());
        btnToggle.addActionListener(e -> toggleRole());
        return panel;
    }

    private JPanel createAllCropsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(249, 250, 251));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        String[] cols = {"ID", "Crop Name", "Season", "Fertilizer", "Water Req.", "Yield", "Farmer ID"};
        allCropsModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        allCropsTable = new JTable(allCropsModel);
        CropManagementUI.styleTable(allCropsTable);
        allCropsTable.getColumnModel().getColumn(0).setMaxWidth(40);

        JScrollPane scroll = new JScrollPane(allCropsTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235)));
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(229, 231, 235)));

        JButton btnRefresh = makeBtn("🔄 Refresh", new Color(37, 99, 235));
        JButton btnDelete = makeBtn("🗑 Delete Crop", new Color(220, 38, 38));
        btnPanel.add(btnRefresh); btnPanel.add(btnDelete);

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> loadAllCrops());
        btnDelete.addActionListener(e -> deleteSelectedCrop());
        return panel;
    }

    private JPanel createStatsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(249, 250, 251));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        statsPanel = new JPanel(new GridLayout(3, 4, 14, 14));
        statsPanel.setBackground(new Color(249, 250, 251));

        JScrollPane scroll = new JScrollPane(statsPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(new Color(249, 250, 251));

        JButton btnRefresh = makeBtn("🔄 Refresh Stats", new Color(22, 101, 52));
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btnPanel.setBackground(new Color(249, 250, 251));
        btnPanel.add(btnRefresh);

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> loadStats());
        return panel;
    }

    private void loadFarmers() {
        farmersModel.setRowCount(0);
        try {
            Connection conn = DBConnection.getConnection();
            ResultSet rs = conn.createStatement().executeQuery(
                    "SELECT id, username, full_name, phone, role, created_at FROM users ORDER BY role, id");
            while (rs.next()) {
                farmersModel.addRow(new Object[]{rs.getInt("id"), rs.getString("username"), rs.getString("full_name"),
                        rs.getString("phone"), rs.getString("role"), rs.getString("created_at")});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadAllCrops() {
        allCropsModel.setRowCount(0);
        try {
            Connection conn = DBConnection.getConnection();
            ResultSet rs = conn.createStatement().executeQuery(
                    "SELECT id, crop_name, season, fertilizer_used, water_requirement, expected_yield, farmer_id FROM crops ORDER BY id DESC");
            while (rs.next()) {
                allCropsModel.addRow(new Object[]{rs.getInt("id"), rs.getString("crop_name"), rs.getString("season"),
                        rs.getString("fertilizer_used"), rs.getString("water_requirement"), rs.getString("expected_yield"), rs.getInt("farmer_id")});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadStats() {
        statsPanel.removeAll();
        Color[] colors = {new Color(22,101,52), new Color(37,99,235), new Color(220,38,38), new Color(124,58,237),
                          new Color(180,83,9), new Color(3,105,161), new Color(157,23,77), new Color(6,95,70)};
        String[][] queries = {
            {"Total Users",       "SELECT COUNT(*) FROM users",                                    "👥"},
            {"Total Farmers",     "SELECT COUNT(*) FROM users WHERE role='farmer'",                "👨‍🌾"},
            {"Total Admins",      "SELECT COUNT(*) FROM users WHERE role='admin'",                 "⚙"},
            {"Total Crops",       "SELECT COUNT(*) FROM crops",                                    "🌾"},
            {"Total Equipment",   "SELECT COUNT(*) FROM equipment",                                "🚜"},
            {"Available Equip.",  "SELECT COUNT(*) FROM equipment WHERE availability='Available'", "✅"},
            {"Market Items",      "SELECT COUNT(*) FROM market_prices",                            "📈"},
            {"Total Reports",     "SELECT COUNT(*) FROM reports",                                  "📊"}
        };
        try {
            Connection conn = DBConnection.getConnection();
            for (int i = 0; i < queries.length; i++) {
                ResultSet rs = conn.createStatement().executeQuery(queries[i][1]);
                String val = rs.next() ? String.valueOf(rs.getInt(1)) : "0";
                statsPanel.add(makeStatCard(queries[i][0], val, queries[i][2], colors[i % colors.length]));
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        statsPanel.revalidate(); statsPanel.repaint();
    }

    private JPanel makeStatCard(String title, String value, String icon, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 235)),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

        JLabel lblIcon = new JLabel(icon); lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        JLabel lblVal = new JLabel(value); lblVal.setFont(AppSettings.getFont(Font.BOLD, 26)); lblVal.setForeground(color);
        JLabel lblTitle = new JLabel(title); lblTitle.setFont(AppSettings.getFont(Font.PLAIN, 11)); lblTitle.setForeground(new Color(107, 114, 128));

        JPanel text = new JPanel(); text.setOpaque(false); text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(lblTitle); text.add(lblVal);

        JPanel strip = new JPanel(); strip.setBackground(color); strip.setPreferredSize(new Dimension(4, 10));
        card.add(strip, BorderLayout.WEST); card.add(lblIcon, BorderLayout.EAST); card.add(text, BorderLayout.CENTER);
        return card;
    }

    private void deleteFarmer() {
        int row = farmersTable.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a farmer to delete."); return; }
        String username = farmersModel.getValueAt(row, 1).toString();
        if (username.equals("admin")) { JOptionPane.showMessageDialog(this, "Cannot delete default admin.", "Error", JOptionPane.ERROR_MESSAGE); return; }
        int id = Integer.parseInt(farmersModel.getValueAt(row, 0).toString());
        if (JOptionPane.showConfirmDialog(this, "Delete farmer '" + username + "'?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                Connection conn = DBConnection.getConnection();
                conn.createStatement().executeUpdate("DELETE FROM crops WHERE farmer_id=" + id);
                conn.createStatement().executeUpdate("DELETE FROM reports WHERE farmer_id=" + id);
                PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE id=?");
                ps.setInt(1, id); ps.executeUpdate();
                loadFarmers(); loadAllCrops();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void toggleRole() {
        int row = farmersTable.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a user."); return; }
        int id = Integer.parseInt(farmersModel.getValueAt(row, 0).toString());
        String newRole = farmersModel.getValueAt(row, 4).toString().equals("farmer") ? "admin" : "farmer";
        try {
            PreparedStatement ps = DBConnection.getConnection().prepareStatement("UPDATE users SET role=? WHERE id=?");
            ps.setString(1, newRole); ps.setInt(2, id); ps.executeUpdate();
            loadFarmers();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedCrop() {
        int row = allCropsTable.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a crop to delete."); return; }
        int id = Integer.parseInt(allCropsModel.getValueAt(row, 0).toString());
        if (JOptionPane.showConfirmDialog(this, "Delete this crop?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                PreparedStatement ps = DBConnection.getConnection().prepareStatement("DELETE FROM crops WHERE id=?");
                ps.setInt(1, id); ps.executeUpdate(); loadAllCrops();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JButton makeBtn(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(AppSettings.getFont(Font.BOLD, 13)); btn.setBackground(color); btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false); btn.setBorderPainted(false); btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(170, 34));
        return btn;
    }
}

