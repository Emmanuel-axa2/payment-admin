package net.javaguides.ledgerservice.repository;

import net.javaguides.ledgerservice.model.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {
}
