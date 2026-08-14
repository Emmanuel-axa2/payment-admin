package net.javaguides.ledgerservice.service;

import net.javaguides.ledgerservice.dto.LedgerEntryDto;

import java.util.List;

public interface LedgerService {
    LedgerEntryDto recordEntry(LedgerEntryDto ledgerEntryDto);
    LedgerEntryDto getLedgerEntryById(Long id);
    List<LedgerEntryDto> getAllLedgerEntries();
}
