package library.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import library.domain.LibraryException;
import library.domain.LibraryItem;
import library.domain.Loan;
import library.domain.Member;

/** Holds the items, members and loans and checks the rules of the library. */
public class Library {

    private final List<LibraryItem> items = new ArrayList<>();
    private final List<Member> members = new ArrayList<>();
    private final List<Loan> loans = new ArrayList<>();
    private LateFeePolicy feePolicy = new StandardFeePolicy();

    public void addItem(LibraryItem item) throws LibraryException {
        for (LibraryItem i : items) {
            if (i.getId() == item.getId()) {
                throw new LibraryException("There is already an item with id " + item.getId());
            }
        }
        items.add(item);
    }

    public void addMember(Member member) throws LibraryException {
        for (Member m : members) {
            if (m.getId() == member.getId()) {
                throw new LibraryException("There is already a member with id " + member.getId());
            }
        }
        members.add(member);
    }

    public int nextItemId() {
        int max = 0;
        for (LibraryItem i : items) {
            max = Math.max(max, i.getId());
        }
        return max + 1;
    }

    public int nextMemberId() {
        int max = 0;
        for (Member m : members) {
            max = Math.max(max, m.getId());
        }
        return max + 1;
    }

    public LibraryItem findItem(int id) throws LibraryException {
        for (LibraryItem i : items) {
            if (i.getId() == id) {
                return i;
            }
        }
        throw new LibraryException("No item with id " + id);
    }

    public Member findMember(int id) throws LibraryException {
        for (Member m : members) {
            if (m.getId() == id) {
                return m;
            }
        }
        throw new LibraryException("No member with id " + id);
    }

    public Loan borrowItem(int memberId, int itemId, LocalDate date) throws LibraryException {
        Member member = findMember(memberId);
        LibraryItem item = findItem(itemId);
        if (!item.isAvailable()) {
            throw new LibraryException("'" + item.getTitle() + "' is already on loan");
        }
        if (getLoansOf(member).size() >= Member.MAX_LOANS) {
            throw new LibraryException(member.getName() + " already has "
                    + Member.MAX_LOANS + " items, something has to be returned first");
        }
        Loan loan = new Loan(item, member, date);
        loans.add(loan);
        item.setAvailable(false);
        return loan;
    }

    /**
     * Returns the item to the library.
     *
     * @return the late fee that has to be paid (0 if it was returned in time)
     */
    public int returnItem(int itemId, LocalDate date) throws LibraryException {
        LibraryItem item = findItem(itemId);
        Loan loan = null;
        for (Loan l : loans) {
            if (l.getItem() == item) {
                loan = l;
            }
        }
        if (loan == null) {
            throw new LibraryException("'" + item.getTitle() + "' is not on loan");
        }
        if (date.isBefore(loan.getLoanDate())) {
            throw new LibraryException("Return date cannot be before the loan date ("
                    + loan.getLoanDate() + ")");
        }
        int fee = feePolicy.calculateFee(loan, date);
        loans.remove(loan);
        item.setAvailable(true);
        return fee;
    }

    public List<Loan> getLoansOf(Member member) {
        List<Loan> result = new ArrayList<>();
        for (Loan l : loans) {
            if (l.getMember() == member) {
                result.add(l);
            }
        }
        return result;
    }

    /** Items sorted by title (the natural order of LibraryItem). */
    public List<LibraryItem> getItemsByTitle() {
        List<LibraryItem> sorted = new ArrayList<>(items);
        Collections.sort(sorted);
        return sorted;
    }

    /** Loans sorted by due date, the most urgent one is first. */
    public List<Loan> getLoansByDueDate() {
        List<Loan> sorted = new ArrayList<>(loans);
        sorted.sort((a, b) -> a.getDueDate().compareTo(b.getDueDate()));
        return sorted;
    }

    // the getters give back read-only lists so the lists can only be changed through this class
    public List<LibraryItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public List<Member> getMembers() {
        return Collections.unmodifiableList(members);
    }

    public List<Loan> getLoans() {
        return Collections.unmodifiableList(loans);
    }

    public LateFeePolicy getFeePolicy() {
        return feePolicy;
    }

    public void setFeePolicy(LateFeePolicy feePolicy) {
        if (feePolicy == null) {
            throw new IllegalArgumentException("Fee policy cannot be null");
        }
        this.feePolicy = feePolicy;
    }
}
