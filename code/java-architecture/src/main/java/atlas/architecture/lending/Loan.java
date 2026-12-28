package atlas.architecture.lending;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Loan {

    private final Long id;
    private final BookId bookId;
    private final MemberId memberId;
    private LoanPeriod period;
    private LocalDate returnedOn;
    private final List<Object> domainEvents = new ArrayList<>();

    private Loan(Long id, BookId bookId, MemberId memberId, LoanPeriod period, LocalDate returnedOn) {
        this.id = id;
        this.bookId = bookId;
        this.memberId = memberId;
        this.period = period;
        this.returnedOn = returnedOn;
    }

    public static Loan borrow(BookId bookId, MemberId memberId, LocalDate borrowedOn) {
        if (bookId == null || memberId == null || borrowedOn == null) {
            throw new IllegalArgumentException("Book, member, and borrow date are required");
        }
        LoanPeriod period = new LoanPeriod(borrowedOn, borrowedOn.plusDays(14));
        Loan loan = new Loan(null, bookId, memberId, period, null);
        loan.domainEvents.add(new BookBorrowed(bookId, memberId, borrowedOn, period.dueOn()));
        return loan;
    }

    public static Loan restore(Long id, BookId bookId, MemberId memberId, LoanPeriod period, LocalDate returnedOn) {
        return new Loan(id, bookId, memberId, period, returnedOn);
    }

    public void renew(LocalDate newDueOn) {
        if (returnedOn != null) {
            throw new IllegalStateException("Returned loans cannot be renewed");
        }
        period = period.withDueOn(newDueOn);
    }

    public void returnBook(LocalDate returnedOn) {
        if (returnedOn == null) {
            throw new IllegalArgumentException("Return date is required");
        }
        if (this.returnedOn != null) {
            throw new IllegalStateException("Loan is already returned");
        }
        if (returnedOn.isBefore(period.borrowedOn())) {
            throw new IllegalArgumentException("Return date must not be before borrow date");
        }
        this.returnedOn = returnedOn;
        domainEvents.add(new BookReturned(bookId, memberId, returnedOn));
    }

    public boolean isReturned() {
        return returnedOn != null;
    }

    public boolean isOverdue(LocalDate today) {
        return !isReturned() && period.isOverdue(today);
    }

    public List<Object> pullDomainEvents() {
        List<Object> pulled = List.copyOf(domainEvents);
        domainEvents.clear();
        return pulled;
    }

    public Long getId() {
        return id;
    }

    public BookId getBookId() {
        return bookId;
    }

    public MemberId getMemberId() {
        return memberId;
    }

    public LoanPeriod getPeriod() {
        return period;
    }

    public LocalDate getReturnedOn() {
        return returnedOn;
    }
}
