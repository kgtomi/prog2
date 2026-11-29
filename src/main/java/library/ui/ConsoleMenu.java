package library.ui;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

import library.domain.Book;
import library.domain.Dvd;
import library.domain.LibraryException;
import library.domain.LibraryItem;
import library.domain.Loan;
import library.domain.Member;
import library.persistence.FileStorage;
import library.service.CappedFeePolicy;
import library.service.Library;
import library.service.StandardFeePolicy;

/** Text menu of the program. Only this class reads from and writes to the console. */
public class ConsoleMenu {

    private final Library library;
    private final FileStorage storage;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleMenu(Library library, FileStorage storage) {
        this.library = library;
        this.storage = storage;
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.hasNextLine() ? scanner.nextLine().trim() : "0";
            try {
                switch (choice) {
                    case "1": listItems(); break;
                    case "2": addBook(); break;
                    case "3": addDvd(); break;
                    case "4": listMembers(); break;
                    case "5": addMember(); break;
                    case "6": borrowItem(); break;
                    case "7": returnItem(); break;
                    case "8": listLoans(); break;
                    case "9": changeFeePolicy(); break;
                    case "0": running = false; break;
                    default: System.out.println("Unknown option, please choose from the menu.");
                }
            } catch (LibraryException | IllegalArgumentException e) {
                // broken library rule or invalid data, the menu just continues
                System.out.println("Error: " + e.getMessage());
            }
        }
        save();
        System.out.println("Bye!");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("===== Library Manager =====");
        System.out.println(" 1. List items");
        System.out.println(" 2. Add book");
        System.out.println(" 3. Add DVD");
        System.out.println(" 4. List members");
        System.out.println(" 5. Add member");
        System.out.println(" 6. Borrow item");
        System.out.println(" 7. Return item");
        System.out.println(" 8. List loans");
        System.out.println(" 9. Change late fee policy (now: " + library.getFeePolicy().getName() + ")");
        System.out.println(" 0. Save and exit");
        System.out.print("Choose: ");
    }

    private void listItems() {
        List<LibraryItem> items = library.getItemsByTitle();
        if (items.isEmpty()) {
            System.out.println("No items.");
        }
        for (LibraryItem item : items) {
            System.out.println(item);
        }
    }

    private void addBook() throws LibraryException {
        String title = readText("Title: ");
        int year = readInt("Year: ");
        String author = readText("Author: ");
        Book book = new Book(library.nextItemId(), title, year, author);
        library.addItem(book);
        save();
        System.out.println("Added: " + book);
    }

    private void addDvd() throws LibraryException {
        String title = readText("Title: ");
        int year = readInt("Year: ");
        int minutes = readInt("Length in minutes: ");
        Dvd dvd = new Dvd(library.nextItemId(), title, year, minutes);
        library.addItem(dvd);
        save();
        System.out.println("Added: " + dvd);
    }

    private void listMembers() {
        if (library.getMembers().isEmpty()) {
            System.out.println("No members.");
        }
        for (Member m : library.getMembers()) {
            System.out.println(m + " - " + library.getLoansOf(m).size() + " item(s) on loan");
        }
    }

    private void addMember() throws LibraryException {
        String name = readText("Name: ");
        Member member = new Member(library.nextMemberId(), name);
        library.addMember(member);
        save();
        System.out.println("Added: " + member);
    }

    private void borrowItem() throws LibraryException {
        int memberId = readInt("Member id: ");
        int itemId = readInt("Item id: ");
        Loan loan = library.borrowItem(memberId, itemId, LocalDate.now());
        save();
        System.out.println("OK, it has to be returned by " + loan.getDueDate()
                + " (" + loan.getItem().getLoanDays() + " days).");
    }

    private void returnItem() throws LibraryException {
        int itemId = readInt("Item id: ");
        LocalDate date = readDate("Return date (yyyy-mm-dd, empty = today): ");
        int fee = library.returnItem(itemId, date);
        save();
        if (fee > 0) {
            System.out.println("Returned late, fee to pay: " + fee + " Ft");
        } else {
            System.out.println("Returned, nothing to pay.");
        }
    }

    private void listLoans() {
        List<Loan> loans = library.getLoansByDueDate();
        if (loans.isEmpty()) {
            System.out.println("No active loans.");
        }
        LocalDate today = LocalDate.now();
        for (Loan loan : loans) {
            long late = loan.getDaysLate(today);
            System.out.println(loan + (late > 0 ? "  <-- " + late + " day(s) LATE" : ""));
        }
    }

    private void changeFeePolicy() {
        System.out.println("1. Standard");
        System.out.println("2. Capped at 2000 Ft");
        String choice = readText("Policy: ");
        switch (choice) {
            case "1": library.setFeePolicy(new StandardFeePolicy()); break;
            case "2": library.setFeePolicy(new CappedFeePolicy(2000)); break;
            default:
                System.out.println("Unknown policy, nothing changed.");
                return;
        }
        System.out.println("Policy is now: " + library.getFeePolicy().getName());
    }

    private void save() {
        try {
            storage.save(library);
        } catch (IOException e) {
            System.out.println("Could not save the data: " + e.getMessage());
        }
    }

    // ----- input helpers, they ask again until the input is valid -----

    private String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String text = scanner.nextLine().trim();
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println("This cannot be empty.");
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please type a whole number.");
            }
        }
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String text = scanner.nextLine().trim();
            if (text.isEmpty()) {
                return LocalDate.now();
            }
            try {
                return LocalDate.parse(text);
            } catch (DateTimeParseException e) {
                System.out.println("Wrong date format, example: 2026-11-29");
            }
        }
    }
}
