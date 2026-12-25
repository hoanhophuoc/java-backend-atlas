package bible.architecture.lending;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class LoanPersistenceTest {

    @Autowired
    private LoanService loanService;

    @Autowired
    private LoanRepository loanRepository;

    @Test
    void borrowAndReturnRoundTripThroughJpaAdapter() {
        LocalDate borrowedOn = LocalDate.of(2026, 12, 1);
        Loan borrowed = loanService.borrow("9780000000301", 42L, borrowedOn);
        assertThat(borrowed.getId()).isNotNull();

        Loan returned = loanService.returnBook(borrowed.getId(), borrowedOn.plusDays(5));

        assertThat(returned.isReturned()).isTrue();
        assertThat(loanRepository.findById(returned.getId())).get().satisfies(reloaded -> {
            assertThat(reloaded.getBookId()).isEqualTo(new BookId("9780000000301"));
            assertThat(reloaded.getMemberId()).isEqualTo(new MemberId(42L));
            assertThat(reloaded.getPeriod().dueOn()).isEqualTo(borrowedOn.plusDays(14));
            assertThat(reloaded.getReturnedOn()).isEqualTo(borrowedOn.plusDays(5));
            assertThat(reloaded.pullDomainEvents()).isEmpty();
        });
    }

    @Test
    void restoredLoanDoesNotReplayDomainEvents() {
        LocalDate borrowedOn = LocalDate.of(2026, 12, 2);
        Loan borrowed = loanService.borrow("9780000000302", 43L, borrowedOn);

        Loan reloaded = loanRepository.findById(borrowed.getId()).orElseThrow();

        assertThat(reloaded.isReturned()).isFalse();
        assertThat(reloaded.pullDomainEvents()).isEmpty();
    }
}
