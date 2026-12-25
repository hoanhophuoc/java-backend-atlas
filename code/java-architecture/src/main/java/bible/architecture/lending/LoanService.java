package bible.architecture.lending;

import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoanService {

    private final LoanRepository loans;

    public LoanService(LoanRepository loans) {
        this.loans = loans;
    }

    @Transactional
    public Loan borrow(String isbn, long memberId, LocalDate borrowedOn) {
        Loan loan = Loan.borrow(new BookId(isbn), new MemberId(memberId), borrowedOn);
        return loans.save(loan);
    }

    @Transactional
    public Loan returnBook(long loanId, LocalDate returnedOn) {
        Loan loan = loans.findById(loanId)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found: " + loanId));
        loan.returnBook(returnedOn);
        return loans.save(loan);
    }
}
