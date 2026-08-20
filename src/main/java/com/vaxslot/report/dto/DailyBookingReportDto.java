package com.vaxslot.report.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyBookingReportDto {
    private LocalDate date;
    private Long centerId;
    private String centerName;
    private long totalBookings;
    private long completedBookings;
    private long cancelledBookings;
}
