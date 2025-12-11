package thanhdon.com.example.indentity.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import thanhdon.com.example.indentity.dto.request.UserCreationRequest;
import thanhdon.com.example.indentity.dto.response.ApiResponse;
import thanhdon.com.example.indentity.dto.response.UserCreationResponse;
import thanhdon.com.example.indentity.service.UserService;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserController {
  UserService userService;

  @PostMapping("/create")
  public ApiResponse<UserCreationResponse> createUser(@Valid @RequestBody UserCreationRequest request) {
    return ApiResponse.<UserCreationResponse>builder()
        .result(userService.createUser(request))
        .message("create user successfully")
        .build();

  }

  @GetMapping
  public ApiResponse<List<UserCreationResponse>> getAllUsers() {
    return ApiResponse.<List<UserCreationResponse>>builder()
        .result(userService.getAllUsers())
        .message("get all users successfully")
        .build();
  }

  @GetMapping("/{id}")
  public ApiResponse<UserCreationResponse> getUserByEmail(@PathVariable String id) {
    return ApiResponse.<UserCreationResponse>builder()
        .result(userService.getUserById(id))
        .message("get user by email successfully")
        .build();
  }

  @DeleteMapping("/{id}")
  public ApiResponse<Void> deleteUserById(@PathVariable String id) {
    userService.deleteUserById(id);
    return ApiResponse.<Void>builder()
        .message("delete user by id successfully")
        .build();
  }

  @PostMapping("/{id}/update")
  public ApiResponse<UserCreationResponse> updateUserById(
      @PathVariable String id,
      @Valid @RequestBody UserCreationRequest request) {
    return ApiResponse.<UserCreationResponse>builder()
        .result(userService.updateUserById(id, request))
        .message("update user by id successfully")
        .build();
  }
}
