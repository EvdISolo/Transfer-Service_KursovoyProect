package com.example.transferservice.dto;

import com.example.transferservice.model.Amount;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TransferRequest {

    @NotBlank(message = "Card number is required")
    @Size(min = 16, max = 16, message = "Card number must be 16 digits")
    @Pattern(regexp = "\\d{16}", message = "Card number must contain only digits")
    @JsonProperty("cardFromNumber")
    private String cardFromNumber;

    @NotBlank(message = "Card valid till is required")
    @Pattern(regexp = "(0[1-9]|1[0-2])/[0-9]{2}", message = "Valid till must be in format MM/YY")
    @JsonProperty("cardFromValidTill")
    private String cardFromValidTill;

    @NotBlank(message = "CVV is required")
    @Size(min = 3, max = 3, message = "CVV must be 3 digits")
    @Pattern(regexp = "\\d{3}", message = "CVV must contain only digits")
    @JsonProperty("cardFromCVV")
    private String cardFromCVV;

    @NotBlank(message = "Destination card number is required")
    @Size(min = 16, max = 16, message = "Card number must be 16 digits")
    @Pattern(regexp = "\\d{16}", message = "Card number must contain only digits")
    @JsonProperty("cardToNumber")
    private String cardToNumber;

    @NotNull(message = "Amount is required")
    @Valid
    @JsonProperty("amount")
    private Amount amount;
}
