package com.example.credit_service.infrastructure.adapters.out.persistence.repository;

import com.example.credit_service.infrastructure.adapters.out.persistence.entity.CreditResultEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CreditResultNoSqlRepository extends MongoRepository<CreditResultEntity, UUID> {
}
