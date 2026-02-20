package com.miki.digitalequb.controller;

import com.miki.digitalequb.config.JwtService;
import com.miki.digitalequb.dto.LoginRequest;
import com.miki.digitalequb.dto.LoginResponse;
import com.miki.digitalequb.entity.User;
import com.miki.digitalequb.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final UserDetailsService userDetailsService; // አዲስ የተጨመረ
    private final JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        // 1. Authenticate (Check email & password)
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // 2. ተጠቃሚውን ከዳታቤዝ መፈለግ (ለ Response መረጃ ለማግኘት - ID, Name, Role)
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + request.getEmail()));

        // 3. ተጠቃሚውን ወደ UserDetails መቀየር (ለ Token ማመንጫ)
        // ስህተቱን የሚያጠፋው ይህ መስመር ነው
        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());

        // 4. Token ማመንጨት (አሁን userDetails ስለሆነ በትክክል ይሰራል)
        final String token = jwtService.generateToken(userDetails);

        // 5. ሁሉንም መረጃ በአንድ ላይ መመለስ
        return ResponseEntity.ok(new LoginResponse(
                token,
                user.getId(),
                user.getFirstName(),
                user.getRole().name()
        ));
    }
}