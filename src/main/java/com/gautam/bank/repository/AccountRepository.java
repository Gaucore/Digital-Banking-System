package com.gautam.bank.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.gautam.bank.entity.account.Account;
import com.gautam.bank.entity.customer.Customer;
import com.gautam.bank.enums.AccountStatus;
import com.gautam.bank.enums.AccountType;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByAccountNumber(String accountNumber);

    Optional<Account> findByCustomerId(Long customerId);

    // List<Account> findByStatus(AccountStatus status);
    // List<Account> findByStatus(AccountStatus accountStatus);

    List<Account> findByAccountType(AccountType accountType);

    boolean existsByAccountNumber(String accountNumber);

    List<Account> findByCustomer(Customer customer);

    long countByCustomer(Customer customer);

    Optional<Account> findFirstByCustomerOrderByIdAsc(Customer customer);

    Optional<Account> findByQrToken(String qrToken);

}
