import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class ViewAttendanceForm extends JFrame {

    private DefaultTableModel model;
    private JTable table;
    private List<AttendanceRecord> records;

    public ViewAttendanceForm() {

        setTitle("Attendance Records");
        setSize(700, 450);
        setLayout(new BorderLayout(10, 10)); // Add gaps
        setLocationRelativeTo(null);
        
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // Add padding

        String[] columns = {
                "ID",
                "Subject",
                "Date",
                "Total Students",
                "Present",
                "Attendance %"
        };

        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);

        loadTableData();

        JButton deleteBtn = new JButton("Delete Record");
        JPanel panel = new JPanel();
        panel.add(deleteBtn);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(panel, BorderLayout.SOUTH);

        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                int recordId = (int) model.getValueAt(row, 0);
                int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this record?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    DatabaseUtil.deleteAttendanceRecord(recordId);
                    loadTableData();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a record to delete.");
            }
        });

        setVisible(true);
    }

    private void loadTableData() {
        model.setRowCount(0);
        records = DatabaseUtil.loadAttendanceRecords();
        for (AttendanceRecord record : records) {

            Map<Integer, Boolean> map = record.getAttendanceMap();

            int total = map.size();
            int presentCount = 0;

            for (Boolean present : map.values()) {
                if (present) presentCount++;
            }

            double percentage = total == 0 ? 0 :
                    (presentCount * 100.0) / total;

            model.addRow(new Object[]{
                    record.getId(),
                    record.getSubject(),
                    record.getDate(),
                    total,
                    presentCount,
                    String.format("%.2f%%", percentage)
            });
        }
    }
}
