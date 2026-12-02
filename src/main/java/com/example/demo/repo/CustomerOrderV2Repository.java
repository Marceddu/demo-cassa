package com.example.demo.repo;

import com.example.demo.model.CustomerOrderV2;
import com.example.demo.model.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface CustomerOrderV2Repository extends JpaRepository<CustomerOrderV2, Long> {

    Optional<CustomerOrderV2> findByIdempotencyKey(String idempotencyKey);

    Optional<CustomerOrderV2> findByPublicId(String publicId);

    @Query("select c from CustomerOrderV2 c join fetch c.salesSession where c.id = :id")
    Optional<CustomerOrderV2> findWithSessionById(@Param("id") Long id);

    @Query("select c from CustomerOrderV2 c join fetch c.salesSession where c.publicId = :publicId")
    Optional<CustomerOrderV2> findWithSessionByPublicId(@Param("publicId") String publicId);

    @Query("""
        select c from CustomerOrderV2 c
        join fetch c.salesSession s
        where c.deletedAt is null
          and c.status in :statuses
          and (:sessionId is null or s.id = :sessionId)
        order by c.createdAt asc, c.id asc
    """)
    List<CustomerOrderV2> findActiveByStatusesAndOptionalSession(
            @Param("statuses") List<OrderStatus> statuses,
            @Param("sessionId") Long sessionId);

    @Query("""
        select c from CustomerOrderV2 c
        join fetch c.salesSession s
        where c.deletedAt is null
          and c.status in :statuses
          and c.createdAt > :since
          and (:sessionId is null or s.id = :sessionId)
        order by c.createdAt asc, c.id asc
    """)
    List<CustomerOrderV2> findActiveByStatusesSinceAndOptionalSession(
            @Param("statuses") List<OrderStatus> statuses,
            @Param("since") OffsetDateTime since,
            @Param("sessionId") Long sessionId);

    @Query("""
        select c from CustomerOrderV2 c
        join fetch c.salesSession s
        where c.deletedAt is not null
          and (:sessionId is null or s.id = :sessionId)
        order by c.deletedAt desc, c.id desc
    """)
    List<CustomerOrderV2> findTrashedByOptionalSession(@Param("sessionId") Long sessionId);

    @Query("""
        select c from CustomerOrderV2 c
        join fetch c.salesSession s
        where (:sessionId is null or s.id = :sessionId)
        order by c.createdAt asc, c.id asc
    """)
    List<CustomerOrderV2> findAllForStats(@Param("sessionId") Long sessionId);

    long countByDeletedAtIsNullAndStatus(OrderStatus status);

    long countBySalesSessionIdAndDeletedAtIsNullAndStatus(Long salesSessionId, OrderStatus status);
}
