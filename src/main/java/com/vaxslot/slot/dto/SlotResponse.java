package com.vaxslot.slot.dto;

import com.vaxslot.center.dto.CenterResponse;
import com.vaxslot.slot.Slot;
import com.vaxslot.slot.SlotStatus;
import com.vaxslot.vaccine.dto.VaccineResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SlotResponse {
    private Long id;
    private CenterResponse center;
    private VaccineResponse vaccine;
    private LocalDate slotDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private int totalCapacity;
    private int bookedCount;
    private int remainingSeats;
    private Long version;
    private SlotStatus status;

    public static SlotResponse from(Slot slot) {
        return SlotResponse.builder()
                .id(slot.getId())
                .center(CenterResponse.from(slot.getCenter()))
                .vaccine(VaccineResponse.from(slot.getVaccine()))
                .slotDate(slot.getSlotDate())
                .startTime(slot.getStartTime())
                .endTime(slot.getEndTime())
                .totalCapacity(slot.getTotalCapacity())
                .bookedCount(slot.getBookedCount())
                .remainingSeats(Math.max(0, slot.getTotalCapacity() - slot.getBookedCount()))
                .version(slot.getVersion())
                .status(slot.getStatus())
                .build();
    }
}
