package com.gautam.bank.dto.response.qrgenerate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class QrDetailsResponse {

    private String customerCode;
    private String customerName;
    private String accountNumber;

}
