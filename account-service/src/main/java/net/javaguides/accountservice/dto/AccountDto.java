package net.javaguides.accountservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccountDto {

    private Long id;
    private Long userId;
    private String accountHolderName;
    private BigDecimal accountBalance;
    private String accountType;
}
