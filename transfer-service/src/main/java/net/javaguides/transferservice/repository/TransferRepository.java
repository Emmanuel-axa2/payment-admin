package net.javaguides.transferservice.repository;

import net.javaguides.transferservice.model.Transfer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransferRepository extends JpaRepository<Transfer, Long> {
}
