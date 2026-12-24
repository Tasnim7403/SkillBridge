package tn.skillbridge.dao;

import tn.skillbridge.model.Skill;
import tn.skillbridge.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SkillDAO {
    public int addSkill(Skill skill) throws SQLException {
        String sql = "INSERT INTO skill (name, description) VALUES (?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, skill.getName());
            ps.setString(2, skill.getDescription());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("The skill ID was not generated.");
    }

    public List<Skill> getAllSkills() throws SQLException {
        return querySkills("SELECT id, name, description FROM skill ORDER BY name", null);
    }

    public Skill getSkillById(int id) throws SQLException {
        String sql = "SELECT id, name, description FROM skill WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapSkill(rs) : null;
            }
        }
    }

    public List<Skill> searchSkills(String keyword) throws SQLException {
        String sql = """
                SELECT id, name, description FROM skill
                WHERE name LIKE ? OR description LIKE ?
                ORDER BY name
                """;
        String term = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, term);
            ps.setString(2, term);
            try (ResultSet rs = ps.executeQuery()) {
                List<Skill> result = new ArrayList<>();
                while (rs.next()) result.add(mapSkill(rs));
                return result;
            }
        }
    }

    public boolean updateSkill(Skill skill) throws SQLException {
        String sql = "UPDATE skill SET name = ?, description = ? WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, skill.getName());
            ps.setString(2, skill.getDescription());
            ps.setInt(3, skill.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteSkill(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM skill WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean skillNameExists(String name, int excludedId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM skill WHERE LOWER(name) = LOWER(?) AND id <> ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setInt(2, excludedId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private List<Skill> querySkills(String sql, String ignored) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Skill> result = new ArrayList<>();
            while (rs.next()) result.add(mapSkill(rs));
            return result;
        }
    }

    private Skill mapSkill(ResultSet rs) throws SQLException {
        return new Skill(rs.getInt("id"), rs.getString("name"), rs.getString("description"));
    }
}
