package thanhdon.com.example.indentity.service;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.StringJoiner;
import java.util.UUID;

import org.springframework.util.CollectionUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSObject;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.Payload;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import thanhdon.com.example.indentity.Repository.InvalidatedTokenRepository;
import thanhdon.com.example.indentity.Repository.UserRepository;
import thanhdon.com.example.indentity.dto.request.AuthenticationRequest;
import thanhdon.com.example.indentity.dto.request.LogoutRequest;
import thanhdon.com.example.indentity.dto.response.AuthenticationResponse;
import thanhdon.com.example.indentity.entity.RevokedToken;
import thanhdon.com.example.indentity.entity.User;
import thanhdon.com.example.indentity.exception.AppException;
import thanhdon.com.example.indentity.exception.ErrorCode;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class AuthenticationService {
  UserRepository userRepository;
  PasswordEncoder passwordEncoder;
  InvalidatedTokenRepository invalidatedTokenRepository;

  @NonFinal
  @Value("${jwt.signerKey}")
  protected String signerKey;

  public AuthenticationResponse authenticate(AuthenticationRequest request) {
    var user = userRepository.findByEmail(request.getEmail())
        .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
    boolean authenticate = passwordEncoder.matches(request.getPassword(), user.getPassword());
    log.info("authenticate: {}", authenticate);
    if (!authenticate) {
      throw new AppException(ErrorCode.UNAUTHENTICATION);
    }
    var tokenInfo = generateToken(user);
    log.info("token: {}", tokenInfo.token);
    return AuthenticationResponse.builder()
        .token(tokenInfo.token)
        .expiryTime(tokenInfo.expiryTime)
        .build();
  }

  public void logout(LogoutRequest request) throws ParseException, JOSEException {
    var signToken = verifyToken(request.getToken());
    String jit = signToken.getJWTClaimsSet().getJWTID();
    Date expiryTime = signToken.getJWTClaimsSet().getExpirationTime();
    RevokedToken invalidatedToken = RevokedToken.builder().id(jit).expiryTime(expiryTime).build();
    invalidatedTokenRepository.save(invalidatedToken);
  }

  private TokenInfo generateToken(User user) {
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

    Payload payload = new com.nimbusds.jose.Payload(jwtClaimsSet.toJSONObject());
    JWSObject jwsObject = new JWSObject(header, payload);
    try {
      jwsObject.sign(new MACSigner(signerKey.getBytes()));
      return new TokenInfo(jwsObject.serialize(), expiryTime);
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

  private record TokenInfo(String token, Date expiryTime) {
  }

  private SignedJWT verifyToken(String token) throws JOSEException, ParseException {
    JWSVerifier verifier = new MACVerifier(signerKey.getBytes());
    SignedJWT signedJWT = SignedJWT.parse(token);
    Date expiryTime = signedJWT.getJWTClaimsSet().getExpirationTime();
    var verified = signedJWT.verify(verifier);
    if (!(verified && expiryTime.after(new Date())))
      throw new AppException(ErrorCode.UNAUTHENTICATION);
    if (invalidatedTokenRepository.existsById(signedJWT.getJWTClaimsSet().getJWTID()))
      throw new AppException(ErrorCode.UNAUTHENTICATION);
    return signedJWT;
  }

}
