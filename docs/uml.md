# UML class diagram

The diagram is written in Mermaid, GitHub and GitLab show it as a picture, and the source
below can be edited (also on https://mermaid.live).

```mermaid
classDiagram
    direction LR

    class LibraryItem {
        <<abstract>>
        -int id
        -String title
        -int year
        -boolean available
        #LibraryItem(int id, String title, int year)
        +getLoanDays()* int
        +getDailyLateFee()* int
        +getTypeName()* String
        +getDetails()* String
        +getId() int
        +getTitle() String
        +getYear() int
        +isAvailable() boolean
        +setAvailable(boolean available)
        +compareTo(LibraryItem other) int
    }

    class Book {
        -String author
        +Book(int id, String title, int year, String author)
        +getAuthor() String
        +getLoanDays() int
        +getDailyLateFee() int
    }

    class Dvd {
        -int lengthMinutes
        +Dvd(int id, String title, int year, int lengthMinutes)
        +getLengthMinutes() int
        +getLoanDays() int
        +getDailyLateFee() int
    }

    class Member {
        +int MAX_LOANS$
        -int id
        -String name
        +Member(int id, String name)
        +getId() int
        +getName() String
    }

    class Loan {
        -LocalDate loanDate
        -LocalDate dueDate
        +Loan(LibraryItem item, Member member, LocalDate loanDate)
        +getItem() LibraryItem
        +getMember() Member
        +getLoanDate() LocalDate
        +getDueDate() LocalDate
        +getDaysLate(LocalDate date) long
    }

    class LibraryException {
        +LibraryException(String message)
    }

    class Library {
        +addItem(LibraryItem item)
        +addMember(Member member)
        +findItem(int id) LibraryItem
        +findMember(int id) Member
        +borrowItem(int memberId, int itemId, LocalDate date) Loan
        +returnItem(int itemId, LocalDate date) int
        +getLoansOf(Member member) List~Loan~
        +getItemsByTitle() List~LibraryItem~
        +getLoansByDueDate() List~Loan~
        +setFeePolicy(LateFeePolicy policy)
        +getFeePolicy() LateFeePolicy
    }

    class LateFeePolicy {
        <<interface>>
        +calculateFee(Loan loan, LocalDate returnDate) int
        +getName() String
    }

    class StandardFeePolicy
    class CappedFeePolicy {
        -int maxFee
        +CappedFeePolicy(int maxFee)
    }

    class FileStorage {
        -Path file
        +FileStorage(Path file)
        +exists() boolean
        +save(Library library)
        +load() Library
    }

    class ConsoleMenu {
        -Scanner scanner
        +ConsoleMenu(Library library, FileStorage storage)
        +run()
    }

    class Main {
        +main(String[] args)$
    }

    LibraryItem <|-- Book
    LibraryItem <|-- Dvd
    Exception <|-- LibraryException

    LateFeePolicy <|.. StandardFeePolicy
    LateFeePolicy <|.. CappedFeePolicy

    Library "1" o-- "0..*" LibraryItem : items
    Library "1" o-- "0..*" Member : members
    Library "1" *-- "0..*" Loan : loans
    Library "1" --> "1" LateFeePolicy : feePolicy

    Loan "0..1" --> "1" LibraryItem : item
    Loan "0..3" --> "1" Member : member

    Library ..> LibraryException : throws
    LateFeePolicy ..> Loan : uses

    ConsoleMenu --> "1" Library
    ConsoleMenu --> "1" FileStorage
    FileStorage ..> Library : saves / loads
    Main ..> ConsoleMenu : creates
```

## Notes

- An item can be in at most one active loan (`0..1`), a member can have at most 3 (`0..3`,
  `Member.MAX_LOANS`). These rules are checked in `Library.borrowItem()`.
- The loans are created and deleted by `Library` (composition), items and members are only
  collected by it (aggregation).
- `getTypeName()` and `getDetails()` are also overridden in `Book` and `Dvd`, they are left out
  from the subclasses in the diagram to keep it smaller.

## Strategy pattern in the diagram

| Role | Class |
|---|---|
| Strategy | `LateFeePolicy` |
| Concrete strategies | `StandardFeePolicy`, `CappedFeePolicy` |
| Context | `Library` (`feePolicy` field, used in `returnItem()`) |
| Client | `ConsoleMenu` (menu 9 calls `setFeePolicy()`) |

The longer explanation is in the README.
