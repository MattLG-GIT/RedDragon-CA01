
package com.reddragon.ca01.dto;

import jakarta.validation.constraints.*;

public class CheckoutForm {

    @NotBlank(message = "Please enter your name.")
    @Size(max = 100)
    private String customerName;

    @NotBlank(message = "Please enter your email.")
    @Email(message = "Please enter a valid email address.")
    @Size(max = 255)
    private String customerEmail;

    @NotBlank(message = "Please enter your phone number.")
    @Pattern(
            regexp = "^[+0-9() -]{7,30}$",
            message = "Please enter a valid phone number."
    )
    private String customerPhone;

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }
}
