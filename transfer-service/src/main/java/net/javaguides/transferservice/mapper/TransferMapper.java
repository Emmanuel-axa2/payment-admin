package net.javaguides.transferservice.mapper;

import net.javaguides.transferservice.dto.TransferDto;
import net.javaguides.transferservice.model.Transfer;

public class TransferMapper {

    public static TransferDto mapToDto(Transfer transfer) {
        TransferDto dto = new TransferDto();
        dto.setId(transfer.getId());
        dto.setFromAccountId(transfer.getFromAccountId());
        dto.setToAccountId(transfer.getToAccountId());
        dto.setAmount(transfer.getAmount());
        dto.setStatus(transfer.getStatus());
        dto.setCreatedAt(transfer.getCreatedAt());
        return dto;
    }

    public static Transfer mapToEntity(TransferDto dto) {
        Transfer transfer = new Transfer();
        transfer.setFromAccountId(dto.getFromAccountId());
        transfer.setToAccountId(dto.getToAccountId());
        transfer.setAmount(dto.getAmount());
        transfer.setStatus(dto.getStatus());
        transfer.setCreatedAt(dto.getCreatedAt());
        return transfer;
    }
}
