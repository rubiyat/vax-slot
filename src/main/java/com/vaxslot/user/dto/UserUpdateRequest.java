package com.vaxslot.user.dto;

import lombok.Data;

@Data
public class UserUpdateRequest {
    private String fullName;
    private String phone;
    private String medicalHistory;
}
