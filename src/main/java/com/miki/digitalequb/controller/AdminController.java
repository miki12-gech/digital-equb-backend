package com.miki.digitalequb.controller;

import com.miki.digitalequb.entity.EqubGroup;
import com.miki.digitalequb.entity.Payment;
import com.miki.digitalequb.service.AdminService;
import com.miki.digitalequb.service.EqubService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final EqubService equbService;

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(adminService.getSystemStats());
    }

    @GetMapping("/all-equbs")
    public ResponseEntity<List<EqubGroup>> getAllEqubs() {
        return ResponseEntity.ok(adminService.getAllEqubs());
    }

    @GetMapping("/all-payments")
    public ResponseEntity<List<Payment>> getAllPayments() {
        return ResponseEntity.ok(adminService.getAllPayments());
    }

    // አዲስ፡ እቁብን ማጽደቅ (PENDING -> OPEN)
    @PostMapping("/equb/{id}/approve")
    public ResponseEntity<String> approveEqub(@PathVariable Long id) {
        return ResponseEntity.ok(equbService.approveEqub(id));
    }

    // አዲስ፡ እቁብን ማስጀመር (OPEN -> ACTIVE)
    @PostMapping("/equb/{id}/start")
    public ResponseEntity<String> adminStartEqub(@PathVariable Long id) {
        return ResponseEntity.ok(equbService.startEqub(id));
    }

    // አዲስ፡ እቁብን ማጥፋት
    @DeleteMapping("/equb/{id}")
    public ResponseEntity<Void> deleteEqub(@PathVariable Long id) {
        equbService.deleteEqub(id);
        return ResponseEntity.ok().build();
    }
}