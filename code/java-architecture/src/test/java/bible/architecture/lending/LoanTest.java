package bible.architecture.lending;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class LoanTest {

    private static final LocalDate BORROWED = LocalDate.of(2026, 12, 1);

    @Test
    void borrowCreatesLoanWithDueDateAndDomainEvent() {
        Loan loan = Loan.borrow(new BookId("9780134685991"), new MemberId(7L), BORROWED);

        assertThat(loan.getPeriod().borrowedOn()).isEqualTo(BORROWED);
        assertThat(loan.getPeriod().dueOn()).isEqualTo(BORROWED.plusDays(14));
        assertThat(loan.isReturned()).isFalse();
        assertThat(loan.pullDomainEvents())
                .containsExactly(new BookBorrowed(new BookId("9780134685991"), new MemberId(7L),
                        BORROWED, BORROWED.plusDays(14)));
        assertThat(loan.pullDomainEvents()).isEmpty();
    }

    @Test
    void renewExtendsWithinMaximumPeriodAndRejectsBeyondIt() {
        Loan loan = Loan.borrow(new BookId("9780134685991"), new MemberId(7L), BORROWED);

        loan.renew(BORROWED.plusDays(30));

        assertThat(loan.getPeriod().dueOn()).isEqualTo(BORROWED.plusDays(30));
        assertThatThrownBy(() -> loan.renew(BORROWED.plusDays(31)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must not exceed 30 days");
    }

    @Test
    void returnedLoanCannotBeRenewedOrReturnedAgain() {
        Loan loan = Loan.borrow(new BookId("9780134685991"), new MemberId(7L), BORROWED);
        loan.pullDomainEvents();
        loan.returnBook(BORROWED.plusDays(3));

        assertThat(loan.isReturned()).isTrue();
        assertThat(loan.pullDomainEvents())
                .containsExactly(new BookReturned(new BookId("9780134685991"), new MemberId(7L),
                        BORROWED.plusDays(3)));
        assertThatThrownBy(() -> loan.renew(BORROWED.plusDays(10)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Returned loans cannot be renewed");
        assertThatThrownBy(() -> loan.returnBook(BORROWED.plusDays(4)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("already returned");
    }

    @Test
    void returnBeforeBorrowDateIsRejected() {
        Loan loan = Loan.borrow(new BookId("9780134685991"), new MemberId(7L), BORROWED);

        assertThatThrownBy(() -> loan.returnBook(BORROWED.minusDays(1)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must not be before borrow date");
    }

    @Test
    void overdueIsTrueOnlyAfterDueDateAndBeforeReturn() {
        Loan loan = Loan.borrow(new BookId("9780134685991"), new MemberId(7L), BORROWED);

        assertThat(loan.isOverdue(BORROWED.plusDays(14))).isFalse();
        assertThat(loan.isOverdue(BORROWED.plusDays(15))).isTrue();
        loan.returnBook(BORROWED.plusDays(16));
        assertThat(loan.isOverdue(BORROWED.plusDays(17))).isFalse();
    }

    @Test
    void valueObjectsRejectInvalidInput() {
        assertThatThrownBy(() -> new BookId("123")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new MemberId(0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new LoanPeriod(BORROWED, BORROWED.minusDays(1)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new LoanPeriod(BORROWED, BORROWED.plusDays(31)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
