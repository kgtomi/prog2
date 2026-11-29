package library.domain;

public class Book extends LibraryItem {

    private final String author;

    public Book(int id, String title, int year, String author) {
        super(id, title, year);
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Author cannot be empty");
        }
        this.author = author.trim();
    }

    public String getAuthor() {
        return author;
    }

    @Override
    public int getLoanDays() {
        return 21;
    }

    @Override
    public int getDailyLateFee() {
        return 50;
    }

    @Override
    public String getTypeName() {
        return "Book";
    }

    @Override
    public String getDetails() {
        return "by " + author;
    }
}
