package com.myshoppingcart.dto;

import com.myshoppingcart.entity.PaymentMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CheckoutRequest(

        @NotBlank
        @Size(max = 100)
        String fullName,

        @NotBlank
        @Pattern(
                regexp = "^[6-9][0-9]{9}$",
                message = "Enter a valid Indian mobile number"
        )
        String mobile,

        @NotBlank
        @Pattern(
                regexp = "^[1-9][0-9]{5}$",
                message = "Enter a valid 6 digit pincode"
        )
        String pincode,

        @NotBlank
        @Size(max = 100)
        String city,

        @NotBlank
        @Size(max = 100)
        String state,

        @NotBlank
        @Size(max = 1000)
        String houseAddress,

        @NotNull
        PaymentMethod paymentMethod

) {}