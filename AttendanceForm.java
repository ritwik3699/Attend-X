import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Date;

public class AttendanceForm extends JFrame {

    private List<Student> students;

    public AttendanceForm() {

        students = DatabaseUtil.loadStudents();

        setTitle("Mark Attendance");
        setSize(600, 400);
        setLayout(new BorderLayout(10, 10)); // Add gaps
        setLocationRelativeTo(null);
        
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // Add padding

        String subject = JOptionPane.showInputDialog("Enter Subject Name:");
        if (subject == null || subject.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Subject name is required to mark attendance.");
            dispose();
            return;
        }
        final String finalSubject = subject.trim();

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID", "Name", "Present"}, 0
        ) {
            public Class<?> getColumnClass(int column) {
                return column == 2 ? Boolean.class : String.class;
            }
            @Override
            public boolean isCellEditable(int row, int column) {
                // Only the "Present" column should be editable
                return column == 2;
            }
        };

        for (Student s : students) {
            model.addRow(new Object[]{s.getId(), s.getName(), false});
        }

        JTable table = new JTable(model);

        JButton saveBtn = new JButton("Save Attendance");

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(saveBtn, BorderLayout.SOUTH);

        saveBtn.addActionListener(e -> {

            Map<Integer, Boolean> attendanceMap = new HashMap<>();

            for (int i = 0; i < table.getRowCount(); i++) {
                int id = Integer.parseInt(table.getValueAt(i, 0).toString());
                boolean present = false;
                Object val = table.getValueAt(i, 2);
                if (val instanceof Boolean) {
                    present = (Boolean) val;
                }
                attendanceMap.put(id, present);
            }

            DatabaseUtil.saveAttendance(finalSubject, new Date(), attendanceMap);

            JOptionPane.showMessageDialog(this, "Attendance Saved!");
        });

        setVisible(true);
    }
}
