package thanhdon.com.example.indentity.service;

import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import thanhdon.com.example.indentity.Repository.RoleRepository;
import thanhdon.com.example.indentity.Repository.UserRepository;
import thanhdon.com.example.indentity.constant.AuthProvider;
import thanhdon.com.example.indentity.constant.PredefinedRole;
import thanhdon.com.example.indentity.dto.request.UserCreationRequest;
import thanhdon.com.example.indentity.dto.response.UserCreationResponse;
import thanhdon.com.example.indentity.entity.Role;
import thanhdon.com.example.indentity.entity.User;
import thanhdon.com.example.indentity.exception.AppException;
import thanhdon.com.example.indentity.exception.ErrorCode;
import thanhdon.com.example.indentity.mapper.UserMapper;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class UserService {
  private UserRepository userRepository;
  private UserMapper userMapper;
  private PasswordEncoder passwordEncoder;
  private RoleRepository roleRepository;
  private VerificationService verificationService;

  public UserCreationResponse createUser(UserCreationRequest request) {
    try {
      if (userRepository.existsByEmail(request.getEmail())) {
        throw new AppException(ErrorCode.USER_ALREADY_EXISTS);
      }
      User user = userMapper.toUser(request);

      HashSet<Role> roles = new HashSet<>();
      roleRepository.findById(PredefinedRole.USER).ifPresent(role -> {
        roles.add(role);
      });
      user.setRoles(roles);
      user.setPassword(passwordEncoder.encode(request.getPassword()));
      user.setEmailVerified(false);
      user.setAuthProvider(AuthProvider.LOCAL);
      User savedUser = userRepository.save(user);
      verificationService.createVerificationToken(savedUser);
      return userMapper.toUserCreationResponse(savedUser);
    } catch (AppException e) {
      log.error("AppException during user creation: {}", e.getMessage());
      throw e;
    } catch (Exception e) {
      log.error("Unexpected error during user creation", e);
      throw new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION);
    }
  }

  @PreAuthorize("hasRole('ADMIN')")
  public List<UserCreationResponse> getAllUsers() {
    List<User> users = userRepository.findAll();
    return users.stream()
        .map(userMapper::toUserCreationResponse)
        .collect(Collectors.toList());
  }

  public UserCreationResponse getUserById(String id) {
    User user = userRepository.findById(id).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
    return userMapper.toUserCreationResponse(user);
  }

  public UserCreationResponse updateUserById(String id, UserCreationRequest request) {
    User user = userRepository.findById(id).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
    user.setFullName(request.getFullName());
    user.setPassword(request.getPassword());
    // user.setRole(request.getRole());
    return userMapper.toUserCreationResponse(userRepository.save(user));
  }

  public void deleteUserById(String id) {
    User user = userRepository.findById(id).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
    userRepository.delete(user);
  }

}
