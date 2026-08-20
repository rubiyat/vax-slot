package com.vaxslot.slot;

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
public class SlotScheduler {

    private final SlotRepository slotRepository;

    @Scheduled(cron = "0 0 1 * * ?") // Run at 1 AM daily
    @Transactional
    public void autoExpirePastSlots() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        List<Slot> pastSlots = slotRepository.findBySlotDateBeforeAndStatus(yesterday, SlotStatus.AVAILABLE);

        for (Slot slot : pastSlots) {
            slot.setStatus(SlotStatus.EXPIRED);
        }
        slotRepository.saveAll(pastSlots);
        log.info("Auto-expired {} past available slots", pastSlots.size());
    }
}
