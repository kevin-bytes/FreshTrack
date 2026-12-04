package freshtrack;

public class RefrigeratedTruck extends Transport {

    public RefrigeratedTruck() {
        super("Refrigerated truck", 8.0);
    }

    @Override
    public double tempAt(int hour) {
        if (hour < 0) {
            throw new IllegalArgumentException("Hour cannot be negative: " + hour);
        }
        return baseTemp + ((hour % 4 == 0) ? 0.5 : 0.0);
    }
}
