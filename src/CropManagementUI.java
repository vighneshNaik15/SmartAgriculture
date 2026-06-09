import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class CropManagementUI extends JFrame {

    private JTextField txtCropName, txtFertilizer, txtWater, txtYield;
    private JComboBox<String> cmbSeason;
    private JTable cropTable;
    private DefaultTableModel tableModel;
    private int userId;
    private String role;
    private int selectedCropId = -1;

    public CropManagementUI(int userId, String role) {
        this.userId = userId; this.role = role;
        setTitle("Crop Management");
        setSize(1050, 640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initComponents();
        loadCrops();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(new Color(249, 250, 251));

        // Header
        add(makeHeader("🌿  Crop Management", "Add, view, update and delete your crop records"), BorderLayout.NORTH);

        // Left sidebar form
        JPanel sidebar = new JPanel();
        sidebar.setBackground(Color.WHITE);
        sidebar.setPreferredSize(new Dimension(290, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(229, 231, 235)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        JLabel lblFormTitle = new JLabel("Crop Details");
        lblFormTitle.setFont(AppSettings.getFont(Font.BOLD, 16));
        lblFormTitle.setForeground(new Color(17, 24, 39));
        lblFormTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(lblFormTitle);
        sidebar.add(Box.createVerticalStrut(16));

        String[] labels = {"Crop Name *", "Season", "Fertilizer Used", "Water Requirement", "Expected Yield"};
        sidebar.add(makeFieldLabel(labels[0])); sidebar.add(Box.createVerticalStrut(4));
        txtCropName = makeInput(); sidebar.add(txtCropName); sidebar.add(Box.createVerticalStrut(12));

        sidebar.add(makeFieldLabel(labels[1])); sidebar.add(Box.createVerticalStrut(4));
        cmbSeason = new JComboBox<>(new String[]{"Kharif (Summer)", "Rabi (Winter)", "Zaid (Spring)", "Year-Round"});
        styleCombo(cmbSeason); sidebar.add(cmbSeason); sidebar.add(Box.createVerticalStrut(12));

        sidebar.add(makeFieldLabel(labels[2])); sidebar.add(Box.createVerticalStrut(4));
        txtFertilizer = makeInput(); sidebar.add(txtFertilizer); sidebar.add(Box.createVerticalStrut(12));

        sidebar.add(makeFieldLabel(labels[3])); sidebar.add(Box.createVerticalStrut(4));
        txtWater = makeInput(); sidebar.add(txtWater); sidebar.add(Box.createVerticalStrut(12));

        sidebar.add(makeFieldLabel(labels[4])); sidebar.add(Box.createVerticalStrut(4));
        txtYield = makeInput(); sidebar.add(txtYield); sidebar.add(Box.createVerticalStrut(20));

        // Action buttons
        JButton btnAdd = makeBtn("Add Crop", new Color(22, 101, 52), Color.WHITE);
        JButton btnUpdate = makeBtn("Update", new Color(37, 99, 235), Color.WHITE);
        JButton btnDelete = makeBtn("Delete", new Color(220, 38, 38), Color.WHITE);
        JButton btnClear = makeBtn("Clear", new Color(243, 244, 246), new Color(55, 65, 81));

        sidebar.add(btnAdd); sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnUpdate); sidebar.add(Box.createVerticalStrut(8));

        JPanel row = new JPanel(new GridLayout(1, 2, 8, 0));
        row.setOpaque(false); row.setMaximumSize(new Dimension(250, 38));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.add(btnDelete); row.add(btnClear);
        sidebar.add(row);

        // Table area
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(new Color(249, 250, 251));
        tablePanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        String[] cols = {"ID", "Crop Name", "Season", "Fertilizer", "Water Req.", "Exp. Yield"};
        tableModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        cropTable = new JTable(tableModel);
        styleTable(cropTable);
        cropTable.getColumnModel().getColumn(0).setMaxWidth(45);

        JScrollPane scroll = new JScrollPane(cropTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235)));
        scroll.getViewport().setBackground(Color.WHITE);

        tablePanel.add(scroll, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(tablePanel, BorderLayout.CENTER);

        cropTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && cropTable.getSelectedRow() != -1) {
                int selectedRow = cropTable.getSelectedRow();
                selectedCropId = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
                txtCropName.setText(tableModel.getValueAt(selectedRow, 1).toString());
                cmbSeason.setSelectedItem(tableModel.getValueAt(selectedRow, 2).toString());
                txtFertilizer.setText(tableModel.getValueAt(selectedRow, 3).toString());
                txtWater.setText(tableModel.getValueAt(selectedRow, 4).toString());
                txtYield.setText(tableModel.getValueAt(selectedRow, 5).toString());
            }
        });

        btnAdd.addActionListener(e -> addCrop());
        btnUpdate.addActionListener(e -> updateCrop());
        btnDelete.addActionListener(e -> deleteCrop());
        btnClear.addActionListener(e -> clearForm());
    }

    public void addCrop() {
        if (txtCropName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Crop name is required.", "Error", JOptionPane.WARNING_MESSAGE); return;
        }
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO crops (crop_name, season, fertilizer_used, water_requirement, expected_yield, farmer_id) VALUES (?,?,?,?,?,?)");
            ps.setString(1, txtCropName.getText().trim());
            ps.setString(2, cmbSeason.getSelectedItem().toString());
            ps.setString(3, txtFertilizer.getText().trim());
            ps.setString(4, txtWater.getText().trim());
            ps.setString(5, txtYield.getText().trim());
            ps.setInt(6, userId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Crop added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm(); loadCrops();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void loadCrops() {
        tableModel.setRowCount(0);
        try {
            Connection conn = DBConnection.getConnection();
            String sql = role.equals("admin")
                    ? "SELECT id, crop_name, season, fertilizer_used, water_requirement, expected_yield FROM crops"
                    : "SELECT id, crop_name, season, fertilizer_used, water_requirement, expected_yield FROM crops WHERE farmer_id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            if (!role.equals("admin")) ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{rs.getInt("id"), rs.getString("crop_name"), rs.getString("season"),
                        rs.getString("fertilizer_used"), rs.getString("water_requirement"), rs.getString("expected_yield")});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateCrop() {
        if (selectedCropId == -1) { JOptionPane.showMessageDialog(this, "Select a crop to update."); return; }
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "UPDATE crops SET crop_name=?, season=?, fertilizer_used=?, water_requirement=?, expected_yield=? WHERE id=?");
            ps.setString(1, txtCropName.getText().trim()); ps.setString(2, cmbSeason.getSelectedItem().toString());
            ps.setString(3, txtFertilizer.getText().trim()); ps.setString(4, txtWater.getText().trim());
            ps.setString(5, txtYield.getText().trim()); ps.setInt(6, selectedCropId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Crop updated!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm(); loadCrops();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteCrop() {
        if (selectedCropId == -1) { JOptionPane.showMessageDialog(this, "Select a crop to delete."); return; }
        if (JOptionPane.showConfirmDialog(this, "Delete this crop?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                PreparedStatement ps = DBConnection.getConnection().prepareStatement("DELETE FROM crops WHERE id=?");
                ps.setInt(1, selectedCropId); ps.executeUpdate();
                clearForm(); loadCrops();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearForm() {
        txtCropName.setText(""); txtFertilizer.setText(""); txtWater.setText(""); txtYield.setText("");
        cmbSeason.setSelectedIndex(0); selectedCropId = -1; cropTable.clearSelection();
    }

    // Shared UI helpers
    static JPanel makeHeader(String title, String subtitle) {
        JPanel panel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(new Color(22, 101, 52));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        JLabel t = new JLabel(title); t.setFont(AppSettings.getFont(Font.BOLD, 20)); t.setForeground(Color.WHITE); t.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel s = new JLabel(subtitle); s.setFont(AppSettings.getFont(Font.PLAIN, 13)); s.setForeground(new Color(187, 247, 208)); s.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(t); panel.add(Box.createVerticalStrut(3)); panel.add(s);
        return panel;
    }

    static JLabel makeFieldLabel(String text) {
        JLabel l = new JLabel(text); l.setFont(AppSettings.getFont(Font.BOLD, 12)); l.setForeground(new Color(55, 65, 81)); l.setAlignmentX(Component.LEFT_ALIGNMENT); return l;
    }

    static JTextField makeInput() {
        JTextField tf = new JTextField();
        tf.setFont(AppSettings.getFont(Font.PLAIN, 13));
        tf.setMaximumSize(new Dimension(250, 36)); tf.setPreferredSize(new Dimension(250, 36));
        tf.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(209, 213, 219)), BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        tf.setBackground(new Color(249, 250, 251)); tf.setAlignmentX(Component.LEFT_ALIGNMENT);
        return tf;
    }

    static void styleCombo(JComboBox<?> c) {
        c.setFont(AppSettings.getFont(Font.PLAIN, 13));
        c.setMaximumSize(new Dimension(250, 36)); c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219)));
    }

    static JButton makeBtn(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(AppSettings.getFont(Font.BOLD, 13)); btn.setBackground(bg); btn.setForeground(fg);
        btn.setFocusPainted(false); btn.setBorderPainted(false); btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(250, 38)); btn.setPreferredSize(new Dimension(250, 38));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    static void styleTable(JTable table) {
        table.setFont(AppSettings.getFont(Font.PLAIN, 13));
        table.setRowHeight(32);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.getTableHeader().setFont(AppSettings.getFont(Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(249, 250, 251));
        table.getTableHeader().setForeground(new Color(107, 114, 128));
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(229, 231, 235)));
        table.setSelectionBackground(new Color(240, 253, 244));
        table.setSelectionForeground(new Color(17, 24, 39));
        table.setBackground(Color.WHITE);
    }
}

