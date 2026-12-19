
package tn.skillbridge.dao;

import tn.skillbridge.model.*;

import tn.skillbridge.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class SkillSessionDAO {

    // 1. Check whether a student is available on a given day and time
    public boolean isStudentAvailable(
            int studentId,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime) throws SQLException {

        String sql = """
                SELECT COUNT(*)
                FROM availability
                WHERE student_id = ?
                AND day_of_week = ?
                AND is_active = 1
                AND start_time <= ?
                AND end_time >= ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);
            statement.setInt(2, date.getDayOfWeek().getValue());
            statement.setTime(3, Time.valueOf(startTime));
            statement.setTime(4, Time.valueOf(endTime));

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getInt(1) > 0;
                }
            }
        }

        return false;
    }


    // 2. Check whether a student already has an overlapping session
    public boolean hasOverlappingSession(
            int studentId,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime) throws SQLException {

        String sql = """
                SELECT COUNT(*)
                FROM skill_session ss
                JOIN offer o ON ss.offer_id = o.id
                JOIN skill_request r ON ss.request_id = r.id
                WHERE ss.session_date = ?
                AND ss.status IN ('PENDING', 'CONFIRMED')
                AND (o.student_id = ? OR r.student_id = ?)
                AND ss.start_time < ?
                AND ss.end_time > ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setDate(1, Date.valueOf(date));
            statement.setInt(2, studentId);
            statement.setInt(3, studentId);
            statement.setTime(4, Time.valueOf(endTime));
            statement.setTime(5, Time.valueOf(startTime));

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getInt(1) > 0;
                }
            }
        }

        return false;
    }


    // 3. Insert a new session into the database
    public int addSession(
            int offerId,
            int requestId,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime,
            String notes) throws SQLException {

        String sql = """
                INSERT INTO skill_session
                (offer_id, request_id, session_date,
                 start_time, end_time, status, notes)
                VALUES (?, ?, ?, ?, ?, 'PENDING', ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, offerId);
            statement.setInt(2, requestId);
            statement.setDate(3, Date.valueOf(date));
            statement.setTime(4, Time.valueOf(startTime));
            statement.setTime(5, Time.valueOf(endTime));
            statement.setString(6, notes);

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Creating session failed.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        }

        throw new SQLException("Creating session failed: no ID returned.");
    }


    // 4. Retrieve all sessions from the database
    public List<SkillSession> getAllSessions() throws SQLException {

        List<SkillSession> sessions = new ArrayList<>();

        String sql = """
                SELECT
                    ss.id AS session_id,
                    ss.session_date,
                    ss.start_time AS session_start_time,
                    ss.end_time AS session_end_time,
                    ss.status AS session_status,
                    ss.notes,

                    o.id AS offer_id,
                    o.description AS offer_description,
                    o.status AS offer_status,

                    os.id AS offer_student_id,
                    os.first_name AS offer_first_name,
                    os.last_name AS offer_last_name,
                    os.email AS offer_email,

                    sk1.id AS offer_skill_id,
                    sk1.name AS offer_skill_name,
                    sk1.description AS offer_skill_description,

                    r.id AS request_id,
                    r.description AS request_description,
                    r.status AS request_status,

                    rs.id AS request_student_id,
                    rs.first_name AS request_first_name,
                    rs.last_name AS request_last_name,
                    rs.email AS request_email,

                    sk2.id AS request_skill_id,
                    sk2.name AS request_skill_name,
                    sk2.description AS request_skill_description

                FROM skill_session ss

                JOIN offer o ON ss.offer_id = o.id
                JOIN student os ON o.student_id = os.id
                JOIN skill sk1 ON o.skill_id = sk1.id

                JOIN skill_request r ON ss.request_id = r.id
                JOIN student rs ON r.student_id = rs.id
                JOIN skill sk2 ON r.skill_id = sk2.id

                ORDER BY ss.session_date DESC, ss.start_time DESC
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                // Build the student offering the skill
                Student offerStudent = new Student(
                        result.getInt("offer_student_id"),
                        result.getString("offer_first_name"),
                        result.getString("offer_last_name"),
                        result.getString("offer_email")
                );

                // Build the offered skill
                Skill offerSkill = new Skill(
                        result.getInt("offer_skill_id"),
                        result.getString("offer_skill_name"),
                        result.getString("offer_skill_description")
                );

                // Build the offer
                Offer offer = new Offer(
                        result.getInt("offer_id"),
                        offerStudent,
                        offerSkill,
                        result.getString("offer_description"),
                        result.getString("offer_status")
                );

                // Build the student requesting the skill
                Student requestStudent = new Student(
                        result.getInt("request_student_id"),
                        result.getString("request_first_name"),
                        result.getString("request_last_name"),
                        result.getString("request_email")
                );

                // Build the requested skill
                Skill requestSkill = new Skill(
                        result.getInt("request_skill_id"),
                        result.getString("request_skill_name"),
                        result.getString("request_skill_description")
                );

                // Build the request
                SkillRequest request = new SkillRequest(
                        result.getInt("request_id"),
                        requestStudent,
                        requestSkill,
                        result.getString("request_description"),
                        result.getString("request_status")
                );

                // Build the session
                SkillSession session = new SkillSession(
                        result.getInt("session_id"),
                        offer,
                        request,
                        result.getDate("session_date").toLocalDate(),
                        result.getTime("session_start_time").toLocalTime(),
                        result.getTime("session_end_time").toLocalTime(),
                        result.getString("session_status"),
                        result.getString("notes")
                );

                sessions.add(session);
            }
        }

        return sessions;
    }


    // 5. Update a session status only if its current status is expected
    public boolean updateStatus(
            int sessionId,
            String newStatus,
            String currentStatus) throws SQLException {

        String sql = """
                UPDATE skill_session
                SET status = ?
                WHERE id = ?
                AND status = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, newStatus);
            statement.setInt(2, sessionId);
            statement.setString(3, currentStatus);

            return statement.executeUpdate() > 0;
        }
    }
}
