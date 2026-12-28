package com.gautam.bank.dto.response.qrgenerate;

import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class QrResponse {

    private String customerCode;
    private String customerName;
    private String accountNumber;
    private String qrCode;

}
