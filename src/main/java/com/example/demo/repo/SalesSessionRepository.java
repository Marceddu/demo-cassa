package com.example.demo.repo;

import com.example.demo.model.SalesSession;
import com.example.demo.model.SalesSessionStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SalesSessionRepository extends JpaRepository<SalesSession, Long> {
    Optional<SalesSession> findFirstByStatusOrderByIdDesc(SalesSessionStatus status);
    List<SalesSession> findAllByOrderByOpenedAtDescIdDesc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from SalesSession s where s.id = :id")
    Optional<SalesSession> findLockedById(@Param("id") Long id);
}
