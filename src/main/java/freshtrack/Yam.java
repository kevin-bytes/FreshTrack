package freshtrack;

public class Yam extends Produce {

    private static final double CHILLING_SENSITIVITY = 0.8;

    public Yam() {
        super("Yam", 12.0, 16.0, 0.3, 0.05);
    }

    @Override
    public double getBaseRate() {
        return baseRate;
    }

    @Override
    public double tempFactor(double t) {
        if (t < idealMin) {
            return 1.0 + CHILLING_SENSITIVITY * (idealMin - t);
        }
        return super.tempFactor(t);
    }
}
