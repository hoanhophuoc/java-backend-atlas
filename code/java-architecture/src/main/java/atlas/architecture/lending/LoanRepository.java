package atlas.architecture.lending;

import java.util.Optional;

public interface LoanRepository {

    Loan save(Loan loan);

    Optional<Loan> findById(long id);
}
