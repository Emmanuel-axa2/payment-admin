package net.javaguides.fraudservice.service;

import net.javaguides.fraudservice.dto.FraudCheckDto;

import java.util.List;

public interface FraudService {
    FraudCheckDto checkFraud(FraudCheckDto fraudCheckDto);
    FraudCheckDto getFraudCheckById(Long id);
    List<FraudCheckDto> getAllFraudChecks();
}
