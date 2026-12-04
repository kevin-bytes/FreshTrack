package freshtrack;

public class ColdRoom extends Storage {

    public ColdRoom() {
        super("Cold room", 4.0);
    }

    @Override
    public double tempAt(int hour) {
        if (hour < 0) {
            throw new IllegalArgumentException("Hour cannot be negative: " + hour);
        }
        return baseTemp + ((hour % 6 == 0) ? 0.5 : 0.0);
    }
}
