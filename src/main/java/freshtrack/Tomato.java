package freshtrack;

public class Tomato extends Produce {

    public Tomato() {
        super("Tomato", 10.0, 15.0, 1.0, 0.15);
    }

    @Override
    public double getBaseRate() {
        return baseRate;
    }
}
