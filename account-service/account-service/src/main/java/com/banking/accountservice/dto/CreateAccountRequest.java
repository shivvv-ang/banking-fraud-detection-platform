package com.banking.accountservice.dto;
import com.banking.accountservice.entity.AccountType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateAccountRequest {

    @NotBlank(message="Account Holder Name is Required")
    private String accountHolderName;

    @NotBlank(message = "Email is Required")
    @Email(message="invalid email format")
    private String email;

    @NotBlank(message = "Phone is Required")
    private String phone;

    @NotNull(message="Account type is Required")
    private AccountType accountType;

    @NotNull(message="Initial Deposit is required")
    @Positive(message="Initial Deposit must be positive")
    private BigDecimal initialDeposit;
}
