package library.domain;

/**
 * Common parent of everything that can be borrowed from the library.
 * The subclasses decide how long they can be borrowed and how much the late fee is.
 */
public abstract class LibraryItem implements Comparable<LibraryItem> {

    private final int id;
    private final String title;
    private final int year;
    private boolean available;

    protected LibraryItem(int id, String title, int year) {
        if (id <= 0) {
            throw new IllegalArgumentException("Id must be positive");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }
        if (year < 1000 || year > 2100) {
            throw new IllegalArgumentException("Year must be between 1000 and 2100");
        }
        this.id = id;
        this.title = title.trim();
        this.year = year;
        this.available = true;
    }

    /** How many days the item can be borrowed for. */
    public abstract int getLoanDays();

    /** Late fee for one day in Ft. */
    public abstract int getDailyLateFee();

    public abstract String getTypeName();

    /** Type specific information, e.g. the author of a book. */
    public abstract String getDetails();

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getYear() {
        return year;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    // natural order: by title
    @Override
    public int compareTo(LibraryItem other) {
        return title.compareToIgnoreCase(other.title);
    }

    @Override
    public String toString() {
        return String.format("#%d [%s] %s (%d), %s - %s", id, getTypeName(), title, year,
                getDetails(), available ? "available" : "on loan");
    }
}
