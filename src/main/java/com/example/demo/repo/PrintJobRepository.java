package com.example.demo.repo;

import com.example.demo.model.PrintJob;
import com.example.demo.model.PrintJobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PrintJobRepository extends JpaRepository<PrintJob, Long> {

    Optional<PrintJob> findByAutoDedupKey(String autoDedupKey);

    List<PrintJob> findByKitchenOrderIdOrderByIdDesc(Long kitchenOrderId);

    @Query("""
        select pj from PrintJob pj
        join fetch pj.kitchenOrder ko
        join fetch pj.kitchen k
        where pj.id = :id
    """)
    Optional<PrintJob> findDetailedById(@Param("id") Long id);

    @Query("""
        select pj from PrintJob pj
        join fetch pj.kitchen k
        where pj.kitchenOrder.id in :kitchenOrderIds
        order by pj.id desc
    """)
    List<PrintJob> findByKitchenOrderIdInOrderByIdDesc(@Param("kitchenOrderIds") Collection<Long> kitchenOrderIds);

    @Query("""
        select pj.id from PrintJob pj
        where pj.status = com.example.demo.model.PrintJobStatus.PENDING
          and (pj.nextAttemptAt is null or pj.nextAttemptAt <= :now)
        order by pj.id asc
    """)
    List<Long> findDuePendingJobIds(@Param("now") OffsetDateTime now);

    @Query("""
        select pj from PrintJob pj
        join fetch pj.kitchenOrder ko
        join fetch pj.kitchen k
        where (:status is null or pj.status = :status)
          and (:kitchenId is null or k.id = :kitchenId)
        order by pj.createdAt desc, pj.id desc
    """)
    List<PrintJob> findFiltered(
            @Param("status") PrintJobStatus status,
            @Param("kitchenId") Long kitchenId);
}
