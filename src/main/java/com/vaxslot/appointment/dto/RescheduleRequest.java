package com.vaxslot.appointment.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RescheduleRequest {

    @NotNull(message = "New Slot ID is required")
    private Long newSlotId;
}
