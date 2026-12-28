package atlas.architecture.lending;

import java.time.LocalDate;

public record LoanPeriod(LocalDate borrowedOn, LocalDate dueOn) {

    public static final int MAX_DAYS = 30;

    public LoanPeriod {
        if (borrowedOn == null || dueOn == null) {
            throw new IllegalArgumentException("Loan dates must not be null");
        }
        if (dueOn.isBefore(borrowedOn)) {
            throw new IllegalArgumentException("Due date must not be before borrow date");
        }
        if (dueOn.isAfter(borrowedOn.plusDays(MAX_DAYS))) {
            throw new IllegalArgumentException("Loan period must not exceed " + MAX_DAYS + " days");
        }
    }

    public LoanPeriod withDueOn(LocalDate newDueOn) {
        return new LoanPeriod(borrowedOn, newDueOn);
    }

    public boolean isOverdue(LocalDate today) {
        return today.isAfter(dueOn);
    }
}
