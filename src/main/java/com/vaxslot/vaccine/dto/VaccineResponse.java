package com.vaxslot.vaccine.dto;

import com.vaxslot.vaccine.Vaccine;
import com.vaxslot.vaccine.VaccineStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VaccineResponse {
    private Long id;
    private String name;
    private String manufacturer;
    private int requiredDoses;
    private int intervalDays;
    private int minAge;
    private int maxAge;
    private String targetGender;
    private VaccineStatus status;
    private LocalDateTime createdAt;

    public static VaccineResponse from(Vaccine vaccine) {
        return VaccineResponse.builder()
                .id(vaccine.getId())
                .name(vaccine.getName())
                .manufacturer(vaccine.getManufacturer())
                .requiredDoses(vaccine.getRequiredDoses())
                .intervalDays(vaccine.getIntervalDays())
                .minAge(vaccine.getMinAge())
                .maxAge(vaccine.getMaxAge())
                .targetGender(vaccine.getTargetGender())
                .status(vaccine.getStatus())
                .createdAt(vaccine.getCreatedAt())
                .build();
    }
}
