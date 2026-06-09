import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class MarketUI extends JFrame {

    private JTable marketTable;
    private DefaultTableModel tableModel;
    private String role;
    private JTextField txtCropName, txtPrice;
    private JComboBox<String> cmbDemand;

    public MarketUI(String role) {
        this.role = role;
        setTitle("Market Prices");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initComponents();
        loadMarketPrices();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(new Color(249, 250, 251));

        add(CropManagementUI.makeHeader("💰  Market Price Module", "Current crop prices and demand status"), BorderLayout.NORTH);

        // Table panel
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(new Color(249, 250, 251));
        tablePanel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        String[] cols = {"ID", "Crop Name", "Current Price (₹/quintal)", "Demand Status", "Last Updated"};
        tableModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        marketTable = new JTable(tableModel);
        CropManagementUI.styleTable(marketTable);
        marketTable.getColumnModel().getColumn(0).setMaxWidth(40);

        marketTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                if (!sel) {
                    String demand = tableModel.getValueAt(row, 3) != null ? tableModel.getValueAt(row, 3).toString() : "";
                    switch (demand) {
                        case "High":   c.setBackground(new Color(240, 253, 244)); break;
                        case "Medium": c.setBackground(new Color(255, 251, 235)); break;
                        case "Low":    c.setBackground(new Color(255, 241, 242)); break;
                        default:       c.setBackground(Color.WHITE);
                    }
                    c.setForeground(new Color(17, 24, 39));
                }
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(marketTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235)));
        scroll.getViewport().setBackground(Color.WHITE);

        // Legend
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 8));
        legend.setBackground(Color.WHITE);
        legend.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(229, 231, 235)));
        legend.add(makeLegend("🟢 High Demand", new Color(22, 101, 52)));
        legend.add(makeLegend("🟡 Medium Demand", new Color(180, 83, 9)));
        legend.add(makeLegend("🔴 Low Demand", new Color(220, 38, 38)));

        tablePanel.add(scroll, BorderLayout.CENTER);
        tablePanel.add(legend, BorderLayout.SOUTH);

        add(tablePanel, BorderLayout.CENTER);

        // Admin edit panel
        if (role.equals("admin")) {
            JPanel editPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
            editPanel.setBackground(Color.WHITE);
            editPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(229, 231, 235)));

            JLabel lblEdit = new JLabel("Update Price:");
            lblEdit.setFont(AppSettings.getFont(Font.BOLD, 13));
            lblEdit.setForeground(new Color(17, 24, 39));

            txtCropName = makeSmallField("Crop Name", 130);
            txtPrice = makeSmallField("Price (₹)", 100);
            cmbDemand = new JComboBox<>(new String[]{"High", "Medium", "Low"});
            cmbDemand.setFont(AppSettings.getFont(Font.PLAIN, 13));
            cmbDemand.setPreferredSize(new Dimension(110, 34));

            JButton btnUpdate = makeSmallBtn("Update", new Color(37, 99, 235));
            JButton btnAdd = makeSmallBtn("Add New", new Color(22, 101, 52));

            editPanel.add(lblEdit);
            editPanel.add(txtCropName); editPanel.add(txtPrice); editPanel.add(cmbDemand);
            editPanel.add(btnUpdate); editPanel.add(btnAdd);

            add(editPanel, BorderLayout.SOUTH);

            marketTable.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting() && marketTable.getSelectedRow() != -1) {
                    int row = marketTable.getSelectedRow();
                    txtCropName.setText(tableModel.getValueAt(row, 1).toString());
                    txtPrice.setText(tableModel.getValueAt(row, 2).toString().replace("₹", "").trim());
                    cmbDemand.setSelectedItem(tableModel.getValueAt(row, 3).toString());
                }
            });

            btnUpdate.addActionListener(e -> updatePrice());
            btnAdd.addActionListener(e -> addPrice());
        }
    }

    private void loadMarketPrices() {
        tableModel.setRowCount(0);
        try {
            Connection conn = DBConnection.getConnection();
            ResultSet rs = conn.createStatement().executeQuery(
                    "SELECT id, crop_name, current_price, demand_status, updated_at FROM market_prices ORDER BY demand_status");
            while (rs.next()) {
                tableModel.addRow(new Object[]{rs.getInt("id"), rs.getString("crop_name"),
                        "₹" + rs.getDouble("current_price"), rs.getString("demand_status"), rs.getString("updated_at")});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updatePrice() {
        int row = marketTable.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a row to update."); return; }
        int id = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "UPDATE market_prices SET crop_name=?, current_price=?, demand_status=?, updated_at=NOW() WHERE id=?");
            ps.setString(1, txtCropName.getText().trim());
            ps.setDouble(2, Double.parseDouble(txtPrice.getText().trim()));
            ps.setString(3, cmbDemand.getSelectedItem().toString());
            ps.setInt(4, id);
            ps.executeUpdate();
            loadMarketPrices();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addPrice() {
        if (txtCropName.getText().trim().isEmpty()) { JOptionPane.showMessageDialog(this, "Crop name required."); return; }
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO market_prices (crop_name, current_price, demand_status) VALUES (?,?,?)");
            ps.setString(1, txtCropName.getText().trim());
            ps.setDouble(2, Double.parseDouble(txtPrice.getText().trim()));
            ps.setString(3, cmbDemand.getSelectedItem().toString());
            ps.executeUpdate();
            loadMarketPrices();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JLabel makeLegend(String text, Color color) {
        JLabel l = new JLabel(text); l.setFont(AppSettings.getFont(Font.PLAIN, 12)); l.setForeground(color); return l;
    }

    private JTextField makeSmallField(String tip, int width) {
        JTextField tf = new JTextField();
        tf.setFont(AppSettings.getFont(Font.PLAIN, 13));
        tf.setPreferredSize(new Dimension(width, 34));
        tf.setToolTipText(tip);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(209, 213, 219)),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        return tf;
    }

    private JButton makeSmallBtn(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(AppSettings.getFont(Font.BOLD, 12));
        btn.setBackground(color); btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false); btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(100, 34));
        return btn;
    }
}

