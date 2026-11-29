package library.domain;

public class Member {

    /** A member can have at most this many items at the same time. */
    public static final int MAX_LOANS = 3;

    private final int id;
    private final String name;

    public Member(int id, String name) {
        if (id <= 0) {
            throw new IllegalArgumentException("Id must be positive");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        this.id = id;
        this.name = name.trim();
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return "#" + id + " " + name;
    }
}
