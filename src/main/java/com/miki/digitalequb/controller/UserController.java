package com.miki.digitalequb.controller;

import com.miki.digitalequb.dto.UserRegistrationRequest;
import com.miki.digitalequb.entity.Payment;
import com.miki.digitalequb.entity.User;
import com.miki.digitalequb.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // 1. መመዝገቢያ
    @PostMapping("/register")
    public ResponseEntity<User> register(@Valid @RequestBody UserRegistrationRequest request) {
        return ResponseEntity.ok(userService.registerUser(request));
    }

    // 2. የኔ ፕሮፋይል
    @GetMapping("/profile/{id}")
    public ResponseEntity<User> getProfile(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserProfile(id));
    }

    // 3. ፕሮፋይል ማስተካከያ
    @PutMapping("/profile/{id}")
    public ResponseEntity<User> updateProfile(@PathVariable Long id, @RequestBody User user) {
        return ResponseEntity.ok(userService.updateProfile(id, user));
    }

    // 4. የኔ የክፍያ ታሪክ
    @GetMapping("/payments/{id}")
    public ResponseEntity<List<Payment>> getMyPayments(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getMyPaymentHistory(id));
    }
}