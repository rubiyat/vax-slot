package com.vaxslot.report.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CoverageReportDto {
    private String vaccineName;
    private long totalDosesAdministered;
    private long fullyVaccinatedPatients;
    private double coveragePercentage;
}
