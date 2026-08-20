package com.vaxslot.center.dto;

import com.vaxslot.center.Center;
import com.vaxslot.center.CenterStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CenterResponse {
    private Long id;
    private String name;
    private String address;
    private String city;
    private String district;
    private Double latitude;
    private Double longitude;
    private String contactPhone;
    private String operatingHoursJson;
    private int maxDailyCapacity;
    private CenterStatus status;
    private LocalDateTime createdAt;

    public static CenterResponse from(Center center) {
        return CenterResponse.builder()
                .id(center.getId())
                .name(center.getName())
                .address(center.getAddress())
                .city(center.getCity())
                .district(center.getDistrict())
                .latitude(center.getLatitude())
                .longitude(center.getLongitude())
                .contactPhone(center.getContactPhone())
                .operatingHoursJson(center.getOperatingHoursJson())
                .maxDailyCapacity(center.getMaxDailyCapacity())
                .status(center.getStatus())
                .createdAt(center.getCreatedAt())
                .build();
    }
}
