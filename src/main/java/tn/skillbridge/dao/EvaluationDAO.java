
package tn.skillbridge.dao;

import tn.skillbridge.model.Evaluation;
import tn.skillbridge.model.Student;
import tn.skillbridge.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EvaluationDAO {

    // Check whether this student already evaluated this session
    public boolean hasEvaluation(int sessionId, int evaluatorId)
            throws SQLException {

        String sql = """
                SELECT COUNT(*)
                FROM evaluation
                WHERE session_id = ?
                AND evaluator_student_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, sessionId);
            statement.setInt(2, evaluatorId);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    // Insert a new evaluation
    public boolean addEvaluation(Evaluation evaluation)
            throws SQLException {

        String sql = """
                INSERT INTO evaluation
                (session_id, evaluator_student_id,
                 evaluatee_student_id, rating, comment)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, evaluation.getSessionId());
            statement.setInt(2, evaluation.getEvaluator().getId());
            statement.setInt(3, evaluation.getEvaluatee().getId());
            statement.setInt(4, evaluation.getRating());
            statement.setString(5, evaluation.getComment());

            return statement.executeUpdate() > 0;
        }
    }

    // Retrieve all evaluations
    public List<Evaluation> getAllEvaluations()
            throws SQLException {

        List<Evaluation> evaluations = new ArrayList<>();

        String sql = """
                SELECT
                    e.id,
                    e.session_id,
                    e.rating,
                    e.comment,
                    e.created_at,

                    ev.id AS evaluator_id,
                    ev.first_name AS evaluator_first_name,
                    ev.last_name AS evaluator_last_name,
                    ev.email AS evaluator_email,

                    ee.id AS evaluatee_id,
                    ee.first_name AS evaluatee_first_name,
                    ee.last_name AS evaluatee_last_name,
                    ee.email AS evaluatee_email

                FROM evaluation e

                JOIN student ev
                    ON e.evaluator_student_id = ev.id

                JOIN student ee
                    ON e.evaluatee_student_id = ee.id

                ORDER BY e.created_at DESC
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {

                Student evaluator = new Student(
                        rs.getInt("evaluator_id"),
                        rs.getString("evaluator_first_name"),
                        rs.getString("evaluator_last_name"),
                        rs.getString("evaluator_email")
                );

                Student evaluatee = new Student(
                        rs.getInt("evaluatee_id"),
                        rs.getString("evaluatee_first_name"),
                        rs.getString("evaluatee_last_name"),
                        rs.getString("evaluatee_email")
                );

                Timestamp timestamp = rs.getTimestamp("created_at");

                Evaluation evaluation = new Evaluation(
                        rs.getInt("id"),
                        rs.getInt("session_id"),
                        evaluator,
                        evaluatee,
                        rs.getInt("rating"),
                        rs.getString("comment"),
                        timestamp != null ? timestamp.toLocalDateTime() : null
                );

                evaluations.add(evaluation);
            }
        }

        return evaluations;
    }

    // Calculate the average rating received by a student
    public double getAverageRating(int studentId)
            throws SQLException {

        String sql = """
                SELECT AVG(rating)
                FROM evaluation
                WHERE evaluatee_student_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        }

        return 0.0;
    }
}
