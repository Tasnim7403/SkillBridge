package tn.skillbridge.service;

import tn.skillbridge.dao.OfferDAO;
import tn.skillbridge.model.Offer;

import java.sql.SQLException;
import java.util.List;
import java.util.Set;

public class OfferService {
    private final OfferDAO dao = new OfferDAO();
    private static final Set<String> STATUSES = Set.of("ACTIVE", "INACTIVE");

    public int publishOffer(Offer offer) throws SQLException {
        validate(offer);
        if (dao.offerExists(offer.getStudent().getId(), offer.getSkill().getId(), 0))
            throw new IllegalArgumentException("This student has already published an offer for this skill.");
        return dao.addOffer(offer);
    }

    public List<Offer> getAllOffers() throws SQLException { return dao.getAllOffers(); }
    public List<Offer> searchOffers(String keyword) throws SQLException { return dao.searchOffers(keyword); }
    public List<Offer> getActiveOffers() { return dao.getActiveOffers(); }

    public Offer getOfferById(int id) throws SQLException {
        if (id <= 0) throw new IllegalArgumentException("Invalid offer ID.");
        return dao.getOfferById(id);
    }

    public boolean updateOffer(Offer offer) throws SQLException {
        validate(offer);
        if (offer.getId() <= 0) throw new IllegalArgumentException("Invalid offer ID.");
        if (dao.offerExists(offer.getStudent().getId(), offer.getSkill().getId(), offer.getId()))
            throw new IllegalArgumentException("This student already has an offer for this skill.");
        return dao.updateOffer(offer);
    }

    public boolean deleteOffer(int id) throws SQLException {
        if (id <= 0) throw new IllegalArgumentException("Invalid offer ID.");
        return dao.deleteOffer(id);
    }

    private void validate(Offer offer) {
        if (offer == null || offer.getStudent() == null || offer.getSkill() == null)
            throw new IllegalArgumentException("Student and skill are required.");
        if (offer.getStudent().getId() <= 0 || offer.getSkill().getId() <= 0)
            throw new IllegalArgumentException("Select a valid student and skill.");
        String status = offer.getStatus() == null ? "" : offer.getStatus().trim().toUpperCase();
        if (!STATUSES.contains(status)) throw new IllegalArgumentException("Status must be ACTIVE or INACTIVE.");
        offer.setStatus(status);
        if (offer.getDescription() != null) offer.setDescription(offer.getDescription().trim());
    }
}
