package com.crm.dto;

import lombok.Data;

@Data
public class ReminderDTO {
    private Long id;
    private String title;
    private String description;
    private String dueDateTime;
    private String type;
    private String status;
    private Long userId;
    private String userName;
    private Long dealId;
    private String dealTitle;
    private Long contactId;
    private String contactName;
    private String createdAt;
}
