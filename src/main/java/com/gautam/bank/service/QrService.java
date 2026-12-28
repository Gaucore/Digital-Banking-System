package com.gautam.bank.service;

import com.gautam.bank.dto.request.qrgenerate.QrPaymentRequest;
import com.gautam.bank.dto.response.qrgenerate.QrDetailsResponse;
import com.gautam.bank.dto.response.qrgenerate.QrPaymentResponse;
import com.gautam.bank.dto.response.qrgenerate.QrResponse;

public interface QrService {

    QrResponse generateMyQr();

    QrDetailsResponse getQrDetails(String qrToken);

    QrPaymentResponse makePayment(QrPaymentRequest request);
}
