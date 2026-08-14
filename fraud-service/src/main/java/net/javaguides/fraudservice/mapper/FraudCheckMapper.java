package net.javaguides.fraudservice.mapper;

import net.javaguides.fraudservice.dto.FraudCheckDto;
import net.javaguides.fraudservice.model.FraudCheck;

public class FraudCheckMapper {

    public static FraudCheckDto mapToDto(FraudCheck fraudCheck) {
        FraudCheckDto dto = new FraudCheckDto();
        dto.setId(fraudCheck.getId());
        dto.setTransferId(fraudCheck.getTransferId());
        dto.setFromAccountId(fraudCheck.getFromAccountId());
        dto.setToAccountId(fraudCheck.getToAccountId());
        dto.setAmount(fraudCheck.getAmount());
        dto.setStatus(fraudCheck.getStatus());
        dto.setReason(fraudCheck.getReason());
        dto.setCheckedAt(fraudCheck.getCheckedAt());
        return dto;
    }

    public static FraudCheck mapToEntity(FraudCheckDto dto) {
        FraudCheck fraudCheck = new FraudCheck();
        fraudCheck.setTransferId(dto.getTransferId());
        fraudCheck.setFromAccountId(dto.getFromAccountId());
        fraudCheck.setToAccountId(dto.getToAccountId());
        fraudCheck.setAmount(dto.getAmount());
        fraudCheck.setStatus(dto.getStatus());
        fraudCheck.setReason(dto.getReason());
        fraudCheck.setCheckedAt(dto.getCheckedAt());
        return fraudCheck;
    }
}
