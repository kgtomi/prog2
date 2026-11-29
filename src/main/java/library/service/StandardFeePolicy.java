package library.service;

import java.time.LocalDate;

import library.domain.Loan;

/** Every late day costs the daily fee of the item. */
public class StandardFeePolicy implements LateFeePolicy {

    @Override
    public int calculateFee(Loan loan, LocalDate returnDate) {
        return (int) loan.getDaysLate(returnDate) * loan.getItem().getDailyLateFee();
    }

    @Override
    public String getName() {
        return "Standard (daily fee for every late day)";
    }
}
