package com.crm.repository;

import com.crm.entity.Activity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {
    List<Activity> findByContactIdOrderByActivityDateDesc(Long contactId);
    List<Activity> findByDealIdOrderByActivityDateDesc(Long dealId);
    List<Activity> findByPerformedByIdOrderByActivityDateDesc(Long userId);
    List<Activity> findTop10ByOrderByActivityDateDesc();
}
