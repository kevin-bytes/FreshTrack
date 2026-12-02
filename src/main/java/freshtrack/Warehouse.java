package freshtrack;

// A normal warehouse has a roof, so it is a little cooler than outside,
// but it still warms up in the afternoon.
public class Warehouse extends Storage {

    public Warehouse() {
        super("Warehouse");
    }

    @Override
    public double getTemperature(int hourOfDay) {
        if (hourOfDay >= 12 && hourOfDay <= 16) {
            return 31; // afternoon heat
        }
        return 26;
    }
}
