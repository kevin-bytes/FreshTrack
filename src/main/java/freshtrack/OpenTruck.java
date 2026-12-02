package freshtrack;

// An open truck follows the outside air: hotter in the afternoon.
public class OpenTruck extends Transport {

    public OpenTruck() {
        super("Open Truck");
    }

    @Override
    public double getTemperature(int hourOfDay) {
        if (hourOfDay >= 12 && hourOfDay <= 16) {
            return 35; // afternoon heat
        }
        return 28; // morning, evening and night
    }
}
