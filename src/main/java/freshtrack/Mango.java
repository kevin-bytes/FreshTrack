package freshtrack;

public class Mango extends Produce {

    public Mango() {
        super("Mango", 10.0, 13.0, 0.8, 0.20);
    }

    @Override
    public double getBaseRate() {
        return baseRate;
    }
}
