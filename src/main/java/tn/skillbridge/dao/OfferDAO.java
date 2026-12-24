package tn.skillbridge.dao;

import tn.skillbridge.model.*;
import tn.skillbridge.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OfferDAO {
    // Existing method used by MatchingService: signature and behavior retained.
    public List<Offer> getActiveOffers() {
        try {
            return queryOffers("WHERE o.status = 'ACTIVE'", null);
        } catch (SQLException e) {
            System.err.println("Error retrieving active offers: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Offer> getAllOffers() throws SQLException {
        return queryOffers("", null);
    }

    public List<Offer> searchOffers(String keyword) throws SQLException {
        String sqlFilter = """
                WHERE s.first_name LIKE ? OR s.last_name LIKE ?
                   OR sk.name LIKE ? OR o.description LIKE ? OR o.status LIKE ?
                """;
        String term = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        return queryOffers(sqlFilter, term);
    }

    public Offer getOfferById(int id) throws SQLException {
        List<Offer> found = queryOffers("WHERE o.id = ?", id);
        return found.isEmpty() ? null : found.get(0);
    }

    public int addOffer(Offer offer) throws SQLException {
        String sql = "INSERT INTO offer (student_id, skill_id, description, status) VALUES (?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, offer.getStudent().getId());
            ps.setInt(2, offer.getSkill().getId());
            ps.setString(3, offer.getDescription());
            ps.setString(4, offer.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("The offer ID was not generated.");
    }

    public boolean updateOffer(Offer offer) throws SQLException {
        String sql = """
                UPDATE offer SET student_id = ?, skill_id = ?, description = ?, status = ?
                WHERE id = ?
                """;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, offer.getStudent().getId());
            ps.setInt(2, offer.getSkill().getId());
            ps.setString(3, offer.getDescription());
            ps.setString(4, offer.getStatus());
            ps.setInt(5, offer.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteOffer(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM offer WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean offerExists(int studentId, int skillId, int excludedOfferId) throws SQLException {
        String sql = """
                SELECT COUNT(*) FROM offer
                WHERE student_id = ? AND skill_id = ? AND id <> ?
                """;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, skillId);
            ps.setInt(3, excludedOfferId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private List<Offer> queryOffers(String filter, Object parameter) throws SQLException {
        String sql = """
                SELECT o.id AS offer_id, o.description AS offer_description, o.status AS offer_status,
                       s.id AS student_id, s.first_name, s.last_name, s.email,
                       sk.id AS skill_id, sk.name AS skill_name, sk.description AS skill_description
                FROM offer o
                JOIN student s ON o.student_id = s.id
                JOIN skill sk ON o.skill_id = sk.id
                """ + (filter == null ? "" : " " + filter) + " ORDER BY o.id DESC";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (parameter instanceof Integer id) ps.setInt(1, id);
            else if (parameter instanceof String term) {
                for (int i = 1; i <= 5; i++) ps.setString(i, term);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Offer> result = new ArrayList<>();
                while (rs.next()) {
                    Student student = new Student(rs.getInt("student_id"), rs.getString("first_name"),
                            rs.getString("last_name"), rs.getString("email"));
                    Skill skill = new Skill(rs.getInt("skill_id"), rs.getString("skill_name"),
                            rs.getString("skill_description"));
                    result.add(new Offer(rs.getInt("offer_id"), student, skill,
                            rs.getString("offer_description"), rs.getString("offer_status")));
                }
                return result;
            }
        }
    }
}
