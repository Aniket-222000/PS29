package com.crm.scheduler;

import com.crm.entity.Reminder;
import com.crm.service.NotificationService;
import com.crm.service.ReminderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class ReminderScheduler {

    private static final Logger logger = LoggerFactory.getLogger(ReminderScheduler.class);

    @Autowired
    private ReminderService reminderService;

    @Autowired
    private NotificationService notificationService;

    // Run every 5 minutes
    @Scheduled(fixedRate = 300000)
    public void checkUpcomingReminders() {
        logger.debug("Checking for upcoming reminders...");

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime windowEnd = now.plusMinutes(15);

        // Find reminders due in the next 15 minutes
        List<Reminder> dueReminders = reminderService.findDueBetween(now, windowEnd);
        for (Reminder reminder : dueReminders) {
            notificationService.create(
                    "⏰ Reminder: " + reminder.getTitle() + " is due soon!",
                    "REMINDER",
                    reminder.getUser(),
                    "REMINDER",
                    reminder.getId()
            );
            logger.info("Notification created for reminder: {}", reminder.getTitle());
        }

        // Find overdue reminders and create warnings
        List<Reminder> overdueReminders = reminderService.findAllOverdue();
        for (Reminder reminder : overdueReminders) {
            notificationService.create(
                    "⚠️ Overdue: " + reminder.getTitle() + " was due at " + reminder.getDueDateTime(),
                    "OVERDUE",
                    reminder.getUser(),
                    "REMINDER",
                    reminder.getId()
            );
            logger.warn("Overdue notification for reminder: {}", reminder.getTitle());
        }
    }
}
