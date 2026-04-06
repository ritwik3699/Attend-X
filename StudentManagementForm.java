import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;

public class StudentManagementForm extends JFrame {

    private DefaultTableModel model;
    private List<Student> students;

    public StudentManagementForm() {

        students = DatabaseUtil.loadStudents();

        setTitle("Student Management");
        setSize(600, 400);
        setLayout(new BorderLayout(10, 10)); // Add gaps
        setLocationRelativeTo(null);
        
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // Add padding

        model = new DefaultTableModel(new String[]{"ID", "Name", "Department"}, 0);
        JTable table = new JTable(model);

        loadTable();

        JButton addBtn = new JButton("Add");
        JButton deleteBtn = new JButton("Delete");
        JButton saveBtn = new JButton("Save");

        JPanel panel = new JPanel();
        panel.add(addBtn);
        panel.add(deleteBtn);
        panel.add(saveBtn);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(panel, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> model.addRow(new Object[]{0, "", ""}));

        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) model.removeRow(row);
        });

        saveBtn.addActionListener(e -> saveData());

        setVisible(true);
    }

    private void loadTable() {
        for (Student s : students) {
            model.addRow(new Object[]{s.getId(), s.getName(), s.getDepartment()});
        }
    }

    private void saveData() {
        List<Student> newStudents = new ArrayList<>();
        java.util.Set<Integer> studentIds = new java.util.HashSet<>();

        for (int i = 0; i < model.getRowCount(); i++) {
            try {
                Object idObj = model.getValueAt(i, 0);
                Object nameObj = model.getValueAt(i, 1);
                Object deptObj = model.getValueAt(i, 2);
                
                if (idObj == null || nameObj == null || deptObj == null) {
                    JOptionPane.showMessageDialog(this, "Fields cannot be empty at row " + (i + 1));
                    return;
                }
                
                int id = Integer.parseInt(idObj.toString().trim());
                String name = nameObj.toString().trim();
                String dept = deptObj.toString().trim();

                if (name.isEmpty() || dept.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Name and Department cannot be empty for ID: " + id);
                    return;
                }
                
                if (!studentIds.add(id)) {
                    JOptionPane.showMessageDialog(this, "Duplicate Student ID found: " + id);
                    return;
                }
                
                newStudents.add(new Student(id, name, dept));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid Integer Student ID at row " + (i + 1));
                return;
            }
        }

        students = newStudents;
        DatabaseUtil.syncStudents(students);
        JOptionPane.showMessageDialog(this, "Saved Successfully!");
    }
}
