package freshtrack;

public abstract class Storage {

    protected String name;
    protected double baseTemp;

    protected Storage(String name, double baseTemp) {
        this.name = name;
        this.baseTemp = baseTemp;
    }

    public String getName() {
        return name;
    }

    public double getBaseTemp() {
        return baseTemp;
    }

    public abstract double tempAt(int hour);
}
