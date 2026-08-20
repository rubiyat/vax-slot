package com.vaxslot.appointment;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class AppointmentScheduler {

    private final AppointmentRepository appointmentRepository;

    @Scheduled(cron = "0 0 2 * * ?") // Run at 2 AM daily
    @Transactional
    public void markUnattendedAppointmentsAsNoShow() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        List<Appointment> pendingApps = appointmentRepository.findByStatusAndSlotSlotDateBefore(AppointmentStatus.BOOKED, yesterday);

        for (Appointment app : pendingApps) {
            app.setStatus(AppointmentStatus.NO_SHOW);
        }
        appointmentRepository.saveAll(pendingApps);
        log.info("Marked {} unattended past appointments as NO_SHOW", pendingApps.size());
    }
}
