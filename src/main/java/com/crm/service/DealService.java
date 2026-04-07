package com.crm.service;

import com.crm.dto.DealDTO;
import com.crm.entity.*;
import com.crm.repository.DealHistoryRepository;
import com.crm.repository.DealRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DealService {

    @Autowired
    private DealRepository dealRepository;

    @Autowired
    private DealHistoryRepository dealHistoryRepository;

    @Autowired
    private ContactService contactService;

    @Autowired
    private PipelineStageService stageService;

    @Autowired
    private UserService userService;

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Deal create(DealDTO dto, String username) {
        User owner = userService.findByUsername(username);
        Deal deal = Deal.builder()
                .title(dto.getTitle())
                .value(dto.getValue() != null ? dto.getValue() : BigDecimal.ZERO)
                .description(dto.getDescription())
                .owner(owner)
                .build();

        if (dto.getContactId() != null) {
            deal.setContact(contactService.findById(dto.getContactId()));
        }
        if (dto.getStageId() != null) {
            deal.setStage(stageService.findById(dto.getStageId()));
        } else {
            // Default to first stage
            List<PipelineStage> stages = stageService.findAllOrdered();
            if (!stages.isEmpty()) {
                deal.setStage(stages.get(0));
            }
        }
        if (dto.getExpectedCloseDate() != null && !dto.getExpectedCloseDate().isEmpty()) {
            deal.setExpectedCloseDate(LocalDate.parse(dto.getExpectedCloseDate()));
        }

        Deal saved = dealRepository.save(deal);

        // Create initial history
        DealHistory history = DealHistory.builder()
                .deal(saved)
                .toStage(saved.getStage())
                .changedBy(owner)
                .changedAt(LocalDateTime.now())
                .notes("Deal created")
                .build();
        dealHistoryRepository.save(history);

        return saved;
    }

    public Deal update(Long id, DealDTO dto) {
        Deal deal = findById(id);
        deal.setTitle(dto.getTitle());
        deal.setValue(dto.getValue() != null ? dto.getValue() : BigDecimal.ZERO);
        deal.setDescription(dto.getDescription());

        if (dto.getContactId() != null) {
            deal.setContact(contactService.findById(dto.getContactId()));
        }
        if (dto.getExpectedCloseDate() != null && !dto.getExpectedCloseDate().isEmpty()) {
            deal.setExpectedCloseDate(LocalDate.parse(dto.getExpectedCloseDate()));
        }

        return dealRepository.save(deal);
    }

    @Transactional
    public Deal updateStage(Long dealId, Long newStageId, String username) {
        Deal deal = findById(dealId);
        PipelineStage fromStage = deal.getStage();
        PipelineStage toStage = stageService.findById(newStageId);
        User changedBy = userService.findByUsername(username);

        deal.setStage(toStage);
        dealRepository.save(deal);

        // Track history
        DealHistory history = DealHistory.builder()
                .deal(deal)
                .fromStage(fromStage)
                .toStage(toStage)
                .changedBy(changedBy)
                .changedAt(LocalDateTime.now())
                .notes("Stage changed from " + (fromStage != null ? fromStage.getName() : "none") + " to " + toStage.getName())
                .build();
        dealHistoryRepository.save(history);

        return deal;
    }

    public Deal findById(Long id) {
        return dealRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Deal not found"));
    }

    public List<DealDTO> findAll() {
        return dealRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<DealDTO> findByStage(Long stageId) {
        return dealRepository.findByStageIdOrdered(stageId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<DealDTO> search(String query) {
        return dealRepository.search(query).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public void delete(Long id) {
        dealRepository.deleteById(id);
    }

    public long count() {
        return dealRepository.count();
    }

    public BigDecimal totalPipelineValue() {
        return dealRepository.totalPipelineValue();
    }

    public long countByStage(Long stageId) {
        return dealRepository.countByStageId(stageId);
    }

    public BigDecimal sumValueByStage(Long stageId) {
        return dealRepository.sumValueByStageId(stageId);
    }

    public List<DealHistory> getDealHistory(Long dealId) {
        return dealHistoryRepository.findByDealIdOrderByChangedAtDesc(dealId);
    }

    public DealDTO toDTO(Deal deal) {
        DealDTO dto = new DealDTO();
        dto.setId(deal.getId());
        dto.setTitle(deal.getTitle());
        dto.setValue(deal.getValue());
        dto.setDescription(deal.getDescription());

        if (deal.getContact() != null) {
            dto.setContactId(deal.getContact().getId());
            dto.setContactName(deal.getContact().getFullName());
        }
        if (deal.getStage() != null) {
            dto.setStageId(deal.getStage().getId());
            dto.setStageName(deal.getStage().getName());
            dto.setStageColor(deal.getStage().getColor());
        }
        if (deal.getOwner() != null) {
            dto.setOwnerId(deal.getOwner().getId());
            dto.setOwnerName(deal.getOwner().getFullName());
        }
        if (deal.getExpectedCloseDate() != null) {
            dto.setExpectedCloseDate(deal.getExpectedCloseDate().toString());
        }
        if (deal.getCreatedAt() != null) dto.setCreatedAt(deal.getCreatedAt().format(formatter));
        if (deal.getUpdatedAt() != null) dto.setUpdatedAt(deal.getUpdatedAt().format(formatter));

        return dto;
    }
}
