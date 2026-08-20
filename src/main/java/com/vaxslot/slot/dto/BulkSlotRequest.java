package com.vaxslot.slot.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class BulkSlotRequest {

    @NotNull(message = "Center ID is required")
    private Long centerId;

    @NotNull(message = "Vaccine ID is required")
    private Long vaccineId;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    private LocalDate endDate;

    @NotNull(message = "Start time is required")
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    private LocalTime endTime;

    @Min(value = 5, message = "Slot duration minutes must be at least 5")
    private int slotDurationMinutes = 30;

    @Min(value = 1, message = "Capacity per slot must be at least 1")
    private int capacityPerSlot = 10;
}
