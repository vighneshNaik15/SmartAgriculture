import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class EquipmentUI extends JFrame {

    private JTextField txtName, txtRentalPrice;
    private JComboBox<String> cmbType, cmbAvailability;
    private JTable equipTable;
    private DefaultTableModel tableModel;
    private int userId; private String role;
    private int selectedId = -1;

    public EquipmentUI(int userId, String role) {
        this.userId = userId; this.role = role;
        setTitle("Equipment Management");
        setSize(1050, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initComponents();
        loadEquipment();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(new Color(249, 250, 251));

        add(CropManagementUI.makeHeader("🚜  Equipment Management", "Manage farming tools and rental information"), BorderLayout.NORTH);

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setBackground(Color.WHITE);
        sidebar.setPreferredSize(new Dimension(270, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(229, 231, 235)),
                BorderFactory.createEmptyBorder(20, 18, 20, 18)));

        JLabel lblTitle = new JLabel("Equipment Details");
        lblTitle.setFont(AppSettings.getFont(Font.BOLD, 15));
        lblTitle.setForeground(new Color(17, 24, 39));
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(lblTitle);
        sidebar.add(Box.createVerticalStrut(16));

        sidebar.add(CropManagementUI.makeFieldLabel("Equipment Name *")); sidebar.add(Box.createVerticalStrut(5));
        txtName = CropManagementUI.makeInput(); sidebar.add(txtName); sidebar.add(Box.createVerticalStrut(12));

        sidebar.add(CropManagementUI.makeFieldLabel("Type")); sidebar.add(Box.createVerticalStrut(5));
        cmbType = new JComboBox<>(new String[]{"Heavy Machinery","Tillage","Sowing","Irrigation","Harvesting","Post-Harvest","Transport","Other"});
        CropManagementUI.styleCombo(cmbType); sidebar.add(cmbType); sidebar.add(Box.createVerticalStrut(12));

        sidebar.add(CropManagementUI.makeFieldLabel("Availability")); sidebar.add(Box.createVerticalStrut(5));
        cmbAvailability = new JComboBox<>(new String[]{"Available","Rented","Maintenance"});
        CropManagementUI.styleCombo(cmbAvailability); sidebar.add(cmbAvailability); sidebar.add(Box.createVerticalStrut(12));

        sidebar.add(CropManagementUI.makeFieldLabel("Rental Price/Day (₹)")); sidebar.add(Box.createVerticalStrut(5));
        txtRentalPrice = CropManagementUI.makeInput(); sidebar.add(txtRentalPrice); sidebar.add(Box.createVerticalStrut(20));

        JButton btnAdd = CropManagementUI.makeBtn("Add Equipment", new Color(22, 101, 52), Color.WHITE);
        JButton btnUpdate = CropManagementUI.makeBtn("Update", new Color(37, 99, 235), Color.WHITE);
        JPanel row = new JPanel(new GridLayout(1, 2, 8, 0));
        row.setOpaque(false); row.setMaximumSize(new Dimension(250, 38)); row.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton btnDelete = CropManagementUI.makeBtn("Delete", new Color(220, 38, 38), Color.WHITE);
        JButton btnClear = CropManagementUI.makeBtn("Clear", new Color(243, 244, 246), new Color(55, 65, 81));
        row.add(btnDelete); row.add(btnClear);

        sidebar.add(btnAdd); sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnUpdate); sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(row);

        // Table
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(new Color(249, 250, 251));
        tablePanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        String[] cols = {"ID", "Equipment Name", "Type", "Availability", "Rental/Day (₹)"};
        tableModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        equipTable = new JTable(tableModel);
        CropManagementUI.styleTable(equipTable);
        equipTable.getColumnModel().getColumn(0).setMaxWidth(40);

        equipTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                if (!sel) {
                    String avail = tableModel.getValueAt(row, 3) != null ? tableModel.getValueAt(row, 3).toString() : "";
                    switch (avail) {
                        case "Available":   c.setBackground(new Color(240, 253, 244)); break;
                        case "Rented":      c.setBackground(new Color(255, 251, 235)); break;
                        case "Maintenance": c.setBackground(new Color(255, 241, 242)); break;
                        default:            c.setBackground(Color.WHITE);
                    }
                    c.setForeground(new Color(17, 24, 39));
                }
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(equipTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235)));
        scroll.getViewport().setBackground(Color.WHITE);
        tablePanel.add(scroll, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(tablePanel, BorderLayout.CENTER);

        equipTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && equipTable.getSelectedRow() != -1) {
                int selectedRow = equipTable.getSelectedRow();
                selectedId = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
                txtName.setText(tableModel.getValueAt(selectedRow, 1).toString());
                cmbType.setSelectedItem(tableModel.getValueAt(selectedRow, 2).toString());
                cmbAvailability.setSelectedItem(tableModel.getValueAt(selectedRow, 3).toString());
                txtRentalPrice.setText(tableModel.getValueAt(selectedRow, 4).toString().replace("₹", "").trim());
            }
        });

        btnAdd.addActionListener(e -> addEquipment());
        btnUpdate.addActionListener(e -> updateEquipment());
        btnDelete.addActionListener(e -> deleteEquipment());
        btnClear.addActionListener(e -> clearForm());
    }

    private void loadEquipment() {
        tableModel.setRowCount(0);
        try {
            Connection conn = DBConnection.getConnection();
            ResultSet rs = conn.createStatement().executeQuery(
                    "SELECT id, equipment_name, type, availability, rental_price_per_day FROM equipment ORDER BY availability");
            while (rs.next()) {
                tableModel.addRow(new Object[]{rs.getInt("id"), rs.getString("equipment_name"),
                        rs.getString("type"), rs.getString("availability"), "₹" + rs.getDouble("rental_price_per_day")});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addEquipment() {
        if (txtName.getText().trim().isEmpty()) { JOptionPane.showMessageDialog(this, "Equipment name required."); return; }
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO equipment (equipment_name, type, availability, rental_price_per_day, owner_id) VALUES (?,?,?,?,?)");
            ps.setString(1, txtName.getText().trim()); ps.setString(2, cmbType.getSelectedItem().toString());
            ps.setString(3, cmbAvailability.getSelectedItem().toString());
            ps.setDouble(4, txtRentalPrice.getText().trim().isEmpty() ? 0 : Double.parseDouble(txtRentalPrice.getText().trim()));
            ps.setInt(5, userId); ps.executeUpdate();
            clearForm(); loadEquipment();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateEquipment() {
        if (selectedId == -1) { JOptionPane.showMessageDialog(this, "Select equipment to update."); return; }
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "UPDATE equipment SET equipment_name=?, type=?, availability=?, rental_price_per_day=? WHERE id=?");
            ps.setString(1, txtName.getText().trim()); ps.setString(2, cmbType.getSelectedItem().toString());
            ps.setString(3, cmbAvailability.getSelectedItem().toString());
            ps.setDouble(4, txtRentalPrice.getText().trim().isEmpty() ? 0 : Double.parseDouble(txtRentalPrice.getText().trim()));
            ps.setInt(5, selectedId); ps.executeUpdate();
            clearForm(); loadEquipment();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteEquipment() {
        if (selectedId == -1) { JOptionPane.showMessageDialog(this, "Select equipment to delete."); return; }
        if (JOptionPane.showConfirmDialog(this, "Delete this equipment?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                PreparedStatement ps = DBConnection.getConnection().prepareStatement("DELETE FROM equipment WHERE id=?");
                ps.setInt(1, selectedId); ps.executeUpdate(); clearForm(); loadEquipment();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearForm() {
        txtName.setText(""); txtRentalPrice.setText("");
        cmbType.setSelectedIndex(0); cmbAvailability.setSelectedIndex(0);
        selectedId = -1; equipTable.clearSelection();
    }
}

