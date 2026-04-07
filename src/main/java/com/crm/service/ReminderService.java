package com.crm.service;

import com.crm.dto.ReminderDTO;
import com.crm.entity.Reminder;
import com.crm.entity.enums.ReminderStatus;
import com.crm.entity.enums.ReminderType;
import com.crm.repository.ReminderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReminderService {

    @Autowired
    private ReminderRepository reminderRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private DealService dealService;

    @Autowired
    private ContactService contactService;

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    public Reminder create(ReminderDTO dto, String username) {
        Reminder reminder = Reminder.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .dueDateTime(parseDueDateTime(dto.getDueDateTime()))
                .type(ReminderType.valueOf(dto.getType()))
                .status(ReminderStatus.PENDING)
                .user(userService.findByUsername(username))
                .build();

        if (dto.getDealId() != null) {
            reminder.setDeal(dealService.findById(dto.getDealId()));
        }
        if (dto.getContactId() != null) {
            reminder.setContact(contactService.findById(dto.getContactId()));
        }

        return reminderRepository.save(reminder);
    }

    public Reminder update(Long id, ReminderDTO dto) {
        Reminder reminder = findById(id);
        reminder.setTitle(dto.getTitle());
        reminder.setDescription(dto.getDescription());
        reminder.setDueDateTime(parseDueDateTime(dto.getDueDateTime()));
        reminder.setType(ReminderType.valueOf(dto.getType()));
        if (dto.getStatus() != null) {
            reminder.setStatus(ReminderStatus.valueOf(dto.getStatus()));
        }
        if (dto.getDealId() != null) {
            reminder.setDeal(dealService.findById(dto.getDealId()));
        }
        if (dto.getContactId() != null) {
            reminder.setContact(contactService.findById(dto.getContactId()));
        }
        return reminderRepository.save(reminder);
    }

    public Reminder updateStatus(Long id, ReminderStatus status) {
        Reminder reminder = findById(id);
        reminder.setStatus(status);
        return reminderRepository.save(reminder);
    }

    public Reminder findById(Long id) {
        return reminderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reminder not found"));
    }

    public List<ReminderDTO> findByUser(Long userId) {
        return reminderRepository.findByUserIdOrderByDueDateTimeAsc(userId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<ReminderDTO> findPendingByUser(Long userId) {
        return reminderRepository.findByUserIdAndStatusOrderByDueDateTimeAsc(userId, ReminderStatus.PENDING).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<ReminderDTO> findOverdue(Long userId) {
        return reminderRepository.findOverdue(userId, LocalDateTime.now()).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<ReminderDTO> findUpcoming(Long userId) {
        LocalDateTime now = LocalDateTime.now();
        return reminderRepository.findUpcoming(userId, now, now.plusDays(7)).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public long countPendingByUser(Long userId) {
        return reminderRepository.findByUserIdAndStatusOrderByDueDateTimeAsc(userId, ReminderStatus.PENDING).size();
    }

    public long countOverdueByUser(Long userId) {
        return reminderRepository.findOverdue(userId, LocalDateTime.now()).size();
    }

    public List<Reminder> findDueBetween(LocalDateTime from, LocalDateTime until) {
        return reminderRepository.findDueBetween(from, until);
    }

    public List<Reminder> findAllOverdue() {
        return reminderRepository.findAllOverdue(LocalDateTime.now());
    }

    public void delete(Long id) {
        reminderRepository.deleteById(id);
    }

    private LocalDateTime parseDueDateTime(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) {
            return LocalDateTime.now().plusHours(1);
        }
        try {
            return LocalDateTime.parse(dateStr, inputFormatter);
        } catch (Exception e) {
            try {
                return LocalDateTime.parse(dateStr, formatter);
            } catch (Exception e2) {
                return LocalDateTime.parse(dateStr);
            }
        }
    }

    public ReminderDTO toDTO(Reminder reminder) {
        ReminderDTO dto = new ReminderDTO();
        dto.setId(reminder.getId());
        dto.setTitle(reminder.getTitle());
        dto.setDescription(reminder.getDescription());
        dto.setDueDateTime(reminder.getDueDateTime().format(formatter));
        dto.setType(reminder.getType().name());
        dto.setStatus(reminder.getStatus().name());

        if (reminder.getUser() != null) {
            dto.setUserId(reminder.getUser().getId());
            dto.setUserName(reminder.getUser().getFullName());
        }
        if (reminder.getDeal() != null) {
            dto.setDealId(reminder.getDeal().getId());
            dto.setDealTitle(reminder.getDeal().getTitle());
        }
        if (reminder.getContact() != null) {
            dto.setContactId(reminder.getContact().getId());
            dto.setContactName(reminder.getContact().getFullName());
        }
        if (reminder.getCreatedAt() != null) {
            dto.setCreatedAt(reminder.getCreatedAt().format(formatter));
        }
        return dto;
    }
}
