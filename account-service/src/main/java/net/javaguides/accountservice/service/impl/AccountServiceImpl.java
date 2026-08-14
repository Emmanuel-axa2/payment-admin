package net.javaguides.accountservice.service.impl;

import lombok.AllArgsConstructor;
import net.javaguides.accountservice.dto.AccountDto;
import net.javaguides.accountservice.mapper.AccountMapper;
import net.javaguides.accountservice.model.Account;
import net.javaguides.accountservice.repository.AccountRepository;
import net.javaguides.accountservice.service.AccountService;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@AllArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;

    @Override
    public AccountDto getAccountById(Long id) {
        Account account = accountRepository.findById(id).orElseThrow(
                () -> new RuntimeException("Account not found: " + id));
        return AccountMapper.mapAccountToDto(account);
    }

    @Override
    public AccountDto saveAccount(AccountDto accountdto) {
        Account account = AccountMapper.mapToAccount(accountdto);
        Account savedAccount = accountRepository.save(account);
        return AccountMapper.mapAccountToDto(savedAccount);
    }

    @Override
    public AccountDto updateAccount(Long id, AccountDto accountdto) {
        Account existingAccount = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found: " + id));
        existingAccount.setUserId(accountdto.getUserId());
        existingAccount.setAccountHolderName(accountdto.getAccountHolderName());
        existingAccount.setAccountType(accountdto.getAccountType());
        existingAccount.setAccountBalance(accountdto.getAccountBalance());
        Account savedAccount = accountRepository.save(existingAccount);
        return AccountMapper.mapAccountToDto(savedAccount);
    }

    @Override
    public void deleteAccount(Long id) {
        Account account = accountRepository.findById(id).orElseThrow(
                () -> new RuntimeException("Account not found: " + id));
        accountRepository.delete(account);

    }

    @Override
    public BigDecimal getBalance(Long id) {
        Account account = accountRepository.findById(id).orElseThrow(
                () -> new RuntimeException("Account not found: " + id));
        return account.getAccountBalance();
    }

    @Override
    public AccountDto debit(Long id, BigDecimal amount) {
        Account account = accountRepository.findById(id).orElseThrow(
                () -> new RuntimeException("Account not found: " + id));
        if (account.getAccountBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient balance");
        }
        account.setAccountBalance(account.getAccountBalance().subtract(amount));
        return AccountMapper.mapAccountToDto(accountRepository.save(account));
    }

    @Override
    public AccountDto credit(Long id, BigDecimal amount) {
        Account account = accountRepository.findById(id).orElseThrow(
                () -> new RuntimeException("Account not found: " + id));
        account.setAccountBalance(account.getAccountBalance().add(amount));
        return AccountMapper.mapAccountToDto(accountRepository.save(account));
    }

    @Override
    public List<AccountDto> getAllAccounts() {
        return accountRepository.findAll()
                .stream()
                .map(AccountMapper::mapAccountToDto)
                .collect(Collectors.toList());
    }
}
