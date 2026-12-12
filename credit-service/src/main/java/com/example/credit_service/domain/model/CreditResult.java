package com.example.credit_service.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CreditResult {

    private UUID orderId;
    private String client;
    private BigDecimal totalPrice;
    private boolean creditApproved;

    public CreditResult(UUID orderId, String client, BigDecimal totalPrice) {
        this.orderId = orderId;
        this.client = client;
        this.totalPrice = totalPrice;
    }

    public void analyzeCredit() {
        if (this.totalPrice != null && this.totalPrice.compareTo(new BigDecimal("1000.00")) > 0) {
            this.creditApproved=false;
        } else {
            this.creditApproved=true;
        }
    }

}
