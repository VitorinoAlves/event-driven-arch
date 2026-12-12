package com.example.credit_service.domain.ports.out;

import com.example.credit_service.domain.model.CreditResult;

import java.util.Optional;
import java.util.UUID;

public interface CreditResultRepository {
    CreditResult save(CreditResult creditResult);
    Optional<CreditResult> findById(UUID uuid);
}
