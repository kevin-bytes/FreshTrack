package freshtrack;

/**
 * A snapshot of the produce at the end of one simulated hour.
 * Immutable: once recorded, it never changes.
 */
public class Condition {

    private final int hour;            // 0 = start, then 1, 2, 3 ...
    private final String stage;        // e.g. "Open Truck" or "Start"
    private final double temperature;  // degrees Celsius
    private final double freshness;    // 100 (fresh) down to 0 (spoiled)
    private final double quantity;     // kg still good at this point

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
