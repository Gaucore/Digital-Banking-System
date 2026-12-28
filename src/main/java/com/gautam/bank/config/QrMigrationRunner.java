package com.gautam.bank.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.gautam.bank.entity.account.Account;
import com.gautam.bank.repository.AccountRepository;
import com.gautam.bank.util.qrgenerate.QrTokenGenerator;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class QrMigrationRunner implements CommandLineRunner {

    private final AccountRepository accountRepository;

    @Override
    @Transactional
    public void run(String... args) {

        List<Account> accounts = accountRepository.findAll();

        for (Account account : accounts) {

            if (account.getQrToken() == null || account.getQrToken().isBlank()) {
                account.setQrToken(QrTokenGenerator.generate());
            }
        }

        accountRepository.saveAll(accounts);

        System.out.println("QR Token migration completed.");
    }
}