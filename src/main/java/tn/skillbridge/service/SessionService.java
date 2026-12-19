
package tn.skillbridge.service;

import tn.skillbridge.dao.SkillSessionDAO;
import tn.skillbridge.model.Offer;
import tn.skillbridge.model.SkillRequest;
import tn.skillbridge.model.SkillSession;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class SessionService {

    private final SkillSessionDAO sessionDAO;

    public SessionService() {
        sessionDAO = new SkillSessionDAO();
    }


    // 1. Book a new session
    public int bookSession(
            Offer offer,
            SkillRequest request,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime,
            String notes) throws SQLException {

        // Check that the offer and request exist
        if (offer == null || request == null) {
            throw new IllegalArgumentException(
                    "Offer and request are required."
            );
        }

        // Check that the date and times are provided
        if (date == null || startTime == null || endTime == null) {
            throw new IllegalArgumentException(
                    "Date and time are required."
            );
        }

        // Check that the two students are different
        int offerStudentId = offer.getStudent().getId();
        int requestStudentId = request.getStudent().getId();

        if (offerStudentId == requestStudentId) {
            throw new IllegalArgumentException(
                    "A student cannot book a session with themselves."
            );
        }

        // Check that both concern the same skill
        if (offer.getSkill().getId() != request.getSkill().getId()) {
            throw new IllegalArgumentException(
                    "The offer and request must concern the same skill."
            );
        }

        // Check that the offer and request are active
        if (!"ACTIVE".equalsIgnoreCase(offer.getStatus())
                || !"ACTIVE".equalsIgnoreCase(request.getStatus())) {

            throw new IllegalArgumentException(
                    "Only active offers and requests can be booked."
            );
        }

        // Check that the date is not in the past
        if (date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "You cannot book a session in the past."
            );
        }

        // Check that the start time is not in the past
        if (date.equals(LocalDate.now())
                && !startTime.isAfter(LocalTime.now())) {

            throw new IllegalArgumentException(
                    "You cannot book a session at a past time."
            );
        }

        // Check that the end time is after the start time
        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException(
                    "The end time must be after the start time."
            );
        }

        // Check availability of the student offering the skill
        boolean offerStudentAvailable =
                sessionDAO.isStudentAvailable(
                        offerStudentId,
                        date,
                        startTime,
                        endTime
                );

        if (!offerStudentAvailable) {
            throw new IllegalArgumentException(
                    "The student offering the skill is not available."
            );
        }

        // Check availability of the student requesting the skill
        boolean requestStudentAvailable =
                sessionDAO.isStudentAvailable(
                        requestStudentId,
                        date,
                        startTime,
                        endTime
                );

        if (!requestStudentAvailable) {
            throw new IllegalArgumentException(
                    "The student requesting the skill is not available."
            );
        }

        // Check overlapping sessions for the offering student
        boolean offerStudentHasConflict =
                sessionDAO.hasOverlappingSession(
                        offerStudentId,
                        date,
                        startTime,
                        endTime
                );

        if (offerStudentHasConflict) {
            throw new IllegalArgumentException(
                    "The student offering the skill already has a session at this time."
            );
        }

        // Check overlapping sessions for the requesting student
        boolean requestStudentHasConflict =
                sessionDAO.hasOverlappingSession(
                        requestStudentId,
                        date,
                        startTime,
                        endTime
                );

        if (requestStudentHasConflict) {
            throw new IllegalArgumentException(
                    "The student requesting the skill already has a session at this time."
            );
        }

        // All checks passed: insert the session
        return sessionDAO.addSession(
                offer.getId(),
                request.getId(),
                date,
                startTime,
                endTime,
                notes
        );
    }


    // 2. Display all sessions
    public List<SkillSession> getAllSessions() throws SQLException {
        return sessionDAO.getAllSessions();
    }


    // 3. Confirm a pending session
    public boolean confirmSession(int sessionId) throws SQLException {

        return sessionDAO.updateStatus(
                sessionId,
                "CONFIRMED",
                "PENDING"
        );
    }


    // 4. Cancel a pending or confirmed session
    public boolean cancelSession(int sessionId) throws SQLException {

        boolean cancelled = sessionDAO.updateStatus(
                sessionId,
                "CANCELLED",
                "PENDING"
        );

        if (!cancelled) {
            cancelled = sessionDAO.updateStatus(
                    sessionId,
                    "CANCELLED",
                    "CONFIRMED"
            );
        }

        return cancelled;
    }


    // 5. Mark a confirmed session as completed
    public boolean completeSession(int sessionId) throws SQLException {

        return sessionDAO.updateStatus(
                sessionId,
                "COMPLETED",
                "CONFIRMED"
        );
    }
}
