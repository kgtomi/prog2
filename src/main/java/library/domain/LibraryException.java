package library.domain;

/**
 * Thrown when a library rule is broken, for example somebody wants to
 * borrow an item that is already on loan.
 */
public class LibraryException extends Exception {

    public LibraryException(String message) {
        super(message);
    }
}
