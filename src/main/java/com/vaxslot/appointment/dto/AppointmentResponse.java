package com.vaxslot.appointment.dto;

import com.vaxslot.appointment.Appointment;
import com.vaxslot.appointment.AppointmentStatus;
import com.vaxslot.center.dto.CenterResponse;
import com.vaxslot.slot.dto.SlotResponse;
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
public class AppointmentResponse {
    private Long id;
    private String appointmentNumber;
    private UserProfileResponse user;
    private DependentResponse dependent;
    private SlotResponse slot;
    private VaccineResponse vaccine;
    private CenterResponse center;
    private int doseNumber;
    private AppointmentStatus status;
    private LocalDateTime checkInTime;
    private LocalDateTime vaccinatedTime;
    private String qrCodeData;
    private LocalDateTime createdAt;

    public static AppointmentResponse from(Appointment app) {
        return AppointmentResponse.builder()
                .id(app.getId())
                .appointmentNumber(app.getAppointmentNumber())
                .user(UserProfileResponse.from(app.getUser()))
                .dependent(app.getDependent() != null ? DependentResponse.from(app.getDependent()) : null)
                .slot(SlotResponse.from(app.getSlot()))
                .vaccine(VaccineResponse.from(app.getVaccine()))
                .center(CenterResponse.from(app.getCenter()))
                .doseNumber(app.getDoseNumber())
                .status(app.getStatus())
                .checkInTime(app.getCheckInTime())
                .vaccinatedTime(app.getVaccinatedTime())
                .qrCodeData(app.getQrCodeData())
                .createdAt(app.getCreatedAt())
                .build();
    }
}
