package com.miki.digitalequb.service;

import com.miki.digitalequb.dto.UserRegistrationRequest;
import com.miki.digitalequb.entity.Payment;
import com.miki.digitalequb.entity.User;
import com.miki.digitalequb.repository.PaymentRepository;
import com.miki.digitalequb.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final PaymentRepository paymentRepository;

    // 1. ተጠቃሚ መመዝገብ
    public User registerUser(UserRegistrationRequest request) {
        if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new RuntimeException("Phone number already taken!");
        }

        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        return userRepository.save(user);
    }

    // 2. የተጠቃሚውን ፕሮፋይል ማግኘት
    public User getUserProfile(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // 3. ፕሮፋይል ማስተካከል
    public User updateProfile(Long userId, User updatedInfo) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setFirstName(updatedInfo.getFirstName());
        user.setLastName(updatedInfo.getLastName());
        user.setEmail(updatedInfo.getEmail());

        return userRepository.save(user);
    }

    // 4. የተጠቃሚውን የክፍያ ታሪክ ማግኘት
    public List<Payment> getMyPaymentHistory(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        // የተስተካከለ ሜተድ
        return paymentRepository.findByUserOrderByPaymentDateDesc(user);
    }
}