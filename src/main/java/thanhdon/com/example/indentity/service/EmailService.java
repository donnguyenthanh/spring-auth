package thanhdon.com.example.indentity.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

  private final JavaMailSender mailSender;

  public void sendVerificationEmail(String toEmail, String userName, String verificationToken) {
    try {
      String verificationUrl = "http://localhost:8080/identity/api/v1/auth/verify-email?token=" + verificationToken;

      SimpleMailMessage message = new SimpleMailMessage();
      message.setFrom("wanglinncc@gmail.com");
      message.setTo(toEmail);
      message.setSubject("Verify your email address");
      message.setText(String.format(
          "Hi %s,\n\n" +
              "Thank you for registering! Please verify your email address by clicking the link below:\n\n" +
              "%s\n\n" +
              "This link will expire in 24 hours.\n\n" +
              "If you didn't create an account, please ignore this email.\n\n" +
              "Best regards,\n" +
              "Your App Team",
          userName, verificationUrl));

      mailSender.send(message);
      log.info("Verification email sent to: {}", toEmail);
    } catch (Exception e) {
      log.error("Failed to send verification email to: {}", toEmail, e);
      throw new RuntimeException("Failed to send verification email", e);
    }
  }

  public void sendPasswordResetEmail(String toEmail, String userName, String resetToken) {
    try {
      String resetUrl = "http://localhost:8080/identity/api/v1/auth/reset-password?token=" + resetToken;

      SimpleMailMessage message = new SimpleMailMessage();
      message.setFrom("wanglinncc@gmail.com");
      message.setTo(toEmail);
      message.setSubject("Reset your password");
      message.setText(String.format(
          "Hi %s,\n\n" +
              "We received a request to reset your password. Click the link below to reset it:\n\n" +
              "%s\n\n" +
              "This link will expire in 1 hour.\n\n" +
              "If you didn't request a password reset, please ignore this email.\n\n" +
              "Best regards,\n" +
              "Your App Team",
          userName, resetUrl));

      mailSender.send(message);
      log.info("Password reset email sent to: {}", toEmail);
    } catch (Exception e) {
      log.error("Failed to send password reset email to: {}", toEmail, e);
      throw new RuntimeException("Failed to send password reset email", e);
    }
  }
}
