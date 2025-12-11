package thanhdon.com.example.indentity.controller;

import java.text.ParseException;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nimbusds.jose.JOSEException;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import thanhdon.com.example.indentity.dto.request.AuthenticationRequest;
import thanhdon.com.example.indentity.dto.request.LogoutRequest;
import thanhdon.com.example.indentity.dto.response.ApiResponse;
import thanhdon.com.example.indentity.dto.response.AuthenticationResponse;
import thanhdon.com.example.indentity.service.AuthenticationService;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationController {
  AuthenticationService authenticationService;

  @PostMapping("/login")
  public ApiResponse<AuthenticationResponse> login(@RequestBody AuthenticationRequest request) {
    AuthenticationResponse response = authenticationService.authenticate(request);
    return ApiResponse.<AuthenticationResponse>builder()
        .result(response)
        .build();
  }

  @PostMapping("/logout")
  public ApiResponse<Void> logout(@RequestBody LogoutRequest token) throws ParseException, JOSEException {
    authenticationService.logout(token);
    return ApiResponse.<Void>builder()
        .message("Logout successfully")
        .build();
  }
}
