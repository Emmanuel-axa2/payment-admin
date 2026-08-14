package net.javaguides.fraudservice.controller;

import lombok.RequiredArgsConstructor;
import net.javaguides.fraudservice.dto.FraudCheckDto;
import net.javaguides.fraudservice.service.FraudService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fraud-checks")
@RequiredArgsConstructor
public class FraudController {

    private final FraudService fraudService;

    @PostMapping
    public ResponseEntity<FraudCheckDto> checkFraud(@RequestBody FraudCheckDto fraudCheckDto) {
        return new ResponseEntity<>(fraudService.checkFraud(fraudCheckDto), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FraudCheckDto> getFraudCheckById(@PathVariable Long id) {
        return ResponseEntity.ok(fraudService.getFraudCheckById(id));
    }

    @GetMapping()
    public ResponseEntity<List<FraudCheckDto>> getAllFraudChecks() {
        return ResponseEntity.ok(fraudService.getAllFraudChecks());
    }
}
