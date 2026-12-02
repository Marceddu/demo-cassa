package com.example.demo.repo;

import com.example.demo.model.KitchenOrder;
import com.example.demo.model.KitchenOrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface KitchenOrderRepository extends JpaRepository<KitchenOrder, Long> {

    List<KitchenOrder> findByKitchenIdAndStatusNotOrderByCreatedAtAsc(Long kitchenId, KitchenOrderStatus status);

    @Query("""
        select ko from KitchenOrder ko
        join fetch ko.customerOrder co
        join fetch ko.kitchen k
        join fetch ko.salesSession s
        where ko.id = :id
    """)
    Optional<KitchenOrder> findDetailedById(@Param("id") Long id);

    @Query("""
        select ko from KitchenOrder ko
        join fetch ko.customerOrder co
        join fetch ko.kitchen k
        join fetch ko.salesSession s
        where s.id = :sessionId
          and k.id = :kitchenId
          and ko.status <> com.example.demo.model.KitchenOrderStatus.CANCELLED
          and co.deletedAt is null
        order by ko.progressiveNumber asc, ko.id asc
    """)
    List<KitchenOrder> findActiveBoardBySessionAndKitchen(
            @Param("sessionId") Long sessionId,
            @Param("kitchenId") Long kitchenId);

    @Query("""
        select ko from KitchenOrder ko
        join fetch ko.customerOrder co
        join fetch ko.kitchen k
        where co.id in :customerOrderIds
        order by k.sortOrder asc, ko.id asc
    """)
    List<KitchenOrder> findByCustomerOrderIdIn(@Param("customerOrderIds") Collection<Long> customerOrderIds);

    List<KitchenOrder> findByCustomerOrderId(Long customerOrderId);

    @Query("""
        select count(ko) from KitchenOrder ko
        join ko.customerOrder co
        where ko.salesSession.id = :sessionId
          and co.deletedAt is null
          and ko.status <> com.example.demo.model.KitchenOrderStatus.CANCELLED
          and ko.status <> com.example.demo.model.KitchenOrderStatus.DONE
    """)
    long countVisibleInSession(@Param("sessionId") Long sessionId);

    @Query("""
        select ko from KitchenOrder ko
        join fetch ko.customerOrder co
        join fetch ko.kitchen k
        join fetch ko.salesSession s
        where ko.status = com.example.demo.model.KitchenOrderStatus.CANCELLED
          and (:sessionId is null or s.id = :sessionId)
        order by ko.cancelledAt desc, ko.id desc
    """)
    List<KitchenOrder> findCancelledByOptionalSession(@Param("sessionId") Long sessionId);

    @Query("""
        select ko from KitchenOrder ko
        join fetch ko.customerOrder co
        join fetch ko.kitchen k
        join fetch ko.salesSession s
        where (:sessionId is null or s.id = :sessionId)
        order by ko.id asc
    """)
    List<KitchenOrder> findAllDetailedForStats(@Param("sessionId") Long sessionId);
}
