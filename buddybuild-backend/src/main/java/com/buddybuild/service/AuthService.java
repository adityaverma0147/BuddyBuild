package com.buddybuild.service;

import com.buddybuild.dto.request.LoginRequest;
import com.buddybuild.dto.request.RegisterRequest;
import com.buddybuild.dto.response.AuthResponse;
import com.buddybuild.entity.PendingUser;
import com.buddybuild.entity.User;
import com.buddybuild.enums.Role;
import com.buddybuild.exception.CustomException;
import com.buddybuild.repository.PendingUserRepository;
import com.buddybuild.repository.UserRepository;
import com.buddybuild.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {
    private static final int MAX_FAILED_LOGIN_ATTEMPTS = 3;
    private static final int OTP_EXPIRY_MINUTES = 10;
    private static final String LOCKED_MESSAGE = "Account is locked for 24 hours due to 3 failed attempts";

    private final UserRepository userRepository;
    private final PendingUserRepository pendingUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final EmailService emailService;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    public AuthResponse register(RegisterRequest request) {
        // 1. Check if email already belongs to a verified user
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new CustomException("Email is already registered: " + request.getEmail());
        }

        // 2. Generate OTP
        String otp = String.valueOf((int) (Math.random() * 900000) + 100000);

        // 3. Map role
        Role userRole = switch (request.getRole().toLowerCase()) {
            case "lead", "leader" -> Role.LEADER;
            default -> Role.STUDENT;
        };

        // 4. Upsert the PendingUser record
        PendingUser pendingUser = pendingUserRepository.findByEmail(request.getEmail())
                .orElse(new PendingUser());

        pendingUser.setFullName(request.getFullName());
        pendingUser.setEmail(request.getEmail());
        pendingUser.setPassword(passwordEncoder.encode(request.getPassword()));
        pendingUser.setRole(userRole);
        pendingUser.setSemester(request.getSemester());
        pendingUser.setSection(request.getSection());
        pendingUser.setOtp(otp);
        pendingUser.setCreatedAt(LocalDateTime.now());

        pendingUserRepository.save(pendingUser);

        // 5. Send verification email
        emailService.sendVerificationCode(pendingUser.getEmail(), otp);

        // Note: Return a partial AuthResponse (without userId since they aren't fully registered)
        return AuthResponse.builder()
                .fullName(pendingUser.getFullName())
                .email(pendingUser.getEmail())
                .role(pendingUser.getRole())
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmailCaseSensitive(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (user.isDeleted() || !user.isEnabled()) {
            throw new BadCredentialsException("Invalid email or password");
        }

        if (user.isAccountLocked()) {
            if (user.getAccountLockedUntil() != null &&
                    !user.getAccountLockedUntil().isAfter(LocalDateTime.now())) {
                clearLoginLock(user);
            } else {
                throw new LockedException(LOCKED_MESSAGE);
            }
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            user.setFailedLoginAttempts(user.getFailedLoginAttempts() + 1);
            if (user.getFailedLoginAttempts() >= MAX_FAILED_LOGIN_ATTEMPTS) {
                user.setAccountLocked(true);
                user.setAccountLockedUntil(LocalDateTime.now().plusHours(24));
                userRepository.save(user);
                throw new LockedException(LOCKED_MESSAGE);
            }

            userRepository.save(user);
            throw new BadCredentialsException("Invalid email or password");
        }

        if (user.getFailedLoginAttempts() != 0) {
            clearLoginLock(user);
        }

        UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .build();

        String token = jwtUtil.generateToken(userDetails);

        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .userId(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }

    private void clearLoginLock(User user) {
        user.setFailedLoginAttempts(0);
        user.setAccountLocked(false);
        user.setAccountLockedUntil(null);
        userRepository.save(user);
    }

    public void verifyOtp(String email, String otp) {
        // Find them in the pending table
        PendingUser pending = pendingUserRepository.findByEmail(email)
                .orElseThrow(() -> new CustomException("No pending registration found for this email."));

        // Check OTP expiry (10 minutes)
        if (pending.getCreatedAt().plusMinutes(OTP_EXPIRY_MINUTES).isBefore(LocalDateTime.now())) {
            throw new CustomException("OTP has expired. Please register again to receive a new code.");
        }

        // Check the OTP
        if (!pending.getOtp().equals(otp)) {
            throw new CustomException("Invalid OTP code.");
        }

        // If OTP is valid, promote them to actual User table!
        User user = User.builder()
                .fullName(pending.getFullName())
                .email(pending.getEmail())
                .password(pending.getPassword())
                .role(pending.getRole())
                .semester(pending.getSemester())
                .section(pending.getSection())
                .enabled(true)
                .build();

        userRepository.save(user);

        // Remove from pending table
        pendingUserRepository.delete(pending);
    }

    public void forgotPassword(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new CustomException("User not found with email: " + email));

        String token = java.util.UUID.randomUUID().toString();
        user.setResetToken(token);
        user.setResetTokenExpiry(LocalDateTime.now().plusHours(1));
        userRepository.save(user);

        String resetLink = frontendUrl + "/reset-password.html?token=" + token;
        emailService.sendPasswordResetLink(email, resetLink);
    }

    public void resetPassword(String token, String newPassword) {
        User user = userRepository.findByResetToken(token)
                .orElseThrow(() -> new CustomException("Invalid or expired reset token."));

        if (user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new CustomException("Reset token has expired.");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);
    }
}
