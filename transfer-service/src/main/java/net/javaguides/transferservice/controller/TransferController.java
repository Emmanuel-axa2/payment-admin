package net.javaguides.transferservice.controller;

import lombok.RequiredArgsConstructor;
import net.javaguides.transferservice.dto.TransferDto;
import net.javaguides.transferservice.service.TransferService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transfers")
@RequiredArgsConstructor
public class TransferController {

    private final TransferService transferService;

    @GetMapping("/{id}")
    public ResponseEntity<TransferDto> getTransferById(@PathVariable Long id) {
        return ResponseEntity.ok(transferService.getTransferById(id));
    }

    @PostMapping
    public ResponseEntity<TransferDto> initiateTransfer(@RequestBody TransferDto transferDto) {
        return new ResponseEntity<>(transferService.initiateTransfer(transferDto), HttpStatus.CREATED);
    }

    @GetMapping()
    public ResponseEntity<List<TransferDto>> getAllTransfers() {
        return ResponseEntity.ok(transferService.getAllTransfers());
    }
}
