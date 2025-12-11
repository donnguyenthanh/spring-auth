package thanhdon.com.example.indentity.service;

import java.util.Calendar;
import java.util.Date;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import thanhdon.com.example.indentity.Repository.UserRepository;
import thanhdon.com.example.indentity.Repository.VerificationTokenRepository;
import thanhdon.com.example.indentity.entity.User;
import thanhdon.com.example.indentity.entity.VerificationToken;
import thanhdon.com.example.indentity.exception.AppException;
import thanhdon.com.example.indentity.exception.ErrorCode;

@Service
@RequiredArgsConstructor
@Slf4j
public class VerificationService {

  private final VerificationTokenRepository tokenRepository;
  private final UserRepository userRepository;
  private final EmailService emailService;

  private static final int EXPIRATION_HOURS = 24;

  @Transactional
  public void createVerificationToken(User user) {
    tokenRepository.findByUser(user).ifPresent(tokenRepository::delete);
    String tokenValue = UUID.randomUUID().toString();
    // Calculate expiry date
    Calendar calendar = Calendar.getInstance();
    calendar.add(Calendar.HOUR, EXPIRATION_HOURS);
    Date expiryDate = calendar.getTime();

    // Create and save token
    VerificationToken token = VerificationToken.builder()
        .token(tokenValue)
        .user(user)
        .expiryDate(expiryDate)
        .createdAt(new Date())
        .build();

    tokenRepository.save(token);

    // Send verification email
    emailService.sendVerificationEmail(user.getEmail(), user.getFullName(), tokenValue);

    log.info("Verification token created for user: {}", user.getEmail());
  }

  @Transactional
  public void verifyEmail(String tokenValue) {
    VerificationToken token = tokenRepository.findByToken(tokenValue)
        .orElseThrow(() -> new AppException(ErrorCode.INVALID_TOKEN));

    if (token.isExpired()) {
      tokenRepository.delete(token);
      throw new AppException(ErrorCode.TOKEN_EXPIRED);
    }

    User user = token.getUser();
    user.setEmailVerified(true);
    userRepository.save(user);
    tokenRepository.delete(token);

    log.info("Email verified for user: {}", user.getEmail());
  }

  @Transactional
  public void resendVerificationEmail(String email) {
    User user = userRepository.findByEmail(email)
        .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

    if (user.getEmailVerified()) {
      throw new AppException(ErrorCode.EMAIL_ALREADY_VERIFIED);
    }

    createVerificationToken(user);
  }
}
