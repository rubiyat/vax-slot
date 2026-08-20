package com.vaxslot.user.dto;

import com.vaxslot.user.Role;
import com.vaxslot.user.User;
import com.vaxslot.user.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponse {
    private Long id;
    private String email;
    private String fullName;
    private String phone;
    private String documentType;
    private String documentNumber;
    private LocalDate dob;
    private String gender;
    private String medicalHistory;
    private Role role;
    private UserStatus status;
    private boolean emailVerified;
    private String photoUrl;
    private LocalDateTime createdAt;

    public static UserProfileResponse from(User user) {
        return UserProfileResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .phone(user.getPhone())
                .documentType(user.getDocumentType())
                .documentNumber(user.getDocumentNumber())
                .dob(user.getDob())
                .gender(user.getGender())
                .medicalHistory(user.getMedicalHistory())
                .role(user.getRole())
                .status(user.getStatus())
                .emailVerified(user.isEmailVerified())
                .photoUrl(user.getPhotoUrl())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
