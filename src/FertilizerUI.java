import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class FertilizerUI extends JFrame {

    private JComboBox<String> cmbCropType;
    private JTable fertTable;
    private DefaultTableModel tableModel;

    public FertilizerUI() {
        setTitle("Fertilizer Recommendation");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initComponents();
        loadAllFertilizers();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(new Color(249, 250, 251));

        add(CropManagementUI.makeHeader("🧪  Fertilizer Recommendation System", "Find the right fertilizers for your crops"), BorderLayout.NORTH);

        // Left sidebar
        JPanel sidebar = new JPanel();
        sidebar.setBackground(Color.WHITE);
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(229, 231, 235)),
                BorderFactory.createEmptyBorder(24, 16, 20, 16)));

        JLabel lblTitle = new JLabel("Filter by Crop");
        lblTitle.setFont(AppSettings.getFont(Font.BOLD, 15));
        lblTitle.setForeground(new Color(17, 24, 39));
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(lblTitle);
        sidebar.add(Box.createVerticalStrut(16));

        sidebar.add(CropManagementUI.makeFieldLabel("Crop Type"));
        sidebar.add(Box.createVerticalStrut(6));
        cmbCropType = new JComboBox<>(new String[]{
            "All Crops","Wheat","Rice","Maize","Cotton","Tomato","Groundnut","Soybean","Sugarcane","Potato","Onion"
        });
        CropManagementUI.styleCombo(cmbCropType);
        sidebar.add(cmbCropType);
        sidebar.add(Box.createVerticalStrut(14));

        JButton btnFilter = CropManagementUI.makeBtn("Apply Filter", new Color(22, 101, 52), Color.WHITE);
        JButton btnAll = CropManagementUI.makeBtn("Show All", new Color(243, 244, 246), new Color(55, 65, 81));
        sidebar.add(btnFilter);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnAll);
        sidebar.add(Box.createVerticalStrut(24));

        // Legend
        sidebar.add(makeLegendItem("🟢 Organic", new Color(22, 101, 52)));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(makeLegendItem("🔵 Chemical", new Color(37, 99, 235)));
        sidebar.add(Box.createVerticalStrut(24));

        // Info cards
        sidebar.add(makeInfoCard("🌿 Organic", "Improve soil structure\nLong-lasting effect\nEco-friendly", new Color(240, 253, 244), new Color(22, 101, 52)));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(makeInfoCard("⚗ Chemical", "Fast acting nutrients\nPrecise NPK ratios\nHigher yield potential", new Color(239, 246, 255), new Color(37, 99, 235)));

        // Table
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(new Color(249, 250, 251));
        tablePanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        String[] cols = {"ID", "Crop Type", "Fertilizer Name", "Type", "Quantity/Acre", "Price/Kg (₹)"};
        tableModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        fertTable = new JTable(tableModel);
        CropManagementUI.styleTable(fertTable);
        fertTable.getColumnModel().getColumn(0).setMaxWidth(40);

        fertTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                if (!sel) {
                    String type = tableModel.getValueAt(row, 3) != null ? tableModel.getValueAt(row, 3).toString() : "";
                    c.setBackground(type.equals("organic") ? new Color(240, 253, 244) : new Color(239, 246, 255));
                    c.setForeground(new Color(17, 24, 39));
                }
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(fertTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235)));
        scroll.getViewport().setBackground(Color.WHITE);
        tablePanel.add(scroll, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(tablePanel, BorderLayout.CENTER);

        btnFilter.addActionListener(e -> filterFertilizers());
        btnAll.addActionListener(e -> loadAllFertilizers());
    }

    private JLabel makeLegendItem(String text, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(AppSettings.getFont(Font.PLAIN, 12));
        l.setForeground(color);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JPanel makeInfoCard(String title, String content, Color bg, Color accent) {
        JPanel card = new JPanel();
        card.setBackground(bg);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accent, 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        card.setMaximumSize(new Dimension(210, 100));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(AppSettings.getFont(Font.BOLD, 12));
        lblTitle.setForeground(accent);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblTitle);
        card.add(Box.createVerticalStrut(4));

        for (String line : content.split("\n")) {
            JLabel l = new JLabel("• " + line);
            l.setFont(AppSettings.getFont(Font.PLAIN, 11));
            l.setForeground(new Color(55, 65, 81));
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(l);
        }
        return card;
    }

    private void loadAllFertilizers() {
        tableModel.setRowCount(0);
        try {
            Connection conn = DBConnection.getConnection();
            ResultSet rs = conn.createStatement().executeQuery(
                    "SELECT id, crop_type, fertilizer_name, type, quantity_recommendation, price_per_kg FROM fertilizers ORDER BY crop_type");
            while (rs.next()) {
                tableModel.addRow(new Object[]{rs.getInt("id"), rs.getString("crop_type"), rs.getString("fertilizer_name"),
                        rs.getString("type"), rs.getString("quantity_recommendation"), "₹" + rs.getDouble("price_per_kg")});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void filterFertilizers() {
        String crop = cmbCropType.getSelectedItem().toString();
        if (crop.equals("All Crops")) { loadAllFertilizers(); return; }
        tableModel.setRowCount(0);
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT id, crop_type, fertilizer_name, type, quantity_recommendation, price_per_kg FROM fertilizers WHERE crop_type=?");
            ps.setString(1, crop);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{rs.getInt("id"), rs.getString("crop_type"), rs.getString("fertilizer_name"),
                        rs.getString("type"), rs.getString("quantity_recommendation"), "₹" + rs.getDouble("price_per_kg")});
            }
            if (tableModel.getRowCount() == 0)
                JOptionPane.showMessageDialog(this, "No data found for " + crop, "Info", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

