package com.miki.digitalequb.controller;

import com.miki.digitalequb.dto.EqubCreateRequest;
import com.miki.digitalequb.dto.EqubDetailsResponse;
import com.miki.digitalequb.dto.JoinEqubRequest;
import com.miki.digitalequb.dto.PaymentRequest;
import com.miki.digitalequb.entity.EqubGroup;
import com.miki.digitalequb.entity.User;
import com.miki.digitalequb.service.EqubService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/equb", "/api/equbs"})
@RequiredArgsConstructor
public class EqubController {

    private final EqubService equbService;

    // 1. ክፍያ ማስጀመር (ይህ የ Chapa Link ይመልሳል)
    @PostMapping("/pay/initiate")
    public ResponseEntity<String> initiatePayment(@Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(equbService.initiatePayment(request));
    }

    // 2. ክፍያ ማረጋገጥ (ቻፓ ተጠቃሚውን ወደዚህ ይመራዋል)
    @GetMapping("/pay/verify/{txRef}")
    public ResponseEntity<String> verifyPayment(@PathVariable String txRef) {
        return ResponseEntity.ok(equbService.verifyAndRecordPayment(txRef));
    }

    // 3. እቁብ መፍጠር
    @PostMapping("/create")
    public ResponseEntity<EqubGroup> create(@Valid @RequestBody EqubCreateRequest request) {
        return ResponseEntity.ok(equbService.createEqubGroup(request));
    }

    // 4. እቁብ መቀላቀል
    @PostMapping("/join")
    public ResponseEntity<String> join(@Valid @RequestBody JoinEqubRequest request) {
        return ResponseEntity.ok(equbService.joinEqub(request));
    }

    // 5. እቁብ ማስጀመር
    @PostMapping("/{id}/start")
    public ResponseEntity<String> startEqub(@PathVariable Long id) {
        return ResponseEntity.ok(equbService.startEqub(id));
    }

    // 6. እጣ ማውጣት
    @PostMapping("/{id}/draw")
    public ResponseEntity<User> drawWinner(@PathVariable Long id) {
        return ResponseEntity.ok(equbService.drawWinner(id));
    }

    // 7. ክፍት እቁቦችን ማየት
    @GetMapping("/available")
    public ResponseEntity<List<EqubGroup>> getAvailable() {
        return ResponseEntity.ok(equbService.getAllAvailableEqubs());
    }

    // 8. የአንድ እቁብ ዝርዝር መረጃ (ማሻሻያ፡ userId በ Query Param ይቀበላል)
    @GetMapping("/{id}/details")
    public ResponseEntity<EqubDetailsResponse> getDetails(
            @PathVariable Long id,
            @RequestParam(required = false) Long userId) {
        return ResponseEntity.ok(equbService.getEqubDetails(id, userId));
    }

    // 9. እኔ ያለሁባቸው እቁቦች
    @GetMapping("/my-equbs/{userId}")
    public ResponseEntity<List<EqubGroup>> getMyEqubs(@PathVariable Long userId) {
        return ResponseEntity.ok(equbService.getMyJoinedEqubs(userId));
    }
}