package freshtrack;

public class OpenTruck extends Transport {

    public OpenTruck() {
        super("Open truck", 31.0);
    }

    @Override
    public double tempAt(int hour) {
        if (hour < 0) {
            throw new IllegalArgumentException("Hour cannot be negative: " + hour);
        }
        double cycle = Math.sin(Math.PI * (hour % 24) / 12.0);
        return baseTemp + Math.max(0.0, cycle) * 4.0;
    }
}
