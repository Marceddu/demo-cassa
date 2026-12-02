package com.example.demo.repo;

import com.example.demo.model.SalesSessionLock;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SalesSessionLockRepository extends JpaRepository<SalesSessionLock, Integer> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from SalesSessionLock l where l.id = :id")
    Optional<SalesSessionLock> findLockedById(@Param("id") Integer id);
}
