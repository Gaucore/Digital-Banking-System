package com.gautam.bank.service;

import com.gautam.bank.dto.request.auth.LoginRequest;
import com.gautam.bank.dto.request.setpin.SetTransactionPinRequest;
import com.gautam.bank.dto.response.auth.LoginResponse;
import com.gautam.bank.dto.response.common.ApiResponse;

public interface AuthenticationService {

    LoginResponse login(LoginRequest request);

    ApiResponse setTransactionPin(SetTransactionPinRequest request);
}
