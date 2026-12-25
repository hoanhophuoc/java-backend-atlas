package bible.architecture.lending.internal;

import bible.architecture.lending.Loan;
import bible.architecture.lending.LoanRepository;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
class JpaLoanRepository implements LoanRepository {

    private final LoanEntityRepository entities;

    JpaLoanRepository(LoanEntityRepository entities) {
        this.entities = entities;
    }

    @Override
    public Loan save(Loan loan) {
        if (loan.getId() != null) {
            LoanEntity existing = entities.findById(loan.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Loan not found: " + loan.getId()));
            existing.updateFrom(loan);
            return entities.saveAndFlush(existing).toDomain();
        }
        return entities.saveAndFlush(LoanEntity.from(loan)).toDomain();
    }

    @Override
    public Optional<Loan> findById(long id) {
        return entities.findById(id).map(LoanEntity::toDomain);
    }
}
