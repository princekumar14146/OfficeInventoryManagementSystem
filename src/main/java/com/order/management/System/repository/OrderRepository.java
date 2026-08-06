package com.order.management.System.repository;

import com.order.management.System.entity.Order;
import com.order.management.System.entity.User;
import com.order.management.System.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByCreatorOrderByCreatedAtDesc(User creator);

    List<Order> findByStatusOrderByCreatedAtDesc(OrderStatus status);

    List<Order> findAllByOrderByCreatedAtDesc();

    /**
     * Find all item names across SUBMITTED orders (excluding a specific order id).
     * Used to enforce the uniqueness constraint on submission.
     */
    @Query("SELECT LOWER(oi.itemName) FROM Order o JOIN o.items oi " +
           "WHERE o.status = 'SUBMITTED' AND o.id <> :excludeOrderId")
    List<String> findSubmittedItemNamesExcluding(@Param("excludeOrderId") Long excludeOrderId);

    @Query("SELECT LOWER(oi.itemName) FROM Order o JOIN o.items oi " +
           "WHERE o.status = 'SUBMITTED'")
    List<String> findAllSubmittedItemNames();
}
