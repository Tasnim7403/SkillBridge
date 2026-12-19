
package tn.skillbridge.dao;

import tn.skillbridge.model.Student;
import tn.skillbridge.model.Skill;
import tn.skillbridge.model.SkillRequest;
import tn.skillbridge.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

public class SkillRequestDAO {

    public List<SkillRequest> getActiveRequests() {

        List<SkillRequest> requests = new ArrayList<>();

        String sql = """
            SELECT
                r.id AS request_id,
                r.description AS request_description,
                r.status AS request_status,

                s.id AS student_id,
                s.first_name,
                s.last_name,
                s.email,

                sk.id AS skill_id,
                sk.name AS skill_name,
                sk.description AS skill_description

            FROM skill_request r

            JOIN student s ON r.student_id = s.id

            JOIN skill sk ON r.skill_id = sk.id

            WHERE r.status = 'ACTIVE'
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Student student = new Student(
                        rs.getInt("student_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("email")
                );

                Skill skill = new Skill(
                        rs.getInt("skill_id"),
                        rs.getString("skill_name"),
                        rs.getString("skill_description")
                );

                SkillRequest request = new SkillRequest(
                        rs.getInt("request_id"),
                        student,
                        skill,
                        rs.getString("request_description"),
                        rs.getString("request_status")
                );

                requests.add(request);
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving requests: "
                    + e.getMessage());
        }

        return requests;
    }
}
