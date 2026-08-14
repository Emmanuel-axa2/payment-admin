package net.javaguides.accountservice.service;

import net.javaguides.accountservice.dto.AccountDto;

import java.math.BigDecimal;
import java.util.List;

public interface AccountService {
    AccountDto getAccountById(Long id);
    AccountDto saveAccount(AccountDto account);
    AccountDto updateAccount(Long id, AccountDto account);
    void deleteAccount(Long id);
    BigDecimal getBalance(Long id);
    AccountDto debit(Long id, BigDecimal amount);
    AccountDto credit(Long id, BigDecimal amount);
    List<AccountDto> getAllAccounts();
}
