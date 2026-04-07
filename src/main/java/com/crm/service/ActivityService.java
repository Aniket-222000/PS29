package com.crm.service;

import com.crm.dto.ActivityDTO;
import com.crm.entity.Activity;
import com.crm.entity.enums.ActivityType;
import com.crm.repository.ActivityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ActivityService {

    @Autowired
    private ActivityRepository activityRepository;

    @Autowired
    private ContactService contactService;

    @Autowired
    private DealService dealService;

    @Autowired
    private UserService userService;

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Activity create(ActivityDTO dto, String username) {
        Activity activity = Activity.builder()
                .type(ActivityType.valueOf(dto.getType()))
                .subject(dto.getSubject())
                .description(dto.getDescription())
                .performedBy(userService.findByUsername(username))
                .activityDate(dto.getActivityDate() != null && !dto.getActivityDate().isEmpty()
                        ? LocalDateTime.parse(dto.getActivityDate(), formatter)
                        : LocalDateTime.now())
                .build();

        if (dto.getContactId() != null) {
            activity.setContact(contactService.findById(dto.getContactId()));
        }
        if (dto.getDealId() != null) {
            activity.setDeal(dealService.findById(dto.getDealId()));
        }

        return activityRepository.save(activity);
    }

    public Activity update(Long id, ActivityDTO dto) {
        Activity activity = findById(id);
        activity.setType(ActivityType.valueOf(dto.getType()));
        activity.setSubject(dto.getSubject());
        activity.setDescription(dto.getDescription());
        if (dto.getContactId() != null) {
            activity.setContact(contactService.findById(dto.getContactId()));
        }
        if (dto.getDealId() != null) {
            activity.setDeal(dealService.findById(dto.getDealId()));
        }
        return activityRepository.save(activity);
    }

    public Activity findById(Long id) {
        return activityRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Activity not found"));
    }

    public List<ActivityDTO> findAll() {
        return activityRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<ActivityDTO> findByContact(Long contactId) {
        return activityRepository.findByContactIdOrderByActivityDateDesc(contactId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<ActivityDTO> findByDeal(Long dealId) {
        return activityRepository.findByDealIdOrderByActivityDateDesc(dealId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<ActivityDTO> findRecent() {
        return activityRepository.findTop10ByOrderByActivityDateDesc().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public void delete(Long id) {
        activityRepository.deleteById(id);
    }

    public long count() {
        return activityRepository.count();
    }

    public ActivityDTO toDTO(Activity activity) {
        ActivityDTO dto = new ActivityDTO();
        dto.setId(activity.getId());
        dto.setType(activity.getType().name());
        dto.setSubject(activity.getSubject());
        dto.setDescription(activity.getDescription());

        if (activity.getContact() != null) {
            dto.setContactId(activity.getContact().getId());
            dto.setContactName(activity.getContact().getFullName());
        }
        if (activity.getDeal() != null) {
            dto.setDealId(activity.getDeal().getId());
            dto.setDealTitle(activity.getDeal().getTitle());
        }
        if (activity.getPerformedBy() != null) {
            dto.setPerformedById(activity.getPerformedBy().getId());
            dto.setPerformedByName(activity.getPerformedBy().getFullName());
        }
        if (activity.getActivityDate() != null) {
            dto.setActivityDate(activity.getActivityDate().format(formatter));
        }
        return dto;
    }
}
