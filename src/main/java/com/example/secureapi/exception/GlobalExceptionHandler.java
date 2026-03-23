package com.example.secureapi.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.util.stream.Collectors;

/**
 * OWASP: generic client messages; no stack traces or internal paths in responses.
 */
@RestControllerAdvice(basePackages = "com.example.secureapi.api")
public class GlobalExceptionHandler {

	private static final URI TYPE_VALIDATION = URI.create("about:blank");
	private static final URI TYPE_BAD_REQUEST = URI.create("about:blank");
	private static final URI TYPE_NOT_FOUND = URI.create("about:blank");
	private static final URI TYPE_AUTH = URI.create("about:blank");

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ProblemDetail> handleValidation(MethodArgumentNotValidException ex) {
		ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Invalid request");
		pd.setTitle("Validation failed");
		pd.setType(TYPE_VALIDATION);
		String fields = ex.getBindingResult().getFieldErrors().stream()
				.map(FieldError::getField)
				.distinct()
				.collect(Collectors.joining(","));
		pd.setProperty("fields", fields);
		return ResponseEntity.badRequest().body(pd);
	}

	/** Thrown by {@link com.example.secureapi.config.ApiInputConstraints} when {@code app.api.*} limits are exceeded. */
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ProblemDetail> handleIllegalArgument(IllegalArgumentException ex) {
		ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
		pd.setTitle("Invalid input");
		pd.setType(TYPE_BAD_REQUEST);
		return ResponseEntity.badRequest().body(pd);
	}

	@ExceptionHandler(ProductNotFoundException.class)
	public ResponseEntity<ProblemDetail> handleProductNotFound(ProductNotFoundException ex) {
		ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
		pd.setTitle("Not found");
		pd.setType(TYPE_NOT_FOUND);
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(pd);
	}

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ProblemDetail> handleNotFound(ResourceNotFoundException ex) {
		ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
		pd.setTitle("Not found");
		pd.setType(TYPE_NOT_FOUND);
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(pd);
	}

	@ExceptionHandler(BadCredentialsException.class)
	public ResponseEntity<ProblemDetail> handleBadCredentials(BadCredentialsException ex) {
		ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Authentication required");
		pd.setTitle("Unauthorized");
		pd.setType(TYPE_AUTH);
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(pd);
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ProblemDetail> handleAccessDenied(AccessDeniedException ex) {
		ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, "Access denied");
		pd.setTitle("Forbidden");
		pd.setType(TYPE_AUTH);
		return ResponseEntity.status(HttpStatus.FORBIDDEN).body(pd);
	}
}
