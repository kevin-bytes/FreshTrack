package freshtrack;

public class Maize extends Produce {

    public Maize() {
        super("Maize", 0.0, 4.0, 0.5, 0.12);
    }

    @Override
    public double getBaseRate() {
        return baseRate;
    }
}
