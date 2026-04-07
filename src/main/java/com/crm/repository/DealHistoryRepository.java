package com.crm.repository;

import com.crm.entity.DealHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DealHistoryRepository extends JpaRepository<DealHistory, Long> {
    List<DealHistory> findByDealIdOrderByChangedAtDesc(Long dealId);
}
