package com.vaxslot.center.dto;

import com.vaxslot.center.CenterStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CenterRequest {

    @NotBlank(message = "Center name is required")
    private String name;

    @NotBlank(message = "Address is required")
    private String address;

    @NotBlank(message = "City is required")
    private String city;

    @NotBlank(message = "District is required")
    private String district;

    private Double latitude;
    private Double longitude;
    private String contactPhone;
    private String operatingHoursJson;

    @Min(value = 1, message = "Max daily capacity must be at least 1")
    private int maxDailyCapacity = 100;

    private CenterStatus status = CenterStatus.OPEN;
}
