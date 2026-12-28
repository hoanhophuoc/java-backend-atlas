package atlas.architecture.lending.internal;

import atlas.architecture.lending.BookId;
import atlas.architecture.lending.Loan;
import atlas.architecture.lending.LoanPeriod;
import atlas.architecture.lending.MemberId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "loans")
class LoanEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 13)
    private String isbn;

    @Column(nullable = false)
    private long memberId;

    @Column(nullable = false)
    private LocalDate borrowedOn;

    @Column(nullable = false)
    private LocalDate dueOn;

    private LocalDate returnedOn;

    protected LoanEntity() {
    }

    private LoanEntity(String isbn, long memberId, LocalDate borrowedOn, LocalDate dueOn, LocalDate returnedOn) {
        this.isbn = isbn;
        this.memberId = memberId;
        this.borrowedOn = borrowedOn;
        this.dueOn = dueOn;
        this.returnedOn = returnedOn;
    }

    static LoanEntity from(Loan loan) {
        return new LoanEntity(loan.getBookId().value(), loan.getMemberId().value(),
                loan.getPeriod().borrowedOn(), loan.getPeriod().dueOn(), loan.getReturnedOn());
    }

    void updateFrom(Loan loan) {
        this.dueOn = loan.getPeriod().dueOn();
        this.returnedOn = loan.getReturnedOn();
    }

    Loan toDomain() {
        return Loan.restore(id, new BookId(isbn), new MemberId(memberId),
                new LoanPeriod(borrowedOn, dueOn), returnedOn);
    }
}
