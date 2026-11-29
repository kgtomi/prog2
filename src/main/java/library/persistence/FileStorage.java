package library.persistence;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import library.domain.Book;
import library.domain.Dvd;
import library.domain.LibraryException;
import library.domain.LibraryItem;
import library.domain.Loan;
import library.domain.Member;
import library.service.Library;

/**
 * Saves the library into a simple text file and reads it back.
 * One line is one object, the fields are separated with ';'.
 *
 * BOOK;id;title;year;author
 * DVD;id;title;year;minutes
 * MEMBER;id;name
 * LOAN;itemId;memberId;loanDate
 */
public class FileStorage {

    private static final String SEP = ";";

    private final Path file;

    public FileStorage(Path file) {
        this.file = file;
    }

    public boolean exists() {
        return Files.exists(file);
    }

    public void save(Library library) throws IOException {
        if (file.getParent() != null) {
            Files.createDirectories(file.getParent());
        }
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(file, StandardCharsets.UTF_8))) {
            for (LibraryItem item : library.getItems()) {
                if (item instanceof Book) {
                    Book b = (Book) item;
                    out.println("BOOK" + SEP + b.getId() + SEP + clean(b.getTitle()) + SEP
                            + b.getYear() + SEP + clean(b.getAuthor()));
                } else if (item instanceof Dvd) {
                    Dvd d = (Dvd) item;
                    out.println("DVD" + SEP + d.getId() + SEP + clean(d.getTitle()) + SEP
                            + d.getYear() + SEP + d.getLengthMinutes());
                }
            }
            for (Member m : library.getMembers()) {
                out.println("MEMBER" + SEP + m.getId() + SEP + clean(m.getName()));
            }
            for (Loan l : library.getLoans()) {
                out.println("LOAN" + SEP + l.getItem().getId() + SEP + l.getMember().getId()
                        + SEP + l.getLoanDate());
            }
        }
    }

    public Library load() throws IOException {
        Library library = new Library();
        try (BufferedReader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = in.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                try {
                    readLine(library, line.split(SEP));
                } catch (LibraryException | RuntimeException e) {
                    // wrong number, wrong date, missing field, unknown id...
                    throw new IOException("Bad data in " + file + " at line " + lineNumber
                            + ": " + e.getMessage());
                }
            }
        }
        return library;
    }

    private void readLine(Library library, String[] p) throws LibraryException {
        switch (p[0]) {
            case "BOOK":
                library.addItem(new Book(Integer.parseInt(p[1]), p[2], Integer.parseInt(p[3]), p[4]));
                break;
            case "DVD":
                library.addItem(new Dvd(Integer.parseInt(p[1]), p[2], Integer.parseInt(p[3]),
                        Integer.parseInt(p[4])));
                break;
            case "MEMBER":
                library.addMember(new Member(Integer.parseInt(p[1]), p[2]));
                break;
            case "LOAN":
                // items and members are written before the loans so they already exist here
                library.borrowItem(Integer.parseInt(p[2]), Integer.parseInt(p[1]), LocalDate.parse(p[3]));
                break;
            default:
                throw new LibraryException("unknown line type '" + p[0] + "'");
        }
    }

    // the separator cannot be inside a field, otherwise the file could not be read back
    private String clean(String text) {
        return text.replace(SEP, ",");
    }
}
