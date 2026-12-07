package ma.enset.transferservice.queries.repositories;

import ma.enset.transferservice.queries.entities.Transfer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransferRepository
    extends JpaRepository<Transfer, String> {
}
