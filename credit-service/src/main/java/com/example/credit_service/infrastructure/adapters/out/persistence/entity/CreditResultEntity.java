package com.example.credit_service.infrastructure.adapters.out.persistence.entity;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "credit_results")
public class CreditResultEntity {
    @Id
    private UUID orderId;

    private String client;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal totalPrice;

    private boolean creditApproved;
}
