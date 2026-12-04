package freshtrack;

// A cold room keeps the same cool temperature all day.
public class ColdRoom extends Storage {

    public ColdRoom() {
        super("Cold Room");
    }

    @Override
    public double getTemperature(int hourOfDay) {
        return 8;
    }
}
