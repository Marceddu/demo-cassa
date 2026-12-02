package com.example.demo.repo;

import com.example.demo.model.OrderItemV2;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface OrderItemV2Repository extends JpaRepository<OrderItemV2, Long> {
    List<OrderItemV2> findByKitchenOrderId(Long kitchenOrderId);
    List<OrderItemV2> findByKitchenOrderIdInOrderByIdAsc(Collection<Long> kitchenOrderIds);
    List<OrderItemV2> findByCustomerOrderIdInOrderByIdAsc(Collection<Long> customerOrderIds);
    boolean existsByDishId(Long dishId);

    @Query("""
        select i from OrderItemV2 i
        join fetch i.kitchenOrder ko
        join fetch i.customerOrder co
        join fetch i.kitchen k
        where (:sessionId is null or co.salesSession.id = :sessionId)
    """)
    List<OrderItemV2> findAllDetailedForStats(@Param("sessionId") Long sessionId);
}
