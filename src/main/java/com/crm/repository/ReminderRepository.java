package com.crm.repository;

import com.crm.entity.Reminder;
import com.crm.entity.enums.ReminderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReminderRepository extends JpaRepository<Reminder, Long> {

    List<Reminder> findByUserIdOrderByDueDateTimeAsc(Long userId);

    List<Reminder> findByUserIdAndStatusOrderByDueDateTimeAsc(Long userId, ReminderStatus status);

    @Query("SELECT r FROM Reminder r WHERE r.user.id = :userId AND r.status = 'PENDING' AND r.dueDateTime <= :now ORDER BY r.dueDateTime ASC")
    List<Reminder> findOverdue(@Param("userId") Long userId, @Param("now") LocalDateTime now);

    @Query("SELECT r FROM Reminder r WHERE r.user.id = :userId AND r.status = 'PENDING' AND r.dueDateTime > :now AND r.dueDateTime <= :until ORDER BY r.dueDateTime ASC")
    List<Reminder> findUpcoming(@Param("userId") Long userId, @Param("now") LocalDateTime now, @Param("until") LocalDateTime until);

    @Query("SELECT r FROM Reminder r WHERE r.status = 'PENDING' AND r.dueDateTime <= :until AND r.dueDateTime > :from")
    List<Reminder> findDueBetween(@Param("from") LocalDateTime from, @Param("until") LocalDateTime until);

    @Query("SELECT r FROM Reminder r WHERE r.status = 'PENDING' AND r.dueDateTime <= :now")
    List<Reminder> findAllOverdue(@Param("now") LocalDateTime now);
}
