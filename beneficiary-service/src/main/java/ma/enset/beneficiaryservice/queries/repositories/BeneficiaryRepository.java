package ma.enset.beneficiaryservice.queries.repositories;

import ma.enset.beneficiaryservice.queries.entities.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BeneficiaryRepository
    extends JpaRepository<Beneficiary, String> {
}
