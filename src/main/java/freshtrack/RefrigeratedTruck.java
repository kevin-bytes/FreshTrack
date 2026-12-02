package freshtrack;

// A refrigerated truck keeps the same cool temperature all day.
public class RefrigeratedTruck extends Transport {

    public RefrigeratedTruck() {
        super("Refrigerated Truck");
    }

    @Override
    public double getTemperature(int hourOfDay) {
        return 10;
    }
}
