package com.miki.digitalequb.service;

import com.miki.digitalequb.entity.EqubGroup;
import com.miki.digitalequb.entity.EqubStatus;
import com.miki.digitalequb.entity.Payment;
import com.miki.digitalequb.repository.EqubGroupRepository;
import com.miki.digitalequb.repository.PaymentRepository;
import com.miki.digitalequb.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final EqubGroupRepository equbGroupRepository;
    private final PaymentRepository paymentRepository;

    // 1. አጠቃላይ የሲስተሙን ስታቲስቲክስ ማግኘት
    public Map<String, Object> getSystemStats() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalUsers", userRepository.count());
        stats.put("activeEqubs", equbGroupRepository.countByStatus(EqubStatus.ACTIVE));
        stats.put("pendingEqubs", equbGroupRepository.countByStatus(EqubStatus.PENDING));

        Double totalMoney = paymentRepository.sumAllPayments();
        stats.put("totalMoneyCollected", totalMoney != null ? totalMoney : 0.0);

        return stats;
    }

    // 2. ሁሉንም እቁቦች ማየት
    public List<EqubGroup> getAllEqubs() {
        return equbGroupRepository.findAll();
    }

    // 3. ሁሉንም ክፍያዎች ማየት
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }
}
