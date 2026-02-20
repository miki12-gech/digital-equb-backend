package com.miki.digitalequb.scheduler;

import com.miki.digitalequb.entity.EqubGroup;
import com.miki.digitalequb.entity.EqubStatus;
import com.miki.digitalequb.repository.EqubGroupRepository;
import com.miki.digitalequb.service.EqubService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j // Log ለመጻፍ ይረዳል
public class EqubScheduler {

    private final EqubGroupRepository equbGroupRepository;
    private final EqubService equbService;

    // በየ 5 ደቂቃው (300,000 milliseconds) በራሱ ይነሳል
    @Scheduled(fixedRate = 300000)
    public void autoDrawWinner() {
        log.info("Checking for automatic equb draws at: {}", LocalDateTime.now());

        // 1. ንቁ (ACTIVE) የሆኑ እቁቦችን ብቻ አምጣ
        List<EqubGroup> activeEqubs = equbGroupRepository.findByStatus(EqubStatus.ACTIVE);

        for (EqubGroup group : activeEqubs) {
            try {
                // እዚህ ጋር እንደ እቁቡ አይነት (ሳምንታዊ/ወርሃዊ) ቼክ ማድረግ ይቻላል
                // ለአሁኑ ግን ሁሉም ሰው ከፍሎ ከሆነ በራሱ እጣ እንዲያወጣ እናድርገው

                log.info("Attempting automatic draw for Equb: {}", group.getName());
                equbService.drawWinner(group.getId());

                // እጣው ከወጣ በኋላ ቀኑን መመዝገብ
                group.setLastDrawDate(LocalDateTime.now());
                equbGroupRepository.save(group);

                log.info("Successfully drew winner for Equb: {}", group.getName());
            } catch (Exception e) {
                // ሁሉም ሰው ካልከፈለ እዚህ ጋር Error ይጥላል፣ እኛ ግን ዝም ብለን እናልፈዋለን
                log.warn("Could not draw winner for {}: {}", group.getName(), e.getMessage());
            }
        }
    }
}