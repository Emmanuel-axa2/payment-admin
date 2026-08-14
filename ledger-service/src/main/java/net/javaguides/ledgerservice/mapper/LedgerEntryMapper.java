package net.javaguides.ledgerservice.mapper;

import net.javaguides.ledgerservice.dto.LedgerEntryDto;
import net.javaguides.ledgerservice.model.LedgerEntry;

public class LedgerEntryMapper {

    public static LedgerEntryDto mapToDto(LedgerEntry entry) {
        LedgerEntryDto dto = new LedgerEntryDto();
        dto.setId(entry.getId());
        dto.setTransferId(entry.getTransferId());
        dto.setFromAccountId(entry.getFromAccountId());
        dto.setToAccountId(entry.getToAccountId());
        dto.setAmount(entry.getAmount());
        dto.setStatus(entry.getStatus());
        dto.setRecordedAt(entry.getRecordedAt());
        return dto;
    }

    public static LedgerEntry mapToEntity(LedgerEntryDto dto) {
        LedgerEntry entry = new LedgerEntry();
        entry.setTransferId(dto.getTransferId());
        entry.setFromAccountId(dto.getFromAccountId());
        entry.setToAccountId(dto.getToAccountId());
        entry.setAmount(dto.getAmount());
        entry.setStatus(dto.getStatus());
        entry.setRecordedAt(dto.getRecordedAt());
        return entry;
    }
}
