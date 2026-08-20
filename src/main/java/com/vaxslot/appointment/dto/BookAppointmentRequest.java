package com.vaxslot.appointment.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BookAppointmentRequest {

    @NotNull(message = "Slot ID is required")
    private Long slotId;

    private Long dependentId; // Null if booking for primary user

    private String idempotencyKey;
}
