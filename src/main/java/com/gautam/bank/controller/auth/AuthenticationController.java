package com.gautam.bank.controller.auth;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gautam.bank.dto.request.auth.LoginRequest;
import com.gautam.bank.dto.request.setpin.SetTransactionPinRequest;
import com.gautam.bank.dto.response.auth.LoginResponse;
import com.gautam.bank.dto.response.common.ApiResponse;
import com.gautam.bank.service.AuthenticationService;

import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        System.out.println("LOGIN API HIT");
        LoginResponse response = authenticationService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/transaction-pin")
    public ResponseEntity<ApiResponse> setTransactionPin(@RequestBody @Valid SetTransactionPinRequest request) {
        return ResponseEntity.ok(authenticationService.setTransactionPin(request));
    }
}
