
package tn.skillbridge.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class SkillSession {

    private int id;
    private Offer offer;
    private SkillRequest request;
    private LocalDate sessionDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String status;
    private String notes;

    public SkillSession(int id, Offer offer, SkillRequest request,
                        LocalDate sessionDate, LocalTime startTime,
                        LocalTime endTime, String status, String notes) {

        this.id = id;
        this.offer = offer;
        this.request = request;
        this.sessionDate = sessionDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
        this.notes = notes;
    }

    public int getId() {
        return id;
    }

    public Offer getOffer() {
        return offer;
    }

    public SkillRequest getRequest() {
        return request;
    }

    public LocalDate getSessionDate() {
        return sessionDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public String getStatus() {
        return status;
    }

    public String getNotes() {
        return notes;
    }

    public void setStatus(String status) {
        this.status = status;
    }
    @Override
    public String toString() {

        return "Session " + id
                + " - " + offer.getSkill().getName()
                + " - " + offer.getStudent().getFullName()
                + " teaches "
                + request.getStudent().getFullName()
                + " - " + sessionDate;
    }
}