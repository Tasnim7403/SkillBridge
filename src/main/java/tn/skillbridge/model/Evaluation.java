
package tn.skillbridge.model;

import java.time.LocalDateTime;

public class Evaluation {

    private int id;
    private int sessionId;
    private Student evaluator;
    private Student evaluatee;
    private int rating;
    private String comment;
    private LocalDateTime createdAt;

    public Evaluation(int id, int sessionId,
                      Student evaluator, Student evaluatee,
                      int rating, String comment,
                      LocalDateTime createdAt) {

        this.id = id;
        this.sessionId = sessionId;
        this.evaluator = evaluator;
        this.evaluatee = evaluatee;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public int getSessionId() {
        return sessionId;
    }

    public Student getEvaluator() {
        return evaluator;
    }

    public Student getEvaluatee() {
        return evaluatee;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
