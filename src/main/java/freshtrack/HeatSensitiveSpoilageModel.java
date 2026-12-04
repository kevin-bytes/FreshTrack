package freshtrack;

public class HeatSensitiveSpoilageModel implements SpoilageModel {

    @Override
    public double calculateLoss(Produce p, double t) {
        if (p == null) {
            throw new IllegalArgumentException("Produce cannot be null");
        }
        double factor = p.tempFactor(t);
        if (t > p.getIdealMax()) {
            factor = factor * factor;
        }
        return Math.max(0.0, p.getBaseRate() * factor);
    }
}
