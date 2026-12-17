package com.herocycles.repository;

import com.herocycles.entity.PriceHistory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PriceHistoryRepository extends JpaRepository<PriceHistory, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ph FROM PriceHistory ph WHERE ph.component.id = :componentId AND ph.effectiveTo IS NULL")
    Optional<PriceHistory> findActiveByComponentIdForUpdate(@Param("componentId") Long componentId);

    @Query("SELECT ph FROM PriceHistory ph WHERE ph.component.id = :componentId AND ph.effectiveTo IS NULL")
    Optional<PriceHistory> findActiveByComponentId(@Param("componentId") Long componentId);

    @Query("""
            SELECT ph FROM PriceHistory ph
            WHERE ph.component.id = :componentId
              AND ph.effectiveFrom <= :atTime
              AND (ph.effectiveTo IS NULL OR ph.effectiveTo > :atTime)
            ORDER BY ph.effectiveFrom DESC
            """)
    List<PriceHistory> findEffectivePriceAt(@Param("componentId") Long componentId,
                                            @Param("atTime") LocalDateTime atTime);

    @Query("""
            SELECT ph FROM PriceHistory ph
            LEFT JOIN FETCH ph.changedBy
            WHERE ph.component.id = :componentId
            ORDER BY ph.effectiveFrom DESC, ph.id DESC
            """)
    List<PriceHistory> findAllByComponentIdWithUser(@Param("componentId") Long componentId);
}
