import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ReportFrame extends JFrame {
    private JComboBox<String> cmbMonth, cmbYear;
    private JTable table;
    private DefaultTableModel model;
    
    public ReportFrame() {
        setTitle("Laporan Kehadiran");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initComponents();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        JPanel filterPanel = new JPanel(new FlowLayout());
        filterPanel.add(new JLabel("Bulan:"));
        cmbMonth = new JComboBox<>(new String[]{"Januari","Februari","Maret","April","Mei","Juni","Juli","Agustus","September","Oktober","November","Desember"});
        filterPanel.add(cmbMonth);
        filterPanel.add(new JLabel("Tahun:"));
        cmbYear = new JComboBox<>();
        for (int y = 2020; y <= 2030; y++) cmbYear.addItem(String.valueOf(y));
        cmbYear.setSelectedItem(String.valueOf(java.time.Year.now().getValue()));
        JButton btnShow = new JButton("Tampilkan");
        filterPanel.add(btnShow);
        add(filterPanel, BorderLayout.NORTH);
        
        model = new DefaultTableModel(new String[]{"Nama Karyawan","Departemen","Tanggal","Check In","Check Out"}, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);
        
        btnShow.addActionListener(e -> showReport());
    }
    
    private void showReport() {
        model.setRowCount(0);
        int month = cmbMonth.getSelectedIndex() + 1;
        int year = Integer.parseInt((String) cmbYear.getSelectedItem());
        
        String sql = "SELECT e.name, e.department, DATE(a.check_in_time) as tgl, TIME(a.check_in_time) as ci, TIME(a.check_out_time) as co " +
                     "FROM attendance a JOIN employees e ON a.employee_id = e.id " +
                     "WHERE MONTH(a.check_in_time) = ? AND YEAR(a.check_in_time) = ? " +
                     "ORDER BY a.check_in_time DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, month);
            ps.setInt(2, year);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("name"),
                    rs.getString("department"),
                    rs.getString("tgl"),
                    rs.getString("ci"),
                    rs.getString("co") != null ? rs.getString("co") : "-"
                });
            }
            if (model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "Tidak ada data untuk periode ini.");
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }
}