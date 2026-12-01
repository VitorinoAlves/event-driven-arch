package com.example.pedido_service.infrastructure.adapters.out.persistence.repository;

import com.example.pedido_service.infrastructure.adapters.out.persistence.entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductJpaRepository extends JpaRepository<ProductEntity, UUID> {

    @Query("SELECT p.amount FROM ProductEntity p WHERE p.id = :id")
    Optional<Integer> findAmountById(@Param("id") UUID id);
}
