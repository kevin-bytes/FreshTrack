package freshtrack;

public abstract class Produce {

    public static final double DEFAULT_SELLABLE_LIMIT = 60.0;

    protected final String name;
    protected final double idealMin;
    protected final double idealMax;
    protected final double baseRate;
    private final double heatSensitivity;

    protected Produce(String name, double idealMin, double idealMax, double baseRate) {
        this(name, idealMin, idealMax, baseRate, 0.15);
    }

    protected Produce(String name, double idealMin, double idealMax, double baseRate, double heatSensitivity) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name required");
        }
        if (idealMin > idealMax) {
            throw new IllegalArgumentException("Ideal min must be <= ideal max");
        }
        if (baseRate < 0 || heatSensitivity < 0) {
            throw new IllegalArgumentException("Rates must be >= 0");
        }
        this.name = name;
        this.idealMin = idealMin;
        this.idealMax = idealMax;
        this.baseRate = baseRate;
        this.heatSensitivity = heatSensitivity;
    }

    public String getName() {
        return name;
    }

    public double getIdealMin() {
        return idealMin;
    }

    public double getIdealMax() {
        return idealMax;
    }

    public double getSellableLimit() {
        return DEFAULT_SELLABLE_LIMIT;
    }

    public abstract double getBaseRate();

    public double tempFactor(double t) {
        if (t <= idealMax) {
            return 1.0;
        }
        return 1.0 + heatSensitivity * (t - idealMax);
    }

    @Override
    public String toString() {
        return name;
    }
}
