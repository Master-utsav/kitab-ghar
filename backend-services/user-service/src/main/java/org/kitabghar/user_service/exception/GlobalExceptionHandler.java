package org.kitabghar.user_service.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.kitabghar.user_service.dto.ApiResponse;
import org.kitabghar.user_service.enums.ResponseStatus;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiResponse<Map<String, String>>> handleValidation(MethodArgumentNotValidException ex) {
		Map<String, String> errors = new LinkedHashMap<>();
		for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
			errors.put(fieldError.getField(), fieldError.getDefaultMessage());
		}
		return ResponseEntity
				.status(HttpStatus.BAD_REQUEST)
				.body(new ApiResponse<>(HttpStatus.BAD_REQUEST, ResponseStatus.ERROR, "Validation failed", errors));
	}

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ApiResponse<Void>> handleNotFound(ResourceNotFoundException ex) {
		return ResponseEntity
				.status(HttpStatus.NOT_FOUND)
				.body(new ApiResponse<>(HttpStatus.NOT_FOUND, ResponseStatus.ERROR, ex.getMessage(), null));
	}

	@ExceptionHandler(UserAlreadyExistsException.class)
	public ResponseEntity<ApiResponse<Void>> handleConflict(UserAlreadyExistsException ex) {
		return ResponseEntity
				.status(HttpStatus.CONFLICT)
				.body(new ApiResponse<>(HttpStatus.CONFLICT, ResponseStatus.ERROR, ex.getMessage(), null));
	}

	@ExceptionHandler(InvalidOtpException.class)
	public ResponseEntity<ApiResponse<Void>> handleInvalidOtp(InvalidOtpException ex) {
		return ResponseEntity
				.status(HttpStatus.BAD_REQUEST)
				.body(new ApiResponse<>(HttpStatus.BAD_REQUEST, ResponseStatus.ERROR, ex.getMessage(), null));
	}

	@ExceptionHandler({InvalidTokenException.class, BadCredentialsException.class, AuthenticationException.class})
	public ResponseEntity<ApiResponse<Void>> handleUnauthorized(RuntimeException ex) {
		String message = ex instanceof BadCredentialsException
				? "Invalid username/email or password"
				: ex.getMessage();
		return ResponseEntity
				.status(HttpStatus.UNAUTHORIZED)
				.body(new ApiResponse<>(HttpStatus.UNAUTHORIZED, ResponseStatus.ERROR, message, null));
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ApiResponse<Void>> handleAccessDenied(AccessDeniedException ex) {
		return ResponseEntity
				.status(HttpStatus.FORBIDDEN)
				.body(new ApiResponse<>(HttpStatus.FORBIDDEN, ResponseStatus.ERROR, ex.getMessage(), null));
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiResponse<Void>> handleGeneric(Exception ex) {
		return ResponseEntity
				.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.body(new ApiResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, ResponseStatus.ERROR, ex.getMessage(), null));
	}
}
