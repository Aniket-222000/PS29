package com.crm.dto;

import lombok.Data;

@Data
public class ActivityDTO {
    private Long id;
    private String type;
    private String subject;
    private String description;
    private Long contactId;
    private String contactName;
    private Long dealId;
    private String dealTitle;
    private Long performedById;
    private String performedByName;
    private String activityDate;
}
