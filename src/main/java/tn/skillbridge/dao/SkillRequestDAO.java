package tn.skillbridge.dao;

import tn.skillbridge.model.*;
import tn.skillbridge.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SkillRequestDAO {
    // Existing method used by MatchingService: signature and behavior retained.
    public List<SkillRequest> getActiveRequests() {
        try {
            return queryRequests("WHERE r.status = 'ACTIVE'", null);
        } catch (SQLException e) {
            System.err.println("Error retrieving active requests: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<SkillRequest> getAllRequests() throws SQLException {
        return queryRequests("", null);
    }

    public List<SkillRequest> searchRequests(String keyword) throws SQLException {
        String filter = """
                WHERE s.first_name LIKE ? OR s.last_name LIKE ?
                   OR sk.name LIKE ? OR r.description LIKE ? OR r.status LIKE ?
                """;
        String term = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        return queryRequests(filter, term);
    }

    public SkillRequest getRequestById(int id) throws SQLException {
        List<SkillRequest> found = queryRequests("WHERE r.id = ?", id);
        return found.isEmpty() ? null : found.get(0);
    }

    public int addRequest(SkillRequest request) throws SQLException {
        String sql = "INSERT INTO skill_request (student_id, skill_id, description, status) VALUES (?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, request.getStudent().getId());
            ps.setInt(2, request.getSkill().getId());
            ps.setString(3, request.getDescription());
            ps.setString(4, request.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("The request ID was not generated.");
    }

    public boolean updateRequest(SkillRequest request) throws SQLException {
        String sql = """
                UPDATE skill_request SET student_id = ?, skill_id = ?, description = ?, status = ?
                WHERE id = ?
                """;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, request.getStudent().getId());
            ps.setInt(2, request.getSkill().getId());
            ps.setString(3, request.getDescription());
            ps.setString(4, request.getStatus());
            ps.setInt(5, request.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteRequest(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM skill_request WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean requestExists(int studentId, int skillId, int excludedRequestId) throws SQLException {
        String sql = """
                SELECT COUNT(*) FROM skill_request
                WHERE student_id = ? AND skill_id = ? AND id <> ?
                """;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, skillId);
            ps.setInt(3, excludedRequestId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private List<SkillRequest> queryRequests(String filter, Object parameter) throws SQLException {
        String sql = """
                SELECT r.id AS request_id, r.description AS request_description, r.status AS request_status,
                       s.id AS student_id, s.first_name, s.last_name, s.email,
                       sk.id AS skill_id, sk.name AS skill_name, sk.description AS skill_description
                FROM skill_request r
                JOIN student s ON r.student_id = s.id
                JOIN skill sk ON r.skill_id = sk.id
                """ + (filter == null ? "" : " " + filter) + " ORDER BY r.id DESC";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (parameter instanceof Integer id) ps.setInt(1, id);
            else if (parameter instanceof String term) {
                for (int i = 1; i <= 5; i++) ps.setString(i, term);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<SkillRequest> result = new ArrayList<>();
                while (rs.next()) {
                    Student student = new Student(rs.getInt("student_id"), rs.getString("first_name"),
                            rs.getString("last_name"), rs.getString("email"));
                    Skill skill = new Skill(rs.getInt("skill_id"), rs.getString("skill_name"),
                            rs.getString("skill_description"));
                    result.add(new SkillRequest(rs.getInt("request_id"), student, skill,
                            rs.getString("request_description"), rs.getString("request_status")));
                }
                return result;
            }
        }
    }
}
