package com.crm.dto;

import lombok.Data;

@Data
public class ContactDTO {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String company;
    private String address;
    private String notes;
    private Long ownerId;
    private String ownerName;
    private String createdAt;
    private String updatedAt;
}
