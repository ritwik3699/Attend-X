import javax.swing.*;
import java.awt.*;

public class Dashboard extends JFrame {

    public Dashboard(String teacherName) {
        setTitle("Dashboard - " + teacherName);
        setSize(500, 250);
        setLayout(new FlowLayout(FlowLayout.CENTER, 20, 50));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JButton studentBtn = new JButton("Manage Students");
        JButton attendanceBtn = new JButton("Mark Attendance");
        JButton viewRecordsBtn = new JButton("View Attendance Records");

        add(studentBtn);
        add(attendanceBtn);
        add(viewRecordsBtn);

        studentBtn.addActionListener(e -> new StudentManagementForm());
        attendanceBtn.addActionListener(e -> new AttendanceForm());
        viewRecordsBtn.addActionListener(e -> new ViewAttendanceForm());

        setVisible(true);
    }
}
