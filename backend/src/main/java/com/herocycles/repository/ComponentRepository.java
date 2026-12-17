package com.herocycles.repository;

import com.herocycles.entity.Component;
import com.herocycles.entity.ComponentStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ComponentRepository extends JpaRepository<Component, Long>, JpaSpecificationExecutor<Component> {

    boolean existsByComponentCodeIgnoreCase(String componentCode);

    Optional<Component> findByComponentCodeIgnoreCase(String componentCode);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Component c WHERE c.id = :id")
    Optional<Component> findByIdForUpdate(@Param("id") Long id);

    long countByStatus(ComponentStatus status);
}
