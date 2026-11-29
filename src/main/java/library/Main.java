package library;

import java.io.IOException;
import java.nio.file.Path;

import library.domain.Book;
import library.domain.Dvd;
import library.domain.LibraryException;
import library.domain.Member;
import library.persistence.FileStorage;
import library.service.Library;
import library.ui.ConsoleMenu;

public class Main {

    public static void main(String[] args) {
        FileStorage storage = new FileStorage(Path.of("data", "library.txt"));
        Library library;

        if (storage.exists()) {
            try {
                library = storage.load();
                System.out.println("Loaded " + library.getItems().size() + " items and "
                        + library.getMembers().size() + " members.");
            } catch (IOException e) {
                // we stop here, otherwise the next save would overwrite the broken file
                System.out.println("Could not load the data file: " + e.getMessage());
                System.out.println("Fix or delete the file and start the program again.");
                return;
            }
        } else {
            System.out.println("No data file found, starting with some sample data.");
            library = createSampleLibrary();
        }

        new ConsoleMenu(library, storage).run();
    }

    private static Library createSampleLibrary() {
        Library library = new Library();
        try {
            library.addItem(new Book(1, "The Hobbit", 1937, "J. R. R. Tolkien"));
            library.addItem(new Book(2, "Clean Code", 2008, "Robert C. Martin"));
            library.addItem(new Book(3, "Egri csillagok", 1899, "Gardonyi Geza"));
            library.addItem(new Dvd(4, "Inception", 2010, 148));
            library.addItem(new Dvd(5, "The Matrix", 1999, 136));
            library.addMember(new Member(1, "Kiss Anna"));
            library.addMember(new Member(2, "Nagy Peter"));
        } catch (LibraryException e) {
            // cannot happen, the ids above are all different
            throw new IllegalStateException(e);
        }
        return library;
    }
}
