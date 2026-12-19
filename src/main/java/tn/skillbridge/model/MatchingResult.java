
package tn.skillbridge.model;

public class MatchingResult {

    private Offer offer;
    private SkillRequest request;
    private double compatibilityScore;

    public MatchingResult(Offer offer,
                          SkillRequest request,
                          double compatibilityScore) {

        this.offer = offer;
        this.request = request;
        this.compatibilityScore = compatibilityScore;
    }

    public Offer getOffer() {
        return offer;
    }

    public SkillRequest getRequest() {
        return request;
    }

    public double getCompatibilityScore() {
        return compatibilityScore;
    }

    public String getFormattedScore() {
        return String.format("%.2f%%", compatibilityScore);
    }
}
