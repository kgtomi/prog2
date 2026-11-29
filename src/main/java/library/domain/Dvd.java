package library.domain;

public class Dvd extends LibraryItem {

    private final int lengthMinutes;

    public Dvd(int id, String title, int year, int lengthMinutes) {
        super(id, title, year);
        if (lengthMinutes <= 0) {
            throw new IllegalArgumentException("Length must be positive");
        }
        this.lengthMinutes = lengthMinutes;
    }

    public int getLengthMinutes() {
        return lengthMinutes;
    }

    // DVDs are more popular so they have to be brought back sooner
    @Override
    public int getLoanDays() {
        return 7;
    }

    @Override
    public int getDailyLateFee() {
        return 200;
    }

    @Override
    public String getTypeName() {
        return "DVD";
    }

    @Override
    public String getDetails() {
        return lengthMinutes + " min";
    }
}
