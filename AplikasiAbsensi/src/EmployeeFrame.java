import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class EmployeeFrame extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtName, txtDept, txtPosition, txtPhone, txtEmail;
    private int selectedId = -1;
    
    public EmployeeFrame() {
        setTitle("Kelola Data Karyawan");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initComponents();
        loadData();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder("Input Karyawan"));
        formPanel.add(new JLabel("Nama:"));
        txtName = new JTextField(); formPanel.add(txtName);
        formPanel.add(new JLabel("Departemen:"));
        txtDept = new JTextField(); formPanel.add(txtDept);
        formPanel.add(new JLabel("Posisi:"));
        txtPosition = new JTextField(); formPanel.add(txtPosition);
        formPanel.add(new JLabel("Telepon:"));
        txtPhone = new JTextField(); formPanel.add(txtPhone);
        formPanel.add(new JLabel("Email:"));
        txtEmail = new JTextField(); formPanel.add(txtEmail);
        
        JPanel btnPanel = new JPanel();
        JButton btnSave = new JButton("Simpan");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Hapus");
        JButton btnClear = new JButton("Clear");
        btnPanel.add(btnSave); btnPanel.add(btnUpdate); btnPanel.add(btnDelete); btnPanel.add(btnClear);
        formPanel.add(btnPanel);
        add(formPanel, BorderLayout.NORTH);
        
        model = new DefaultTableModel(new String[]{"ID","Nama","Departemen","Posisi","Telepon","Email"}, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);
        
        btnSave.addActionListener(e -> saveEmployee());
        btnUpdate.addActionListener(e -> updateEmployee());
        btnDelete.addActionListener(e -> deleteEmployee());
        btnClear.addActionListener(e -> clearForm());
        
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    selectedId = (int) model.getValueAt(row, 0);
                    txtName.setText(model.getValueAt(row, 1).toString());
                    txtDept.setText(model.getValueAt(row, 2).toString());
                    txtPosition.setText(model.getValueAt(row, 3).toString());
                    txtPhone.setText(model.getValueAt(row, 4).toString());
                    txtEmail.setText(model.getValueAt(row, 5).toString());
                }
            }
        });
    }
    
    private void loadData() {
        model.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM employees")) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"), rs.getString("name"), rs.getString("department"),
                    rs.getString("position"), rs.getString("phone"), rs.getString("email")
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }
    
    private void saveEmployee() {
        String sql = "INSERT INTO employees (name, department, position, phone, email) VALUES (?,?,?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtName.getText());
            ps.setString(2, txtDept.getText());
            ps.setString(3, txtPosition.getText());
            ps.setString(4, txtPhone.getText());
            ps.setString(5, txtEmail.getText());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data tersimpan");
            loadData();
            clearForm();
        } catch (SQLException e) { e.printStackTrace(); }
    }
    
    private void updateEmployee() {
        if (selectedId == -1) return;
        String sql = "UPDATE employees SET name=?, department=?, position=?, phone=?, email=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtName.getText());
            ps.setString(2, txtDept.getText());
            ps.setString(3, txtPosition.getText());
            ps.setString(4, txtPhone.getText());
            ps.setString(5, txtEmail.getText());
            ps.setInt(6, selectedId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data diupdate");
            loadData();
            clearForm();
        } catch (SQLException e) { e.printStackTrace(); }
    }
    
    private void deleteEmployee() {
        if (selectedId == -1) return;
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus karyawan?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("DELETE FROM employees WHERE id=?")) {
                ps.setInt(1, selectedId);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Data dihapus");
                loadData();
                clearForm();
            } catch (SQLException e) { e.printStackTrace(); }
        }
    }
    
    private void clearForm() {
        txtName.setText("");
        txtDept.setText("");
        txtPosition.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        selectedId = -1;
        table.clearSelection();
    }
}