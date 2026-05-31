import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {
    public DashboardFrame() {
        setTitle("Dashboard Aplikasi Absensi");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);
        
        JButton btnEmployee = new JButton("Kelola Karyawan");
        JButton btnAttendance = new JButton("Absensi");
        JButton btnReport = new JButton("Laporan");
        JButton btnLogout = new JButton("Logout");
        
        Dimension btnSize = new Dimension(150, 50);
        btnEmployee.setPreferredSize(btnSize);
        btnAttendance.setPreferredSize(btnSize);
        btnReport.setPreferredSize(btnSize);
        btnLogout.setPreferredSize(btnSize);
        
        gbc.gridx = 0; gbc.gridy = 0;
        add(btnEmployee, gbc);
        gbc.gridy = 1;
        add(btnAttendance, gbc);
        gbc.gridy = 2;
        add(btnReport, gbc);
        gbc.gridy = 3;
        add(btnLogout, gbc);
        
        btnEmployee.addActionListener(e -> new EmployeeFrame().setVisible(true));
        btnAttendance.addActionListener(e -> new AttendanceFrame().setVisible(true));
        btnReport.addActionListener(e -> new ReportFrame().setVisible(true));
        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Yakin logout?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                new LoginFrame().setVisible(true);
                dispose();
            }
        });
    }
}