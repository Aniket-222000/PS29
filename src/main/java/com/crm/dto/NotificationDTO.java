package com.crm.dto;

import lombok.Data;

@Data
public class NotificationDTO {
    private Long id;
    private String message;
    private String type;
    private Boolean isRead;
    private String relatedEntityType;
    private Long relatedEntityId;
    private String createdAt;
}
