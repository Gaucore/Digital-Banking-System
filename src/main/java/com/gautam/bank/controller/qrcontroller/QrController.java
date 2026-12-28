package com.gautam.bank.controller.qrcontroller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gautam.bank.dto.response.qrgenerate.QrResponse;
import com.gautam.bank.service.QrService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.gautam.bank.dto.request.qrgenerate.QrPaymentRequest;
import com.gautam.bank.dto.response.qrgenerate.QrDetailsResponse;
import com.gautam.bank.dto.response.qrgenerate.QrPaymentResponse;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/qr")
@RequiredArgsConstructor
public class QrController {
    private final QrService qrService;

    @GetMapping("/my-qr")
    public ResponseEntity<QrResponse> getMyQr() {
        return ResponseEntity.ok(qrService.generateMyQr());
    }

    @GetMapping("/details/{qrToken}")
    public ResponseEntity<QrDetailsResponse> getQrDetails(@PathVariable String qrToken) {
        return ResponseEntity.ok(qrService.getQrDetails(qrToken));
    }

    @PostMapping("/payment")
    public ResponseEntity<QrPaymentResponse> payment(@RequestBody QrPaymentRequest request) {
        System.out.println("1 Payment ");
        System.out.println(request);
        System.out.println(request.getQrToken());
        System.out.println(request.getAmount());
        System.out.println("2 Payment ");
        return ResponseEntity.ok(qrService.makePayment(request));
    }

}
