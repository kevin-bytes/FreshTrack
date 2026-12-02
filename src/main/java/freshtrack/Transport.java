package freshtrack;

// A vehicle that carries produce. Each type of truck decides its own temperature.
public abstract class Transport {
    private String name;

    public Transport(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    // hourOfDay is 0-23. Each subclass gives its own temperature rule.
    public abstract double getTemperature(int hourOfDay);
}
