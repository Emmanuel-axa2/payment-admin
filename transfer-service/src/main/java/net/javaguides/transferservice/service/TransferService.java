package net.javaguides.transferservice.service;

import net.javaguides.transferservice.dto.TransferDto;

import java.util.List;

public interface TransferService {
    TransferDto initiateTransfer(TransferDto transferDto);
    TransferDto getTransferById(Long id);
    List<TransferDto> getAllTransfers();
}
