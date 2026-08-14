package net.javaguides.transferservice.service.impl;

import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import lombok.AllArgsConstructor;
import net.javaguides.transferservice.dto.FraudCheckDto;
import net.javaguides.transferservice.dto.LedgerEntryDto;
import net.javaguides.transferservice.dto.TransferDto;
import net.javaguides.transferservice.kafka.TransferEvent;
import net.javaguides.transferservice.kafka.TransferEventProducer;
import net.javaguides.transferservice.mapper.TransferMapper;
import net.javaguides.transferservice.model.Transfer;
import net.javaguides.transferservice.repository.TransferRepository;
import net.javaguides.transferservice.service.TransferService;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class TransferServiceImpl implements TransferService {

    private final TransferRepository transferRepository;
    private final RestTemplate restTemplate;
    private final CircuitBreakerFactory circuitBreakerFactory;
    private final RetryRegistry retryRegistry;
    private final TransferEventProducer transferEventProducer;

    private static final String ACCOUNT_SERVICE_URL = "http://account-service/api/accounts";
    private static final String FRAUD_SERVICE_URL = "http://fraud-service/api/fraud-checks";
    private static final String LEDGER_SERVICE_URL = "http://ledger-service/api/ledger-entries";

    @Override
    public TransferDto initiateTransfer(TransferDto transferDto) {

        // 1. Set initial status and timestamp
        transferDto.setStatus("PENDING");
        transferDto.setCreatedAt(LocalDateTime.now());

        // 2. Save transfer record immediately
        Transfer transfer = TransferMapper.mapToEntity(transferDto);
        Transfer savedTransfer = transferRepository.save(transfer);

        // 3. Run fraud check — retry up to 3 times, then circuit breaker decides
        FraudCheckDto fraudRequest = new FraudCheckDto();
        fraudRequest.setTransferId(savedTransfer.getId());
        fraudRequest.setFromAccountId(transferDto.getFromAccountId());
        fraudRequest.setToAccountId(transferDto.getToAccountId());
        fraudRequest.setAmount(transferDto.getAmount());

        Retry fraudRetry = retryRegistry.retry("fraudService");
        CircuitBreaker fraudCB = circuitBreakerFactory.create("fraudService");

        FraudCheckDto fraudResult = fraudCB.run(
                Retry.decorateSupplier(fraudRetry,
                        () -> restTemplate.postForObject(FRAUD_SERVICE_URL, buildRequest(fraudRequest), FraudCheckDto.class)),
                throwable -> {
                    throw new RuntimeException("Fraud service unavailable: " + throwable.getMessage());
                }
        );

        if (fraudResult != null && "REJECTED".equals(fraudResult.getStatus())) {
            savedTransfer.setStatus("FAILED");
            transferRepository.save(savedTransfer);
            throw new RuntimeException("Transfer rejected: " + fraudResult.getReason());
        }

        try {
            Retry accountRetry = retryRegistry.retry("accountService");
            CircuitBreaker accountCB = circuitBreakerFactory.create("accountService");

            // 4. Debit the sender
            accountCB.run(
                    Retry.decorateSupplier(accountRetry,
                            () -> restTemplate.postForObject(
                                    ACCOUNT_SERVICE_URL + "/" + transferDto.getFromAccountId() + "/debit",
                                    buildRequest(transferDto.getAmount()),
                                    Void.class)),
                    throwable -> {
                        throw new RuntimeException("Account service unavailable: " + throwable.getMessage());
                    }
            );

            // 5. Credit the receiver
            accountCB.run(
                    Retry.decorateSupplier(accountRetry,
                            () -> restTemplate.postForObject(
                                    ACCOUNT_SERVICE_URL + "/" + transferDto.getToAccountId() + "/credit",
                                    buildRequest(transferDto.getAmount()),
                                    Void.class)),
                    throwable -> {
                        throw new RuntimeException("Account service unavailable: " + throwable.getMessage());
                    }
            );

            // 6. Record in ledger
            LedgerEntryDto ledgerEntry = new LedgerEntryDto();
            ledgerEntry.setTransferId(savedTransfer.getId());
            ledgerEntry.setFromAccountId(transferDto.getFromAccountId());
            ledgerEntry.setToAccountId(transferDto.getToAccountId());
            ledgerEntry.setAmount(transferDto.getAmount());
            ledgerEntry.setStatus("COMPLETED");

            Retry ledgerRetry = retryRegistry.retry("ledgerService");
            CircuitBreaker ledgerCB = circuitBreakerFactory.create("ledgerService");

            ledgerCB.run(
                    Retry.decorateSupplier(ledgerRetry,
                            () -> restTemplate.postForObject(LEDGER_SERVICE_URL, buildRequest(ledgerEntry), LedgerEntryDto.class)),
                    throwable -> {
                        throw new RuntimeException("Ledger service unavailable: " + throwable.getMessage());
                    }
            );

            // 7. Mark as completed and notify
            savedTransfer.setStatus("COMPLETED");
            transferEventProducer.send(new TransferEvent(savedTransfer.getId(), "COMPLETED", "Transfer completed successfully"));

        } catch (Exception e) {
            savedTransfer.setStatus("FAILED");
            transferRepository.save(savedTransfer);
            // Notify downstream services (e.g. notification-service) that the transfer failed
            transferEventProducer.send(new TransferEvent(savedTransfer.getId(), "FAILED", e.getMessage()));
            throw new RuntimeException("Transfer failed: " + e.getMessage());
        }

        return TransferMapper.mapToDto(transferRepository.save(savedTransfer));
    }

    private <T> HttpEntity<T> buildRequest(T body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new HttpEntity<>(body, headers);
    }

    @Override
    public TransferDto getTransferById(Long id) {
        Transfer transfer = transferRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transfer not found: " + id));
        return TransferMapper.mapToDto(transfer);
    }

    @Override
    public List<TransferDto> getAllTransfers() {
        return transferRepository.findAll().stream()
                .map(TransferMapper::mapToDto).collect(Collectors.toList());
    }
}
