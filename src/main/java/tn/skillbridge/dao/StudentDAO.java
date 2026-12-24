
package tn.skillbridge.dao;

import tn.skillbridge.model.Student;
import tn.skillbridge.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    // ==========================================
    // 1. ADD STUDENT
    // ==========================================

    public int addStudent(Student student) throws SQLException {

        String sql = """
                INSERT INTO student
                (first_name, last_name, email, phone, university, bio)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, student.getFirstName());
            ps.setString(2, student.getLastName());
            ps.setString(3, student.getEmail());
            ps.setString(4, student.getPhone());
            ps.setString(5, student.getUniversity());
            ps.setString(6, student.getBio());

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new SQLException("Failed to add student.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        throw new SQLException("Student ID was not generated.");
    }


    // ==========================================
    // 2. GET ALL STUDENTS
    // ==========================================

    public List<Student> getAllStudents() throws SQLException {

        List<Student> students = new ArrayList<>();

        String sql = """
                SELECT id, first_name, last_name, email,
                       phone, university, bio
                FROM student
                ORDER BY id
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                students.add(mapStudent(rs));
            }
        }

        return students;
    }


    // ==========================================
    // 3. GET STUDENT BY ID
    // ==========================================

    public Student getStudentById(int id) throws SQLException {

        String sql = """
                SELECT id, first_name, last_name, email,
                       phone, university, bio
                FROM student
                WHERE id = ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapStudent(rs);
                }
            }
        }

        return null;
    }


    // ==========================================
    // 4. UPDATE STUDENT
    // ==========================================

    public boolean updateStudent(Student student) throws SQLException {

        String sql = """
                UPDATE student
                SET first_name = ?,
                    last_name = ?,
                    email = ?,
                    phone = ?,
                    university = ?,
                    bio = ?
                WHERE id = ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, student.getFirstName());
            ps.setString(2, student.getLastName());
            ps.setString(3, student.getEmail());
            ps.setString(4, student.getPhone());
            ps.setString(5, student.getUniversity());
            ps.setString(6, student.getBio());
            ps.setInt(7, student.getId());

            return ps.executeUpdate() > 0;
        }
    }


    // ==========================================
    // 5. DELETE STUDENT
    // ==========================================

    public boolean deleteStudent(int id) throws SQLException {

        String sql = "DELETE FROM student WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }


    // ==========================================
    // 6. CHECK EMAIL EXISTENCE
    // ==========================================

    public boolean emailExists(String email) throws SQLException {

        String sql = """
                SELECT COUNT(*)
                FROM student
                WHERE email = ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }


    // ==========================================
    // 7. CHECK EMAIL EXCEPT CURRENT STUDENT
    // ==========================================

    public boolean emailExistsExceptId(
            String email, int studentId) throws SQLException {

        String sql = """
                SELECT COUNT(*)
                FROM student
                WHERE email = ?
                AND id <> ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setInt(2, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }


    // ==========================================
    // 8. MAP RESULTSET TO STUDENT OBJECT
    // ==========================================

    private Student mapStudent(ResultSet rs) throws SQLException {

        return new Student(
                rs.getInt("id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("university"),
                rs.getString("bio")
        );
    }
}
