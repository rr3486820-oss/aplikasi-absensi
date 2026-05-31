import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AttendanceFrame extends JFrame {
    private JComboBox<String> cmbEmployee;
    private JTable table;
    private DefaultTableModel model;
    
    public AttendanceFrame() {
        setTitle("Absensi Karyawan");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initComponents();
        loadEmployeeCombo();
        loadHistory();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        JPanel topPanel = new JPanel(new FlowLayout());
        topPanel.add(new JLabel("Pilih Karyawan:"));
        cmbEmployee = new JComboBox<>();
        cmbEmployee.setPreferredSize(new Dimension(200, 25));
        topPanel.add(cmbEmployee);
        
        JButton btnCheckIn = new JButton("Check In");
        JButton btnCheckOut = new JButton("Check Out");
        topPanel.add(btnCheckIn);
        topPanel.add(btnCheckOut);
        add(topPanel, BorderLayout.NORTH);
        
        model = new DefaultTableModel(new String[]{"Tanggal","Check In","Check Out","Status"}, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);
        
        btnCheckIn.addActionListener(e -> checkIn());
        btnCheckOut.addActionListener(e -> checkOut());
    }
    
    private void loadEmployeeCombo() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, name FROM employees")) {
            while (rs.next()) {
                cmbEmployee.addItem(rs.getInt("id") + " - " + rs.getString("name"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }
    
    private int getSelectedEmployeeId() {
        String selected = (String) cmbEmployee.getSelectedItem();
        if (selected == null) return -1;
        return Integer.parseInt(selected.split(" - ")[0]);
    }
    
    private void checkIn() {
        int empId = getSelectedEmployeeId();
        if (empId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih karyawan terlebih dahulu");
            return;
        }
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String sql = "INSERT INTO attendance (employee_id, check_in_time, status) VALUES (?, ?, 'present')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            ps.setString(2, now);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Check-in berhasil pukul " + now);
            loadHistory();
        } catch (SQLException e) { e.printStackTrace(); }
    }
    
    private void checkOut() {
        int empId = getSelectedEmployeeId();
        if (empId == -1) return;
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String sql = "UPDATE attendance SET check_out_time = ? WHERE employee_id = ? AND DATE(check_in_time) = CURDATE()";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, now);
            ps.setInt(2, empId);
            int updated = ps.executeUpdate();
            if (updated > 0) {
                JOptionPane.showMessageDialog(this, "Check-out berhasil pukul " + now);
            } else {
                JOptionPane.showMessageDialog(this, "Belum check-in hari ini!");
            }
            loadHistory();
        } catch (SQLException e) { e.printStackTrace(); }
    }
    
    private void loadHistory() {
        model.setRowCount(0);
        int empId = getSelectedEmployeeId();
        if (empId == -1) return;
        String sql = "SELECT DATE(check_in_time) as tgl, TIME(check_in_time) as ci, TIME(check_out_time) as co, status FROM attendance WHERE employee_id = ? ORDER BY check_in_time DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("tgl"), rs.getString("ci"),
                    rs.getString("co") != null ? rs.getString("co") : "-",
                    rs.getString("status")
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }
}