package com.example.pedido_service.infrastructure.adapters.out.persistence.repository;

import com.example.pedido_service.domain.model.OrderStatus;
import com.example.pedido_service.infrastructure.adapters.out.persistence.entity.OrderEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderJpaRepository extends JpaRepository<OrderEntity, UUID> {

    @EntityGraph(attributePaths = "items")
    Optional<OrderEntity> findWithItemsById(UUID id);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE OrderEntity o " +
            "SET o.orderStatus = :targetStatus, " +
            "o.version = COALESCE(o.version, 0) + 1, " +
            "o.updatedAt = CURRENT_TIMESTAMP " +
            "WHERE o.id = :id AND o.orderStatus = :expectedStatus")
    int updateStatusIfCurrent(@Param("id") UUID id,
                              @Param("expectedStatus") OrderStatus expectedStatus,
                              @Param("targetStatus") OrderStatus targetStatus);

}
