package com.example.demo.repo;

import com.example.demo.model.KitchenSessionSequence;
import com.example.demo.model.KitchenSessionSequenceKey;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface KitchenSessionSequenceRepository extends JpaRepository<KitchenSessionSequence, KitchenSessionSequenceKey> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from KitchenSessionSequence s where s.id = :id")
    Optional<KitchenSessionSequence> findLockedById(@Param("id") KitchenSessionSequenceKey id);

    List<KitchenSessionSequence> findByIdSalesSessionId(Long salesSessionId);
}
