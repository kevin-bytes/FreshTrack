package freshtrack;

public abstract class Transport {

    protected String name;
    protected double baseTemp;

    protected Transport(String name, double baseTemp) {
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
