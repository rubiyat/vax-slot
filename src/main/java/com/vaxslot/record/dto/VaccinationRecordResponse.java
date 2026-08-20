package com.vaxslot.record.dto;

import com.vaxslot.center.dto.CenterResponse;
import com.vaxslot.record.VaccinationRecord;
import com.vaxslot.user.dto.DependentResponse;
import com.vaxslot.user.dto.UserProfileResponse;
import com.vaxslot.vaccine.dto.VaccineResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VaccinationRecordResponse {
    private Long id;
    private Long appointmentId;
    private UserProfileResponse user;
    private DependentResponse dependent;
    private VaccineResponse vaccine;
    private CenterResponse center;
    private int doseNumber;
    private int totalDoses;
    private LocalDateTime vaccinatedAt;
    private String administeredBy;
    private String batchNumber;
    private String certNumber;

    public static VaccinationRecordResponse from(VaccinationRecord vr) {
        return VaccinationRecordResponse.builder()
                .id(vr.getId())
                .appointmentId(vr.getAppointment().getId())
                .user(UserProfileResponse.from(vr.getUser()))
                .dependent(vr.getDependent() != null ? DependentResponse.from(vr.getDependent()) : null)
                .vaccine(VaccineResponse.from(vr.getVaccine()))
                .center(CenterResponse.from(vr.getCenter()))
                .doseNumber(vr.getDoseNumber())
                .totalDoses(vr.getTotalDoses())
                .vaccinatedAt(vr.getVaccinatedAt())
                .administeredBy(vr.getAdministeredBy())
                .batchNumber(vr.getBatchNumber())
                .certNumber(vr.getCertNumber())
                .build();
    }
}
