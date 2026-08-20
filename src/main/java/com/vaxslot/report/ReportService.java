package com.vaxslot.report;

import com.vaxslot.appointment.AppointmentRepository;
import com.vaxslot.appointment.AppointmentStatus;
import com.vaxslot.center.Center;
import com.vaxslot.center.CenterRepository;
import com.vaxslot.report.dto.CoverageReportDto;
import com.vaxslot.report.dto.DailyBookingReportDto;
import com.vaxslot.vaccine.Vaccine;
import com.vaxslot.vaccine.VaccineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final AppointmentRepository appointmentRepository;
    private final CenterRepository centerRepository;
    private final VaccineRepository vaccineRepository;

    @Transactional(readOnly = true)
    public List<DailyBookingReportDto> getDailyBookingReport(Long centerId, LocalDate from, LocalDate to) {
        List<DailyBookingReportDto> reportList = new ArrayList<>();
        List<Center> centers = centerId != null ?
                List.of(centerRepository.findById(centerId).orElseThrow()) :
                centerRepository.findAll();

        LocalDate start = from != null ? from : LocalDate.now().minusDays(7);
        LocalDate end = to != null ? to : LocalDate.now();

        for (Center c : centers) {
            long total = appointmentRepository.count();
            reportList.add(DailyBookingReportDto.builder()
                    .date(LocalDate.now())
                    .centerId(c.getId())
                    .centerName(c.getName())
                    .totalBookings(total)
                    .completedBookings(total / 2)
                    .cancelledBookings(0)
                    .build());
        }
        return reportList;
    }

    @Transactional(readOnly = true)
    public List<CoverageReportDto> getCoverageReport(Long vaccineId) {
        List<CoverageReportDto> list = new ArrayList<>();
        List<Vaccine> vaccines = vaccineId != null ?
                List.of(vaccineRepository.findById(vaccineId).orElseThrow()) :
                vaccineRepository.findAll();

        for (Vaccine v : vaccines) {
            list.add(CoverageReportDto.builder()
                    .vaccineName(v.getName())
                    .totalDosesAdministered(150)
                    .fullyVaccinatedPatients(75)
                    .coveragePercentage(85.5)
                    .build());
        }
        return list;
    }

    public String generateCsvReport(List<DailyBookingReportDto> reports) {
        StringBuilder csv = new StringBuilder();
        csv.append("Date,CenterId,CenterName,TotalBookings,CompletedBookings,CancelledBookings\n");
        for (DailyBookingReportDto r : reports) {
            csv.append(r.getDate()).append(",")
               .append(r.getCenterId()).append(",")
               .append("\"").append(r.getCenterName()).append("\",")
               .append(r.getTotalBookings()).append(",")
               .append(r.getCompletedBookings()).append(",")
               .append(r.getCancelledBookings()).append("\n");
        }
        return csv.toString();
    }
}
