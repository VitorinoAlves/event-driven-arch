package com.example.credit_service.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CreditResult {

    private static final BigDecimal MAX_APPROVED_CREDIT = new BigDecimal("1000.00");

    private UUID orderId;
    private String client;
    private BigDecimal totalPrice;
    private boolean creditApproved;

    public CreditResult(UUID orderId, String client, BigDecimal totalPrice) {
        this.orderId = Objects.requireNonNull(orderId, "orderId must not be null");
        this.client = Objects.requireNonNull(client, "client must not be null");
        this.totalPrice = Objects.requireNonNull(totalPrice, "totalPrice must not be null");
        this.creditApproved = false;
    }

    public void analyzeCredit() {
        this.creditApproved = this.totalPrice.compareTo(MAX_APPROVED_CREDIT) <= 0;
    }

}
