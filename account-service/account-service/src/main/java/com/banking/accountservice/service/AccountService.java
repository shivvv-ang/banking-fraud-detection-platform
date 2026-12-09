package com.banking.accountservice.service;
import com.banking.accountservice.dto.AccountResponse;
import com.banking.accountservice.dto.CreateAccountRequest;
import com.banking.accountservice.entity.Account;
import com.banking.accountservice.entity.AccountStatus;
import com.banking.accountservice.entity.AccountType;
import com.banking.accountservice.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.security.SecureRandom;

@Service
@Slf4j
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private static final SecureRandom secureRandom = new SecureRandom();

    public AccountResponse createAccount(CreateAccountRequest request) {
        log.info("Creating account with request {}", request.getEmail());

        if(accountRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Account with email " + request.getEmail() + " already exists");
        }

        Account account = new Account();

        account.setAccountHolderName(request.getAccountHolderName());
        account.setEmail(request.getEmail());
        account.setPhone(request.getPhone());
        account.setAccountType(request.getAccountType());
        account.setStatus(AccountStatus.ACTIVE);
        account.setBalance(request.getInitialDeposit());
        account.setAccountNumber(generateAccountNumber());
        account.setDailyTransactionLimit(
                request.getAccountType() == AccountType.SAVINGS
                ? new BigDecimal(100000)
                        : new BigDecimal(500000)
        );

        Account savedAccount = accountRepository.save(account);
        log.info("Account Created : {}", savedAccount.getAccountNumber());

        return mapToResponse(savedAccount);
    }


    /*
     * get Account Number
     * @param accountNumber
     * */
    public AccountResponse getAccount(String accountNumber) {

        Account account = accountRepository.findByAccountNumber(accountNumber).orElseThrow(()-> new RuntimeException("Account NOT FOUND"));

        return mapToResponse(account);
    }


    /*
     * get account balance
     * @param accountNumber
     * */
    public BigDecimal getBalance(String accountNumber) {

        Account account = accountRepository.findByAccountNumber(accountNumber).orElseThrow(()-> new RuntimeException("Account NOT FOUND"));

        return account.getBalance();
    }

    /*
    * Block Account - called by fraud detection service by Kafka
    * @param accountNumber
    * */

    public void blockAccount(String accountNumber) {

        log.info("Blocking account {}", accountNumber);

        Account account = accountRepository.findByAccountNumber(accountNumber).orElseThrow(()-> new RuntimeException("Account NOT FOUND"));

        account.setStatus(AccountStatus.BLOCKED);

        accountRepository.save(account);

        log.info("Account {} blocked", accountNumber);
    }

    /*
    *  Deduct Balance from senders account
    *  Called by Transaction Service
    *  @param accountNumber
    *  @param amount
    * */

    public void deduceBalance(String accountNumber, BigDecimal amount) {
        log.info("Deducting balance {} from account : {}", amount, accountNumber);

        Account account = accountRepository.findByAccountNumber(accountNumber).orElseThrow(()-> new RuntimeException("Account NOT FOUND"));

        if(account.getStatus() != AccountStatus.ACTIVE) {
            throw new RuntimeException("Account status is not ACTIVE" + accountNumber);
        }

        if(account.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient funds for account " + accountNumber);
        }

        account.setBalance(account.getBalance().subtract(amount));

        accountRepository.save(account);

        log.info("Balance updated , New Balance: {}", account.getBalance());
    }

    /*
     *  credit balance
     *  Called by Transaction Service via Kafka
     *  @param accountNumber
     *  @param amount
     * */
    public void creditBalance(String accountNumber, BigDecimal amount) {
        log.info("Credit balance {} from account : {}", amount, accountNumber);

        Account account = accountRepository.findByAccountNumber(accountNumber).orElseThrow(()-> new RuntimeException("Account NOT FOUND"));

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);

        log.info("Credit balance updated , New Balance: {}", account.getBalance());
    }

    //Generate 12 digit unique Account no
    private String generateAccountNumber() {

        String AccountNumber;

        do{
            long number =  secureRandom.nextLong(1_000_000_000_000L);

            AccountNumber = String.format("%012d", number);

        }while(accountRepository.existsByAccountNumber(AccountNumber));

        return AccountNumber;
    }

    private AccountResponse mapToResponse(Account account) {

        AccountResponse accountResponse = new AccountResponse();
        accountResponse.setId(account.getId());
        accountResponse.setAccountNumber(account.getAccountNumber());
        accountResponse.setAccountHolderName(account.getAccountHolderName());
        accountResponse.setEmail(account.getEmail());
        accountResponse.setPhone(account.getPhone());
        accountResponse.setAccountType(account.getAccountType());
        accountResponse.setStatus(account.getStatus());
        accountResponse.setBalance(account.getBalance());
        accountResponse.setDailyTransactionLimit(account.getDailyTransactionLimit());
        accountResponse.setCreatedAt(account.getCreatedAt());

        return accountResponse;
    }
}
