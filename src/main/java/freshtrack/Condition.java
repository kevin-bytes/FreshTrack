package freshtrack;

/**
 * A snapshot of the produce at the end of one simulated hour.
 * Immutable: once recorded, it never changes.
 */
public class Condition {

    private final int hour;
    private final String stage;
    private final double temperature;
    private final double freshness;
    private final double quantity;

    public Condition(int hour, String stage, double temperature,
                     double freshness, double quantity) {
        this.hour = hour;
        this.stage = stage;
        this.temperature = temperature;
        this.freshness = freshness;
        this.quantity = quantity;
    }

    public int getHour() { return hour; }
    public String getStage() { return stage; }
    public double getTemperature() { return temperature; }
    public double getFreshness() { return freshness; }
    public double getQuantity() { return quantity; }

    @Override
    public String toString() {
        return String.format("Hour %d [%s] %.1f C, freshness %.1f, %.2f kg left",
                hour, stage, temperature, freshness, quantity);
    }
}
