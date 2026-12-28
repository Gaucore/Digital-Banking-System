package com.gautam.bank.dto.request.setpin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class SetTransactionPinRequest {
    @NotBlank
    @Pattern(regexp = "\\d{4}", message = "Transaction PIN must be exactly 4 digits")
    private String transactionPin;

    @NotBlank
    @Pattern(regexp = "\\d{4}", message = "Confirm Transaction PIN must be exactly 4 digits")
    private String confirmTransactionPin;

}
