package freshtrack;

public class LinearSpoilageModel implements SpoilageModel {

    @Override
    public double calculateLoss(Produce p, double t) {
        if (p == null) {
            throw new IllegalArgumentException("Produce cannot be null");
        }
        return Math.max(0.0, p.getBaseRate() * p.tempFactor(t));
    }
}
