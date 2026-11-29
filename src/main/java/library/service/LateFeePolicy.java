package library.service;

import java.time.LocalDate;

import library.domain.Loan;

/** Strategy interface: decides how much has to be paid when an item is returned. */
public interface LateFeePolicy {

    int calculateFee(Loan loan, LocalDate returnDate);

    String getName();
}
