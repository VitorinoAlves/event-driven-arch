package com.example.credit_service.infrastructure.adapters.out.persistence.adapter;

import com.example.credit_service.domain.model.CreditResult;
import com.example.credit_service.domain.ports.out.CreditResultRepository;
import com.example.credit_service.infrastructure.adapters.out.persistence.entity.CreditResultEntity;
import com.example.credit_service.infrastructure.adapters.out.persistence.repository.CreditResultNoSqlRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class OrderRepositoryAdapter implements CreditResultRepository {

    private final CreditResultNoSqlRepository creditResultNoSqlRepository;

    public OrderRepositoryAdapter(CreditResultNoSqlRepository creditResultNoSqlRepository) {
        this.creditResultNoSqlRepository = creditResultNoSqlRepository;
    }


    @Override
    public CreditResult save(CreditResult creditResult) {
        CreditResultEntity creditResultEntity = toEntity(creditResult);
        CreditResultEntity savedCreditResultEntity = creditResultNoSqlRepository.save(creditResultEntity);
        return toDomain(savedCreditResultEntity);
    }

    @Override
    public Optional<CreditResult> findById(UUID uuid) {
        return creditResultNoSqlRepository.findById(uuid).map(this::toDomain);
    }

    private CreditResultEntity toEntity(CreditResult creditResult) {
        if (creditResult == null) {
            return null;
        }

        return CreditResultEntity.builder()
                .orderId(creditResult.getOrderId())
                .client(creditResult.getClient())
                .totalPrice(creditResult.getTotalPrice())
                .creditApproved(creditResult.isCreditApproved())
                .build();
    }

    private CreditResult toDomain(CreditResultEntity creditResultEntity) {
        if (creditResultEntity == null) {
            return null;
        }

        return new CreditResult(creditResultEntity.getOrderId(),
                creditResultEntity.getClient(),
                creditResultEntity.getTotalPrice(),
                creditResultEntity.isCreditApproved());
    }

}
