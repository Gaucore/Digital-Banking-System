package com.gautam.bank.dto.request.qrgenerate;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QrPaymentRequest {

    @NotBlank
    private String qrToken;

    @NotNull
    @DecimalMin("1.00")
    private BigDecimal amount;

    @NotBlank
    @Pattern(regexp = "\\d{4}", message = "Transaction PIN must be exactly 4 digits")
    private String transactionPin;

    // @NotBlank
    // private String transactionPassword;

}
