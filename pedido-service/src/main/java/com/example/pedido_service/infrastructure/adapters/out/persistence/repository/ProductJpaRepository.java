package com.example.pedido_service.infrastructure.adapters.out.persistence.repository;

import com.example.pedido_service.infrastructure.adapters.out.persistence.entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductJpaRepository extends JpaRepository<ProductEntity, UUID> {

    @Query("SELECT p.amount FROM ProductEntity p WHERE p.id = :id")
    Optional<Integer> findAmountById(@Param("id") UUID id);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE ProductEntity p " +
            "SET p.amount = p.amount - :amount, " +
            "p.version = COALESCE(p.version, 0) + 1, " +
            "p.updatedAt = CURRENT_TIMESTAMP " +
            "WHERE p.id = :id AND p.amount >= :amount")
    int decrementStock(@Param("id") UUID id, @Param("amount") int amount);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE ProductEntity p " +
            "SET p.amount = p.amount + :amount, " +
            "p.version = COALESCE(p.version, 0) + 1, " +
            "p.updatedAt = CURRENT_TIMESTAMP " +
            "WHERE p.id = :id")
    int incrementStock(@Param("id") UUID id, @Param("amount") int amount);
}
