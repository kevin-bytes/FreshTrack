package freshtrack;

// A place where produce is kept. Each type of storage decides its own temperature.
public abstract class Storage {
    private String name;

    public Storage(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    // hourOfDay is 0-23. Each subclass gives its own temperature rule.
    public abstract double getTemperature(int hourOfDay);
}
