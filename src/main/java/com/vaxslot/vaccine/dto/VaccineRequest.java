package com.vaxslot.vaccine.dto;

import com.vaxslot.vaccine.VaccineStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VaccineRequest {

    @NotBlank(message = "Vaccine name is required")
    private String name;

    @NotBlank(message = "Manufacturer is required")
    private String manufacturer;

    @Min(value = 1, message = "Required doses must be at least 1")
    private int requiredDoses = 1;

    @Min(value = 0, message = "Interval days cannot be negative")
    private int intervalDays = 0;

    @Min(value = 0, message = "Minimum age cannot be negative")
    private int minAge = 0;

    private int maxAge = 120;
    private String targetGender = "ALL";
    private VaccineStatus status = VaccineStatus.ACTIVE;
}
