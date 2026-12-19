
package tn.skillbridge;

import tn.skillbridge.model.Evaluation;
import tn.skillbridge.model.SkillSession;
import tn.skillbridge.model.Student;
import tn.skillbridge.service.EvaluationService;

import java.util.List;

public class EvaluationTest {

    public static void main(String[] args) {

        EvaluationService service = new EvaluationService();

        try {

            System.out.println("========== EVALUATION TEST ==========");

            // 1. Test completed sessions
            System.out.println("\n--- COMPLETED SESSIONS ---");

            List<SkillSession> sessions =
                    service.getCompletedSessions();

            for (SkillSession session : sessions) {

                System.out.println(
                        "Session ID: " + session.getId()
                );

                System.out.println(
                        "Teacher: " +
                                session.getOffer().getStudent().getFullName()
                );

                System.out.println(
                        "Student: " +
                                session.getRequest().getStudent().getFullName()
                );

                System.out.println(
                        "Status: " + session.getStatus()
                );

                System.out.println("---------------------------");
            }

            System.out.println(
                    "Total completed sessions: " + sessions.size()
            );

            // 2. Test evaluation retrieval
            System.out.println("\n--- SAVED EVALUATIONS ---");

            List<Evaluation> evaluations =
                    service.getAllEvaluations();

            for (Evaluation evaluation : evaluations) {

                System.out.println(
                        "Evaluation ID: " + evaluation.getId()
                );

                System.out.println(
                        "Session ID: " + evaluation.getSessionId()
                );

                System.out.println(
                        "Evaluator: " +
                                evaluation.getEvaluator().getFullName()
                );

                System.out.println(
                        "Student evaluated: " +
                                evaluation.getEvaluatee().getFullName()
                );

                System.out.println(
                        "Rating: " + evaluation.getRating() + "/5"
                );

                System.out.println(
                        "Comment: " + evaluation.getComment()
                );

                System.out.println("---------------------------");
            }

            System.out.println(
                    "Total evaluations: " + evaluations.size()
            );

            // 3. Test reputation calculation
            System.out.println("\n--- STUDENT REPUTATION ---");

            for (SkillSession session : sessions) {

                Student teacher =
                        session.getOffer().getStudent();

                Student learner =
                        session.getRequest().getStudent();

                double teacherAverage =
                        service.getAverageRating(teacher.getId());

                double learnerAverage =
                        service.getAverageRating(learner.getId());

                System.out.println(
                        teacher.getFullName() +
                                " average rating: " +
                                String.format("%.2f", teacherAverage) + "/5"
                );

                System.out.println(
                        learner.getFullName() +
                                " average rating: " +
                                String.format("%.2f", learnerAverage) + "/5"
                );
            }

            System.out.println("\n========== TEST FINISHED ==========");

        } catch (Exception ex) {

            System.out.println("TEST FAILED!");
            ex.printStackTrace();
        }
    }
}
