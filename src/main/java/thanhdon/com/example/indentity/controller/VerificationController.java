package thanhdon.com.example.indentity.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import thanhdon.com.example.indentity.service.VerificationService;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class VerificationController {

  private final VerificationService verificationService;

  @GetMapping("/verify-email")
  public ResponseEntity<Map<String, String>> verifyEmail(@RequestParam("token") String token) {
    verificationService.verifyEmail(token);

    Map<String, String> response = new HashMap<>();
    response.put("message", "Email verified successfully! You can now log in.");

    return ResponseEntity.ok(response);
  }

  @PostMapping("/resend-verification")
  public ResponseEntity<Map<String, String>> resendVerification(@RequestParam("email") String email) {
    verificationService.resendVerificationEmail(email);

    Map<String, String> response = new HashMap<>();
    response.put("message", "Verification email has been resent. Please check your inbox.");

    return ResponseEntity.ok(response);
  }
}
