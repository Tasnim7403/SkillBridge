
package tn.skillbridge.service;

import tn.skillbridge.dao.OfferDAO;
import tn.skillbridge.dao.SkillRequestDAO;

import tn.skillbridge.model.Offer;
import tn.skillbridge.model.SkillRequest;
import tn.skillbridge.model.MatchingResult;

import java.util.ArrayList;
import java.util.List;

public class MatchingService {

    private OfferDAO offerDAO;
    private SkillRequestDAO requestDAO;

    // Constructor
    public MatchingService() {
        offerDAO = new OfferDAO();
        requestDAO = new SkillRequestDAO();
    }

    // Main matching method
    public List<MatchingResult> findMatches() {

        List<MatchingResult> results = new ArrayList<>();

        // Retrieve active offers and requests
        List<Offer> offers = offerDAO.getActiveOffers();

        List<SkillRequest> requests =
                requestDAO.getActiveRequests();

        // Compare every offer with every request
        for (Offer offer : offers) {

            for (SkillRequest request : requests) {

                // Check if the skills are identical
                boolean sameSkill =
                        offer.getSkill().getId()
                                == request.getSkill().getId();

                // Check if students are different
                boolean differentStudents =
                        offer.getStudent().getId()
                                != request.getStudent().getId();

                // Create a match if both conditions are satisfied
                if (sameSkill && differentStudents) {

                    double score = calculateScore(
                            offer,
                            request
                    );

                    MatchingResult result =
                            new MatchingResult(
                                    offer,
                                    request,
                                    score
                            );

                    results.add(result);
                }
            }
        }

        return results;
    }

    // Calculate description similarity

    private double calculateScore(
            Offer offer,
            SkillRequest request) {

        String offerDescription =
                offer.getDescription();

        String requestDescription =
                request.getDescription();

        if (offerDescription == null ||
                requestDescription == null ||
                offerDescription.isBlank() ||
                requestDescription.isBlank()) {

            return 0;
        }

        // Common words that should be ignored
        List<String> stopWords = List.of(
                "i", "can", "the", "and", "to",
                "a", "an", "my", "want", "learn",
                "teach", "improve", "with", "in",
                "of", "is", "for", "on", "it"
        );

        // Convert descriptions into arrays of words
        String[] offerWords =
                offerDescription.toLowerCase()
                        .replaceAll("[^a-z0-9 ]", "")
                        .split("\\s+");

        String[] requestWords =
                requestDescription.toLowerCase()
                        .replaceAll("[^a-z0-9 ]", "")
                        .split("\\s+");

        // Create sets to avoid duplicate words
        java.util.Set<String> offerSet =
                new java.util.HashSet<>();

        java.util.Set<String> requestSet =
                new java.util.HashSet<>();

        for (String word : offerWords) {

            if (word.length() > 2 &&
                    !stopWords.contains(word)) {

                offerSet.add(word);
            }
        }

        for (String word : requestWords) {

            if (word.length() > 2 &&
                    !stopWords.contains(word)) {

                requestSet.add(word);
            }
        }

        // Avoid division by zero
        if (offerSet.isEmpty() && requestSet.isEmpty()) {
            return 0;
        }

        // Count common words
        java.util.Set<String> intersection =
                new java.util.HashSet<>(offerSet);

        intersection.retainAll(requestSet);

        // Count all distinct words
        java.util.Set<String> union =
                new java.util.HashSet<>(offerSet);

        union.addAll(requestSet);

        // Calculate Jaccard similarity
        double score =
                (double) intersection.size()
                        / union.size() * 100;

        return score;
    }
}