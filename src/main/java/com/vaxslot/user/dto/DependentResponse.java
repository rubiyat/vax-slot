package com.vaxslot.user.dto;

import com.vaxslot.user.Dependent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DependentResponse {
    private Long id;
    private Long userId;
    private String fullName;
    private String relationship;
    private LocalDate dob;
    private String gender;
    private String documentType;
    private String documentNumber;
    private String medicalHistory;

    public static DependentResponse from(Dependent dependent) {
        return DependentResponse.builder()
                .id(dependent.getId())
                .userId(dependent.getUser().getId())
                .fullName(dependent.getFullName())
                .relationship(dependent.getRelationship())
                .dob(dependent.getDob())
                .gender(dependent.getGender())
                .documentType(dependent.getDocumentType())
                .documentNumber(dependent.getDocumentNumber())
                .medicalHistory(dependent.getMedicalHistory())
                .build();
    }
}
