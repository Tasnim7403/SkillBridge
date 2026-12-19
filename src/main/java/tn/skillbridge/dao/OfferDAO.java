
package tn.skillbridge.dao;

import tn.skillbridge.model.Student;
import tn.skillbridge.model.Skill;
import tn.skillbridge.model.Offer;
import tn.skillbridge.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

public class OfferDAO {

    public List<Offer> getActiveOffers() {

        List<Offer> offers = new ArrayList<>();

        String sql = """
            SELECT
                o.id AS offer_id,
                o.description AS offer_description,
                o.status AS offer_status,

                s.id AS student_id,
                s.first_name,
                s.last_name,
                s.email,

                sk.id AS skill_id,
                sk.name AS skill_name,
                sk.description AS skill_description

            FROM offer o

            JOIN student s ON o.student_id = s.id

            JOIN skill sk ON o.skill_id = sk.id

            WHERE o.status = 'ACTIVE'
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

                Offer offer = new Offer(
                        rs.getInt("offer_id"),
                        student,
                        skill,
                        rs.getString("offer_description"),
                        rs.getString("offer_status")
                );

                offers.add(offer);
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving offers: "
                    + e.getMessage());
        }

        return offers;
    }
}
