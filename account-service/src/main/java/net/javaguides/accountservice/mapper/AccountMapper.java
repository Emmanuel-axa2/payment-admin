package net.javaguides.accountservice.mapper;

import net.javaguides.accountservice.dto.AccountDto;
import net.javaguides.accountservice.model.Account;

public class AccountMapper {

    public static AccountDto mapAccountToDto(Account account) {
        AccountDto accountDto = new AccountDto();
        accountDto.setId(account.getId());
        accountDto.setUserId(account.getUserId());
        accountDto.setAccountHolderName(account.getAccountHolderName());
        accountDto.setAccountBalance(account.getAccountBalance());
        accountDto.setAccountType(account.getAccountType());
        return accountDto;
    }

    public static Account mapToAccount(AccountDto accountDto) {
        Account account = new Account();
        account.setUserId(accountDto.getUserId());
        account.setAccountHolderName(accountDto.getAccountHolderName());
        account.setAccountBalance(accountDto.getAccountBalance());
        account.setAccountType(accountDto.getAccountType());
        return account;
    }
}
