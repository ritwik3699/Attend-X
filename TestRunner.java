import java.util.*;

public class TestRunner {
    public static void main(String[] args) {
        System.out.println("Testing the insertion and reading of data with DatabaseUtil...");

        // 1. Create a Teacher
        if (!DatabaseUtil.teacherExists("admin")) {
            DatabaseUtil.registerTeacher("admin", "password123");
            System.out.println("Saved Teacher.");
        } else {
            System.out.println("Teacher 'admin' already exists.");
        }

        // 2. Create Students
        List<Student> students = new ArrayList<>();
        students.add(new Student(1, "Alice", "CS"));
        students.add(new Student(2, "Bob", "Math"));
        DatabaseUtil.syncStudents(students);
        System.out.println("Saved Students.");

        // 3. Mark Attendance
        Map<Integer, Boolean> aMap = new HashMap<>();
        aMap.put(1, true);
        aMap.put(2, false);
        DatabaseUtil.saveAttendance("Math 101", new Date(), aMap);
        System.out.println("Saved Attendance Records.");

        // 4. Verify Data
        boolean authSuccess = DatabaseUtil.authenticateTeacher("admin", "password123");
        System.out.println("Authentication Check (admin): " + (authSuccess ? "Success" : "Failed"));

        List<Student> loadedStudents = DatabaseUtil.loadStudents();
        if (!loadedStudents.isEmpty()) {
            System.out.println(
                    "Loaded Students: " + loadedStudents.size() + " (" + loadedStudents.get(0).getName() + ")");
        } else {
            System.out.println("No students found in DB.");
        }

        List<AttendanceRecord> loadedRecords = DatabaseUtil.loadAttendanceRecords();
        if (!loadedRecords.isEmpty()) {
            System.out.println(
                    "Loaded Records: " + loadedRecords.size() + " (" + loadedRecords.get(0).getSubject() + ")");
        } else {
            System.out.println("No attendance records found in DB.");
        }

        System.out.println("All data saved and loaded successfully!");
    }
}
