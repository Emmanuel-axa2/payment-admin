package net.javaguides.fraudservice.repository;

import net.javaguides.fraudservice.model.FraudCheck;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FraudCheckRepository extends JpaRepository<FraudCheck, Long> {
}
