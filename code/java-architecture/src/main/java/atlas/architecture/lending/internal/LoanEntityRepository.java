package atlas.architecture.lending.internal;

import org.springframework.data.jpa.repository.JpaRepository;

interface LoanEntityRepository extends JpaRepository<LoanEntity, Long> {
}
