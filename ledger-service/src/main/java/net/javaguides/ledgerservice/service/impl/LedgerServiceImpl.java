package net.javaguides.ledgerservice.service.impl;

import lombok.AllArgsConstructor;
import net.javaguides.ledgerservice.dto.LedgerEntryDto;
import net.javaguides.ledgerservice.mapper.LedgerEntryMapper;
import net.javaguides.ledgerservice.model.LedgerEntry;
import net.javaguides.ledgerservice.repository.LedgerEntryRepository;
import net.javaguides.ledgerservice.service.LedgerService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class LedgerServiceImpl implements LedgerService {

    private final LedgerEntryRepository ledgerEntryRepository;

    @Override
    public LedgerEntryDto recordEntry(LedgerEntryDto ledgerEntryDto) {
        ledgerEntryDto.setRecordedAt(LocalDateTime.now());
        LedgerEntry saved = ledgerEntryRepository.save(LedgerEntryMapper.mapToEntity(ledgerEntryDto));
        return LedgerEntryMapper.mapToDto(saved);
    }

    @Override
    public LedgerEntryDto getLedgerEntryById(Long id) {
        LedgerEntry entry = ledgerEntryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ledger entry not found: " + id));
        return LedgerEntryMapper.mapToDto(entry);
    }

    @Override
    public List<LedgerEntryDto> getAllLedgerEntries() {
        return ledgerEntryRepository.findAll()
                .stream()
                .map(LedgerEntryMapper::mapToDto)
                .collect(Collectors.toList());
    }
}
