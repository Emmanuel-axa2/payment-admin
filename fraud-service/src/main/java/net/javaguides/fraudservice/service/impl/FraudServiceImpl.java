package net.javaguides.fraudservice.service.impl;

import lombok.AllArgsConstructor;
import net.javaguides.fraudservice.dto.FraudCheckDto;
import net.javaguides.fraudservice.mapper.FraudCheckMapper;
import net.javaguides.fraudservice.model.FraudCheck;
import net.javaguides.fraudservice.repository.FraudCheckRepository;
import net.javaguides.fraudservice.service.FraudService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class FraudServiceImpl implements FraudService {

    private final FraudCheckRepository fraudCheckRepository;

    @Override
    public FraudCheckDto checkFraud(FraudCheckDto fraudCheckDto) {
        fraudCheckDto.setCheckedAt(LocalDateTime.now());

        if (fraudCheckDto.getAmount().compareTo(BigDecimal.valueOf(10000)) > 0) {
            fraudCheckDto.setStatus("REJECTED");
            fraudCheckDto.setReason("Amount exceeds allowed limit of 10,000");
        } else {
            fraudCheckDto.setStatus("APPROVED");
            fraudCheckDto.setReason("Transfer passed all fraud checks");
        }

        FraudCheck saved = fraudCheckRepository.save(FraudCheckMapper.mapToEntity(fraudCheckDto));
        return FraudCheckMapper.mapToDto(saved);
    }

    @Override
    public FraudCheckDto getFraudCheckById(Long id) {
        FraudCheck fraudCheck = fraudCheckRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Fraud check not found: " + id));
        return FraudCheckMapper.mapToDto(fraudCheck);
    }

    @Override
    public List<FraudCheckDto> getAllFraudChecks() {
        return fraudCheckRepository.findAll()
                .stream()
                .map(FraudCheckMapper::mapToDto)
                .collect(Collectors.toList());
    }
}
