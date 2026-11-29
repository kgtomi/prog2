package library.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Connects a member with the item they borrowed. */
public class Loan {

    private final LibraryItem item;
    private final Member member;
    private final LocalDate loanDate;
    private final LocalDate dueDate;

    public Loan(LibraryItem item, Member member, LocalDate loanDate) {
        if (item == null || member == null || loanDate == null) {
            throw new IllegalArgumentException("Loan needs an item, a member and a date");
        }
        this.item = item;
        this.member = member;
        this.loanDate = loanDate;
        // the due date depends on the type of the item
        this.dueDate = loanDate.plusDays(item.getLoanDays());
    }

    public LibraryItem getItem() {
        return item;
    }

    public Member getMember() {
        return member;
    }

    public LocalDate getLoanDate() {
        return loanDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    /** Number of days after the due date, 0 if it is not late. */
    public long getDaysLate(LocalDate date) {
        long days = ChronoUnit.DAYS.between(dueDate, date);
        return Math.max(0, days);
    }

    @Override
    public String toString() {
        return String.format("%s (#%d) -> %s, borrowed %s, due %s",
                item.getTitle(), item.getId(), member.getName(), loanDate, dueDate);
    }
}
