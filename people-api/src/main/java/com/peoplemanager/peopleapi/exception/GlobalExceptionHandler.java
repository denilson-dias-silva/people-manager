package com.peoplemanager.peopleapi.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 🔴 Validação (@Valid)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {

        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst()
                .orElse("Validation error");

        log.warn("Validation error: {} {} -> {}",  request.getMethod(), request.getRequestURI(), message);

        return buildError(HttpStatus.BAD_REQUEST, message, request);
    }

    // 🟡 Regra de negócio
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiError handleBusiness(BusinessException ex, HttpServletRequest request) {

        log.warn("Business exception: {} {} -> {}", request.getMethod(), request.getRequestURI(), ex.getMessage());

        return buildError(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    // 🟡 Regra de negócio
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiError handleBusiness(ResourceNotFoundException ex, HttpServletRequest request) {

        log.warn("Not Found exception: {} {} -> {}", request.getMethod(), request.getRequestURI(), ex.getMessage());

        return buildError(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    // 🔴 Validação de parâmetros (query/path)
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest request) {

        String message = ex.getConstraintViolations()
                .stream()
                .map(violation -> violation.getMessage())
                .findFirst()
                .orElse("Parâmetro inválido");

        log.warn("Constraint violation: {} {} -> {}", request.getMethod(), request.getRequestURI(), message);

        return buildError(HttpStatus.BAD_REQUEST, message, request);
    }

    @ExceptionHandler(RefreshTokenException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN) // Aqui definimos o 403
    public ApiError handleRefreshToken(RefreshTokenException ex, HttpServletRequest request) {

        log.warn("Refresh Token error: {} {} -> {}", request.getMethod(), request.getRequestURI(), ex.getMessage());

        return buildError(HttpStatus.FORBIDDEN, ex.getMessage(), request);
    }

    @ExceptionHandler(ResetPasswordException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED) // Aqui definimos o 401
    public ApiError handleResetPassword(ResetPasswordException ex, HttpServletRequest request) {

        log.warn("Reset Password error: {} {} -> {}", request.getMethod(), request.getRequestURI(), ex.getMessage());

        return buildError(HttpStatus.UNAUTHORIZED, ex.getMessage(), request);
    }

    // 🔐 Erros de autenticação
    @ExceptionHandler({BadCredentialsException.class, InternalAuthenticationServiceException.class})
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ApiError handleAuthenticationError(Exception ex, HttpServletRequest request) {

        log.warn("Authentication error: {} {} -> {}", request.getMethod(), request.getRequestURI(), ex.getMessage());

        return buildError(HttpStatus.UNAUTHORIZED, "Usuário ou senha inválidos", request);
    }

    // ⚫ Genérico (última linha de defesa)
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiError handleGeneric(Exception ex, HttpServletRequest request) {

        log.error("Unexpected error: {} {}", request.getMethod(), request.getRequestURI(), ex ); // stacktrace completo);

        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error", request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Object> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", 403);
        body.put("error", "Forbidden");
        body.put("message", "Access Denied");
        body.put("path", request.getRequestURI());

        log.warn(">> Access Denied:");

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Object> handleAuth(AuthenticationException ex, HttpServletRequest request) {

        log.warn(">> Unauthorized:");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized");
    }

    // 🔧 Helper
    private ApiError buildError(HttpStatus status, String message, HttpServletRequest request) {
        return ApiError.builder()
                .timestamp(java.time.LocalDateTime.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .path(request.getRequestURI())
                .build();
    }
}