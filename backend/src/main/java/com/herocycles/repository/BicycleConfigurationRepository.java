package com.herocycles.repository;

import com.herocycles.entity.BicycleConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BicycleConfigurationRepository extends JpaRepository<BicycleConfiguration, Long> {

    @Query("""
            SELECT DISTINCT bc FROM BicycleConfiguration bc
            JOIN FETCH bc.createdBy u
            LEFT JOIN FETCH bc.items i
            ORDER BY bc.createdAt DESC, bc.id DESC
            """)
    List<BicycleConfiguration> findAllDetailed();

    @Query("""
            SELECT DISTINCT bc FROM BicycleConfiguration bc
            JOIN FETCH bc.createdBy u
            LEFT JOIN FETCH bc.items i
            WHERE LOWER(bc.configurationName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(bc.configCode) LIKE LOWER(CONCAT('%', :search, '%'))
            ORDER BY bc.createdAt DESC, bc.id DESC
            """)
    List<BicycleConfiguration> searchAllDetailed(@Param("search") String search);

    @Query("""
            SELECT DISTINCT bc FROM BicycleConfiguration bc
            JOIN FETCH bc.createdBy u
            LEFT JOIN FETCH bc.items i
            WHERE u.id = :userId
            ORDER BY bc.createdAt DESC, bc.id DESC
            """)
    List<BicycleConfiguration> findByCreatedByDetailed(@Param("userId") Long userId);

    @Query("""
            SELECT DISTINCT bc FROM BicycleConfiguration bc
            JOIN FETCH bc.createdBy u
            LEFT JOIN FETCH bc.items i
            WHERE u.id = :userId
              AND (LOWER(bc.configurationName) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(bc.configCode) LIKE LOWER(CONCAT('%', :search, '%')))
            ORDER BY bc.createdAt DESC, bc.id DESC
            """)
    List<BicycleConfiguration> searchByCreatedByDetailed(@Param("userId") Long userId,
                                                         @Param("search") String search);

    @Query("""
            SELECT DISTINCT bc FROM BicycleConfiguration bc
            JOIN FETCH bc.createdBy u
            LEFT JOIN FETCH bc.items i
            LEFT JOIN FETCH i.component c
            WHERE bc.id = :id
            """)
    Optional<BicycleConfiguration> findDetailedById(@Param("id") Long id);
}
