package net.javaguides.ledgerservice.controller;

import lombok.RequiredArgsConstructor;
import net.javaguides.ledgerservice.dto.LedgerEntryDto;
import net.javaguides.ledgerservice.service.LedgerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ledger-entries")
@RequiredArgsConstructor
public class LedgerController {

    private final LedgerService ledgerService;

    @PostMapping
    public ResponseEntity<LedgerEntryDto> recordEntry(@RequestBody LedgerEntryDto ledgerEntryDto) {
        return new ResponseEntity<>(ledgerService.recordEntry(ledgerEntryDto), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LedgerEntryDto> getLedgerEntryById(@PathVariable Long id) {
        return ResponseEntity.ok(ledgerService.getLedgerEntryById(id));
    }

    @GetMapping
    public ResponseEntity<List<LedgerEntryDto>> getAllLedgerEntries() {
        return ResponseEntity.ok(ledgerService.getAllLedgerEntries());
    }
}
