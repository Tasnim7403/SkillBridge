package tn.skillbridge.service;

import tn.skillbridge.dao.SkillRequestDAO;
import tn.skillbridge.model.SkillRequest;

import java.sql.SQLException;
import java.util.List;
import java.util.Set;

public class SkillRequestService {
    private final SkillRequestDAO dao = new SkillRequestDAO();
    private static final Set<String> STATUSES = Set.of("ACTIVE", "INACTIVE");

    public int publishRequest(SkillRequest request) throws SQLException {
        validate(request);
        if (dao.requestExists(request.getStudent().getId(), request.getSkill().getId(), 0))
            throw new IllegalArgumentException("This student has already requested this skill.");
        return dao.addRequest(request);
    }

    public List<SkillRequest> getAllRequests() throws SQLException { return dao.getAllRequests(); }
    public List<SkillRequest> searchRequests(String keyword) throws SQLException { return dao.searchRequests(keyword); }
    public List<SkillRequest> getActiveRequests() { return dao.getActiveRequests(); }

    public SkillRequest getRequestById(int id) throws SQLException {
        if (id <= 0) throw new IllegalArgumentException("Invalid request ID.");
        return dao.getRequestById(id);
    }

    public boolean updateRequest(SkillRequest request) throws SQLException {
        validate(request);
        if (request.getId() <= 0) throw new IllegalArgumentException("Invalid request ID.");
        if (dao.requestExists(request.getStudent().getId(), request.getSkill().getId(), request.getId()))
            throw new IllegalArgumentException("This student already has a request for this skill.");
        return dao.updateRequest(request);
    }

    public boolean deleteRequest(int id) throws SQLException {
        if (id <= 0) throw new IllegalArgumentException("Invalid request ID.");
        return dao.deleteRequest(id);
    }

    private void validate(SkillRequest request) {
        if (request == null || request.getStudent() == null || request.getSkill() == null)
            throw new IllegalArgumentException("Student and skill are required.");
        if (request.getStudent().getId() <= 0 || request.getSkill().getId() <= 0)
            throw new IllegalArgumentException("Select a valid student and skill.");
        String status = request.getStatus() == null ? "" : request.getStatus().trim().toUpperCase();
        if (!STATUSES.contains(status)) throw new IllegalArgumentException("Status must be ACTIVE or INACTIVE.");
        request.setStatus(status);
        if (request.getDescription() != null) request.setDescription(request.getDescription().trim());
    }
}
