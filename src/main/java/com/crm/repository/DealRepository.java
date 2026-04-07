package com.crm.repository;

import com.crm.entity.Deal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DealRepository extends JpaRepository<Deal, Long> {

    List<Deal> findByStageId(Long stageId);

    List<Deal> findByOwnerId(Long ownerId);

    List<Deal> findByContactId(Long contactId);

    @Query("SELECT d FROM Deal d WHERE d.stage.id = :stageId ORDER BY d.updatedAt DESC")
    List<Deal> findByStageIdOrdered(@Param("stageId") Long stageId);

    @Query("SELECT COUNT(d) FROM Deal d WHERE d.stage.id = :stageId")
    long countByStageId(@Param("stageId") Long stageId);

    @Query("SELECT COALESCE(SUM(d.value), 0) FROM Deal d WHERE d.stage.id = :stageId")
    java.math.BigDecimal sumValueByStageId(@Param("stageId") Long stageId);

    @Query("SELECT COALESCE(SUM(d.value), 0) FROM Deal d")
    java.math.BigDecimal totalPipelineValue();

    @Query("SELECT d FROM Deal d WHERE " +
           "LOWER(d.title) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(d.description) LIKE LOWER(CONCAT('%', :q, '%'))")
    List<Deal> search(@Param("q") String query);
}
