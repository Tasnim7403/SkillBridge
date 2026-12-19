
package tn.skillbridge.service;

import tn.skillbridge.dao.EvaluationDAO;
import tn.skillbridge.dao.SkillSessionDAO;
import tn.skillbridge.model.Evaluation;
import tn.skillbridge.model.SkillSession;
import tn.skillbridge.model.Student;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EvaluationService {

    private final EvaluationDAO evaluationDAO;
    private final SkillSessionDAO sessionDAO;

    public EvaluationService() {
        evaluationDAO = new EvaluationDAO();
        sessionDAO = new SkillSessionDAO();
    }

    // Get only completed sessions
    public List<SkillSession> getCompletedSessions()
            throws SQLException {

        List<SkillSession> completedSessions = new ArrayList<>();

        for (SkillSession session : sessionDAO.getAllSessions()) {

            if ("COMPLETED".equalsIgnoreCase(session.getStatus())) {
                completedSessions.add(session);
            }
        }

        return completedSessions;
    }

    // Submit an evaluation
    public boolean submitEvaluation(
            int sessionId,
            int evaluatorId,
            int rating,
            String comment) throws Exception {

        // Rule 1: Rating must be between 1 and 5
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException(
                    "Rating must be between 1 and 5."
            );
        }

        // Rule 2: Comment can be optional
        if (comment == null) {
            comment = "";
        }

        // Find the session
        SkillSession selectedSession = null;

        for (SkillSession session : sessionDAO.getAllSessions()) {

            if (session.getId() == sessionId) {
                selectedSession = session;
                break;
            }
        }

        if (selectedSession == null) {
            throw new IllegalArgumentException(
                    "Session not found."
            );
        }

        // Rule 3: Session must be completed
        if (!"COMPLETED".equalsIgnoreCase(selectedSession.getStatus())) {
            throw new IllegalArgumentException(
                    "You can evaluate only completed sessions."
            );
        }

        // Get both participants
        Student teacher = selectedSession.getOffer().getStudent();

        Student learner = selectedSession.getRequest().getStudent();

        // Rule 4: Participants must be different
        if (teacher.getId() == learner.getId()) {
            throw new IllegalArgumentException(
                    "A student cannot evaluate themselves."
            );
        }

        // Determine who is evaluating and who receives the evaluation
        Student evaluator;
        Student evaluatee;

        if (evaluatorId == teacher.getId()) {

            evaluator = teacher;
            evaluatee = learner;

        } else if (evaluatorId == learner.getId()) {

            evaluator = learner;
            evaluatee = teacher;

        } else {

            throw new IllegalArgumentException(
                    "The evaluator must participate in this session."
            );
        }

        // Rule 5: Only one evaluation per student per session
        if (evaluationDAO.hasEvaluation(sessionId, evaluatorId)) {
            throw new IllegalArgumentException(
                    "You have already evaluated this session."
            );
        }

        // Create and save the evaluation
        Evaluation evaluation = new Evaluation(
                0,
                sessionId,
                evaluator,
                evaluatee,
                rating,
                comment,
                null
        );

        boolean saved = evaluationDAO.addEvaluation(evaluation);

        if (!saved) {
            throw new SQLException("The evaluation could not be saved.");
        }

        return true;
    }

    // Retrieve all evaluations
    public List<Evaluation> getAllEvaluations()
            throws SQLException {

        return evaluationDAO.getAllEvaluations();
    }

    // Calculate a student's reputation
    public double getAverageRating(int studentId)
            throws SQLException {

        return evaluationDAO.getAverageRating(studentId);
    }
}
