import java.sql.*;
import java.util.*;

public class DatabaseUtil {

    private static final String URL = "jdbc:mysql://localhost:3306/attendance_db";
    private static final String USER = "root";
    private static final String PASSWORD = "Rit@3699";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // --- Teachers ---
    public static boolean authenticateTeacher(String username, String password) {
        String query = "SELECT * FROM teachers WHERE username = ? AND password = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean registerTeacher(String username, String password) {
        String query = "INSERT INTO teachers (username, password) VALUES (?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Registration error (teacher already exists?): " + e.getMessage());
            return false;
        }
    }

    public static boolean teacherExists(String username) {
        String query = "SELECT username FROM teachers WHERE username = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- Students ---
    public static List<Student> loadStudents() {
        List<Student> students = new ArrayList<>();
        String query = "SELECT * FROM students";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                students.add(new Student(rs.getInt("id"), rs.getString("name"), rs.getString("department")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return students;
    }

    public static void syncStudents(List<Student> students) {
        String queryExisting = "SELECT id FROM students";
        String insertQuery = "INSERT INTO students (id, name, department) VALUES (?, ?, ?)";
        String updateQuery = "UPDATE students SET name = ?, department = ? WHERE id = ?";
        String deleteQuery = "DELETE FROM students WHERE id = ?";

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            
            Set<Integer> existingIds = new HashSet<>();
            try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(queryExisting)) {
                while (rs.next()) {
                    existingIds.add(rs.getInt("id"));
                }
            }

            Set<Integer> newIds = new HashSet<>();
            
            try (PreparedStatement insertStmt = conn.prepareStatement(insertQuery);
                 PreparedStatement updateStmt = conn.prepareStatement(updateQuery)) {
                 
                for (Student s : students) {
                    newIds.add(s.getId());
                    if (existingIds.contains(s.getId())) {
                        updateStmt.setString(1, s.getName());
                        updateStmt.setString(2, s.getDepartment());
                        updateStmt.setInt(3, s.getId());
                        updateStmt.addBatch();
                    } else {
                        insertStmt.setInt(1, s.getId());
                        insertStmt.setString(2, s.getName());
                        insertStmt.setString(3, s.getDepartment());
                        insertStmt.addBatch();
                    }
                }
                updateStmt.executeBatch();
                insertStmt.executeBatch();
            }

            try (PreparedStatement deleteStmt = conn.prepareStatement(deleteQuery)) {
                for (Integer id : existingIds) {
                    if (!newIds.contains(id)) {
                        deleteStmt.setInt(1, id);
                        deleteStmt.addBatch();
                    }
                }
                deleteStmt.executeBatch();
            }
            
            conn.commit();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // --- Attendance ---
    public static void saveAttendance(String subject, java.util.Date utilDate, Map<Integer, Boolean> attendanceMap) {
        String insertRecordQuery = "INSERT INTO attendance_records (subject, record_date) VALUES (?, ?)";
        String insertDetailQuery = "INSERT INTO attendance_details (record_id, student_id, present) VALUES (?, ?, ?)";

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            
            int recordId = -1;
            try (PreparedStatement recordStmt = conn.prepareStatement(insertRecordQuery, Statement.RETURN_GENERATED_KEYS)) {
                recordStmt.setString(1, subject);
                recordStmt.setDate(2, new java.sql.Date(utilDate.getTime()));
                recordStmt.executeUpdate();
                
                try (ResultSet rs = recordStmt.getGeneratedKeys()) {
                    if (rs.next()) recordId = rs.getInt(1);
                }
            }

            if (recordId != -1) {
                try (PreparedStatement detailStmt = conn.prepareStatement(insertDetailQuery)) {
                    for (Map.Entry<Integer, Boolean> entry : attendanceMap.entrySet()) {
                        detailStmt.setInt(1, recordId);
                        detailStmt.setInt(2, entry.getKey());
                        detailStmt.setBoolean(3, entry.getValue());
                        detailStmt.addBatch();
                    }
                    detailStmt.executeBatch();
                }
            }
            
            conn.commit();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static List<AttendanceRecord> loadAttendanceRecords() {
        List<AttendanceRecord> records = new ArrayList<>();
        String recordQuery = "SELECT id, subject, record_date FROM attendance_records";
        String detailQuery = "SELECT student_id, present FROM attendance_details WHERE record_id = ?";
        
        try (Connection conn = getConnection();
             Statement recordStmt = conn.createStatement();
             ResultSet recordRs = recordStmt.executeQuery(recordQuery);
             PreparedStatement detailStmt = conn.prepareStatement(detailQuery)) {
             
            while (recordRs.next()) {
                int recordId = recordRs.getInt("id");
                String subject = recordRs.getString("subject");
                java.util.Date date = new java.util.Date(recordRs.getDate("record_date").getTime());
                
                Map<Integer, Boolean> attendanceMap = new HashMap<>();
                detailStmt.setInt(1, recordId);
                try (ResultSet detailRs = detailStmt.executeQuery()) {
                    while (detailRs.next()) {
                        attendanceMap.put(detailRs.getInt("student_id"), detailRs.getBoolean("present"));
                    }
                }
                
                records.add(new AttendanceRecord(recordId, subject, date, attendanceMap));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return records;
    }

    public static void deleteAttendanceRecord(int recordId) {
        String query = "DELETE FROM attendance_records WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, recordId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
