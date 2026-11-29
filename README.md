# Library Manager

Prog 2 project work: a console application for a small library. The librarian can register
books, DVDs and members, lend items, take them back and see the late fee. Data is saved to a
text file and is still there after a restart.

## Problem statement

In a small library the loans are often kept in a notebook or an Excel sheet, so it is hard to
see what is available, who has it, and how much late fee is due. The **user** is the librarian.
Their **goal** is to keep items, members and loans in one place and get due dates and late fees
calculated automatically. User stories: [docs/user-stories.md](docs/user-stories.md).

## Prerequisites

- JDK 17 or newer
- Maven 3.8 or newer

## Build and run

```
mvn clean package
java -jar target/library-manager-1.0.0.jar
```

Data is saved to `data/library.txt`. If it does not exist, the program starts with sample data.

## Sample usage

```
===== Library Manager =====
 1. List items          6. Borrow item
 2. Add book            7. Return item
 3. Add DVD             8. List loans
 4. List members        9. Change late fee policy
 5. Add member          0. Save and exit
Choose: 6
Member id: 1
Item id: 4
OK, it has to be returned by 2026-12-06 (7 days).

Choose: 7
Item id: 4
Return date (yyyy-mm-dd, empty = today): 2026-12-20
Returned late, fee to pay: 2800 Ft
```

To try the late fee, type a later date at "Return item".

## Implemented requirements

| Requirement | Where |
|---|---|
| Encapsulation | private fields, validating constructors in `LibraryItem`, `Member`; `Library` returns read-only lists |
| Abstraction | abstract class `LibraryItem`, interface `LateFeePolicy` |
| Inheritance, polymorphism | `Book` and `Dvd` extend `LibraryItem` and override `getLoanDays()`, `getDailyLateFee()`, `getDetails()` |
| Relationships | `Library` has many items, members and loans; a `Loan` links one `Member` and one `LibraryItem` |
| Collections, generics, sorting | `ArrayList<T>`, `Comparable` (by title), lambda (by due date) |
| Exceptions | custom checked `LibraryException`; `IllegalArgumentException` for invalid data |
| Persistence | `FileStorage`, text file, try-with-resources |
| Build | Maven |

Packages: `library.domain`, `library.service`, `library.persistence`, `library.ui`.

## Design pattern: Strategy

**Problem:** the late fee can be calculated in different ways (every late day, or with a
maximum). An `if-else` chain in `Library.returnItem()` would need changing for every new rule.

**Classes:** `LateFeePolicy` (strategy interface), `StandardFeePolicy` and `CappedFeePolicy`
(concrete strategies), `Library` (context, calls the policy in `returnItem()`), `ConsoleMenu`
(changes the policy at runtime, menu 9).

**Benefit:** `Library` does not know how the fee is calculated; a new rule is a new class.

UML class diagram: [docs/uml.md](docs/uml.md).

## Design decisions

- `LibraryItem` is an abstract class because items share fields and validation.
- Loan period and daily fee belong to the item type; the total fee belongs to the policy.
- `LibraryException` is checked so a broken library rule cannot be ignored.
- Loans are stored only in `Library`, so nothing is kept in two places.
- Plain text file instead of JSON, so no extra library is needed.
- If the data file is broken the program stops instead of starting empty and overwriting it.

## Known limitations

- Items and members cannot be edited or deleted.
- No loan history; the selected fee policy is not saved.
- A `;` in a title or name is replaced with `,` when saving.
- One user, no login. No automated tests.

## Contributors

- Tamás Kisgadó (HQDRG3)
