package com.crm.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class DealDTO {
    private Long id;
    private String title;
    private BigDecimal value;
    private Long contactId;
    private String contactName;
    private Long stageId;
    private String stageName;
    private String stageColor;
    private Long ownerId;
    private String ownerName;
    private String expectedCloseDate;
    private String description;
    private String createdAt;
    private String updatedAt;
}
