package thanhdon.com.example.indentity.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import thanhdon.com.example.indentity.service.OAuth2AuthenticationService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class OAuth2Controller {

  private final OAuth2AuthenticationService oauth2AuthenticationService;

  @GetMapping("/")
  public Map<String, Object> home(@AuthenticationPrincipal OAuth2User principal) {
    if (principal == null) {
      Map<String, Object> response = new HashMap<>();
      response.put("message", "Not authenticated");
      return response;
    }

    // Generate JWT token from OAuth2 user
    return oauth2AuthenticationService.authenticateOAuth2User(principal);
  }

  @GetMapping("/user")
  public Map<String, Object> user(@AuthenticationPrincipal OAuth2User principal) {
    Map<String, Object> response = new HashMap<>();

    if (principal != null) {
      response.put("name", principal.getAttribute("name"));
      response.put("email", principal.getAttribute("email"));
      response.put("picture", principal.getAttribute("picture"));
      response.put("sub", principal.getAttribute("sub"));
    }

    return response;
  }
}
