package thanhdon.com.example.indentity.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.StringJoiner;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSObject;
import com.nimbusds.jose.Payload;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;

import lombok.RequiredArgsConstructor;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import thanhdon.com.example.indentity.Repository.RoleRepository;
import thanhdon.com.example.indentity.Repository.UserRepository;
import thanhdon.com.example.indentity.constant.AuthProvider;
import thanhdon.com.example.indentity.constant.PredefinedRole;
import thanhdon.com.example.indentity.entity.Role;
import thanhdon.com.example.indentity.entity.User;
import thanhdon.com.example.indentity.exception.AppException;
import thanhdon.com.example.indentity.exception.ErrorCode;

@Service
@RequiredArgsConstructor
@Slf4j
public class OAuth2AuthenticationService {

  private final UserRepository userRepository;
  private final RoleRepository roleRepository;

  @NonFinal
  @Value("${jwt.signerKey}")
  protected String signerKey;

  public Map<String, Object> authenticateOAuth2User(OAuth2User oauth2User) {
    String email = oauth2User.getAttribute("email");
    String name = oauth2User.getAttribute("name");
    String picture = oauth2User.getAttribute("picture");

    User user = userRepository.findByEmail(email)
        .orElseGet(() -> createOAuth2User(email, name));

    String token = generateToken(user);

    Map<String, Object> response = new HashMap<>();
    response.put("message", "Welcome! You are authenticated via Google OAuth2");
    response.put("name", name);
    response.put("email", email);
    response.put("picture", picture);
    response.put("token", token);
    response.put("userId", user.getId());

    return response;
  }

  private User createOAuth2User(String email, String name) {
    return userRepository.findByEmail(email)
        .map(existingUser -> {
          existingUser.setEmailVerified(true);
          existingUser.setAuthProvider(AuthProvider.BOTH);
          return userRepository.save(existingUser);
        })
        .orElseGet(() -> {
          HashSet<Role> roles = new HashSet<>();
          roleRepository.findById(PredefinedRole.USER).ifPresent(roles::add);

          User user = User.builder()
              .email(email)
              .fullName(name)
              .password(null)
              .roles(roles)
              .emailVerified(true)
              .authProvider(AuthProvider.GOOGLE)
              .build();

          return userRepository.save(user);
        });
  }

  private String generateToken(User user) {
    JWSHeader header = new JWSHeader(JWSAlgorithm.HS256);
    Date issueTime = new Date();
    Date expiryTime = new Date(Instant.ofEpochMilli(issueTime.getTime())
        .plus(1, ChronoUnit.HOURS)
        .toEpochMilli());

    JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
        .subject(user.getEmail())
        .issuer("thanhdon.com")
        .issueTime(issueTime)
        .expirationTime(expiryTime)
        .jwtID(UUID.randomUUID().toString())
        .claim("scope", buildScope(user))
        .claim("userId", user.getId())
        .build();

    Payload payload = new Payload(jwtClaimsSet.toJSONObject());
    JWSObject jwsObject = new JWSObject(header, payload);

    try {
      jwsObject.sign(new MACSigner(signerKey.getBytes()));
      return jwsObject.serialize();
    } catch (JOSEException e) {
      log.error("Cannot sign token", e);
      throw new AppException(ErrorCode.UNAUTHENTICATION);
    }
  }

  private String buildScope(User user) {
    StringJoiner stringJoiner = new StringJoiner(" ");
    if (!CollectionUtils.isEmpty(user.getRoles()))
      user.getRoles().forEach(role -> {
        stringJoiner.add("ROLE_" + role.getName());
        if (!CollectionUtils.isEmpty(role.getPermissions()))
          role.getPermissions().forEach(permission -> stringJoiner.add(permission.getName()));
      });
    return stringJoiner.toString();
  }
}
