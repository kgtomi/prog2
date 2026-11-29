package library.service;

import java.time.LocalDate;

import library.domain.Loan;

/** Same as the standard policy but the fee cannot go above a maximum. */
public class CappedFeePolicy implements LateFeePolicy {

    private final int maxFee;

    public CappedFeePolicy(int maxFee) {
        if (maxFee < 0) {
            throw new IllegalArgumentException("Max fee cannot be negative");
        }
        this.maxFee = maxFee;
    }

    @Override
    public int calculateFee(Loan loan, LocalDate returnDate) {
        int fee = (int) loan.getDaysLate(returnDate) * loan.getItem().getDailyLateFee();
        return Math.min(fee, maxFee);
    }

    @Override
    public String getName() {
        return "Capped (max " + maxFee + " Ft)";
    }
}
