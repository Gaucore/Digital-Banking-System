package com.gautam.bank.service.impl;

import org.apache.xmlbeans.impl.xb.xsdschema.Attribute.Use;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.gautam.bank.dto.request.qrgenerate.QrPaymentRequest;
import com.gautam.bank.dto.request.transaction.TransferRequest;
import com.gautam.bank.dto.response.qrgenerate.QrDetailsResponse;
import com.gautam.bank.dto.response.qrgenerate.QrPaymentResponse;
import com.gautam.bank.dto.response.qrgenerate.QrResponse;
import com.gautam.bank.dto.response.transaction.TransactionResponse;
import com.gautam.bank.entity.account.Account;
import com.gautam.bank.entity.auth.User;
import com.gautam.bank.entity.customer.Customer;
import com.gautam.bank.repository.AccountRepository;
import com.gautam.bank.repository.CustomerRepository;
import com.gautam.bank.repository.UserRepository;
import com.gautam.bank.service.QrService;
import com.gautam.bank.service.TransactionService;
import com.gautam.bank.util.qrgenerate.QrCodeGenerator;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class QrServiceImpl implements QrService {

        private final PasswordEncoder passwordEncoder;
        private final UserRepository userRepository;
        private final CustomerRepository customerRepository;
        private final AccountRepository accountRepository;
        private final TransactionService transactionService;

        @Override
        public QrResponse generateMyQr() {

                Authentication authentication = SecurityContextHolder
                                .getContext()
                                .getAuthentication();

                String username = authentication.getName();

                User user = userRepository
                                .findByUsername(username)
                                .orElseThrow(() -> new RuntimeException("User not found"));

                Customer customer = customerRepository
                                .findByUser(user)
                                .orElseThrow(() -> new RuntimeException("Customer not found"));

                Account account = accountRepository
                                .findFirstByCustomerOrderByIdAsc(customer)
                                .orElseThrow(() -> new RuntimeException("Account not found"));

                String qrImage = QrCodeGenerator.generate(account.getQrToken());

                return QrResponse.builder()
                                .customerCode(customer.getCustomerCode())
                                .customerName(customer.getFirstName() + " " + customer.getLastName())
                                .accountNumber(account.getAccountNumber())
                                .qrCode(qrImage)
                                .build();
        }

        @Override
        public QrDetailsResponse getQrDetails(String qrToken) {

                Account account = accountRepository
                                .findByQrToken(qrToken)
                                .orElseThrow(() -> new RuntimeException("Invalid QR Code"));

                Customer customer = account.getCustomer();

                return QrDetailsResponse.builder()
                                .customerCode(customer.getCustomerCode())
                                .customerName(customer.getFirstName() + " " + customer.getLastName())
                                .accountNumber(account.getAccountNumber())
                                .build();
        }

        @Override
        public QrPaymentResponse makePayment(QrPaymentRequest request) {

                // Receiver Account
                Account receiver = accountRepository.findByQrToken(request.getQrToken())
                                .orElseThrow(() -> new RuntimeException("Invalid QR Code"));

                // Logged-in User
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

                User user = userRepository.findByUsername(authentication.getName())
                                .orElseThrow(() -> new RuntimeException("User not found"));

                Customer customer = customerRepository.findByUser(user)
                                .orElseThrow(() -> new RuntimeException("Customer not found"));

                Account sender = accountRepository.findFirstByCustomerOrderByIdAsc(customer)
                                .orElseThrow(() -> new RuntimeException("Sender account not found"));

                // Sender cannot pay to self
                if (sender.getAccountNumber().equals(receiver.getAccountNumber())) {
                        throw new RuntimeException("You cannot pay to your own account.");
                }

                if (user.getTransactionPin() == null) {
                        throw new IllegalArgumentException("Please set Transaction PIN first.");
                }

                if (!passwordEncoder.matches(
                                request.getTransactionPin(),
                                user.getTransactionPin())) {

                        throw new IllegalArgumentException("Invalid Transaction PIN.");
                }

                // Create Transfer Request
                TransferRequest transferRequest = new TransferRequest();
                transferRequest.setFromAccountNumber(sender.getAccountNumber());
                transferRequest.setToAccountNumber(receiver.getAccountNumber());
                transferRequest.setAmount(request.getAmount());
                transferRequest.setRemarks("QR Payment");

                // Existing transfer logic
                TransactionResponse transactionResponse = transactionService.transfer(transferRequest);

                return QrPaymentResponse.builder()
                                .transactionId(transactionResponse.getTransactionNumber())
                                .senderAccount(sender.getAccountNumber())
                                .receiverAccount(receiver.getAccountNumber())
                                .amount(transactionResponse.getAmount())
                                .message("QR Payment Successful")
                                .build();
        }
}