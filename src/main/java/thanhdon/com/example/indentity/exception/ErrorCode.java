package thanhdon.com.example.indentity.exception;

import org.springframework.http.HttpStatus;

import lombok.Getter;

@Getter
public enum ErrorCode {
  UNCATEGORIZED_EXCEPTION(9999, "Uncategorized error", HttpStatus.INTERNAL_SERVER_ERROR),
  USER_NOT_FOUND(1001, "User not found", HttpStatus.NOT_FOUND),
  UNAUTHORIZED(1007, "You do not have permission", HttpStatus.FORBIDDEN),
  INVALID_KEY(1008, "Invalid key", HttpStatus.BAD_REQUEST),
  INVALID_PASSWORD(1009, "Password must be at least {min} characters long", HttpStatus.BAD_REQUEST),
  USER_ALREADY_EXISTS(1002, "User already exists", HttpStatus.CONFLICT),
  UNAUTHENTICATION(1003, "Invalid email or password", HttpStatus.UNAUTHORIZED),
  INVALID_TOKEN(1010, "Invalid or expired verification token", HttpStatus.BAD_REQUEST),
  TOKEN_EXPIRED(1011, "Verification token has expired", HttpStatus.BAD_REQUEST),
  EMAIL_ALREADY_VERIFIED(1012, "Email is already verified", HttpStatus.BAD_REQUEST);

  ErrorCode(int code, String message, HttpStatus httpStatus) {
    this.code = code;
    this.message = message;
    this.httpStatus = httpStatus;
  }

  private final int code;
  private final String message;
  private final HttpStatus httpStatus;

}
