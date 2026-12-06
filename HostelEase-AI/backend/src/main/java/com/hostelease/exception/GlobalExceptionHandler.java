package com.hostelease.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private ResponseEntity<Map<String, Object>> body(HttpStatus s, String msg, Object errors) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("status", s.value());
        m.put("message", msg);
        if (errors != null) m.put("errors", errors);
        m.put("timestamp", Instant.now().toString());
        return ResponseEntity.status(s).body(m);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Map<String, Object>> validation(MethodArgumentNotValidException e) {
        Map<String, String> errs = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(f -> errs.putIfAbsent(f.getField(), f.getDefaultMessage()));
        return body(HttpStatus.BAD_REQUEST, "Validation failed", errs);
    }
    @ExceptionHandler(NotFoundException.class)
    ResponseEntity<Map<String, Object>> nf(NotFoundException e) { return body(HttpStatus.NOT_FOUND, e.getMessage(), null); }
    @ExceptionHandler({BadRequestException.class, IllegalArgumentException.class})
    ResponseEntity<Map<String, Object>> bad(RuntimeException e) { return body(HttpStatus.BAD_REQUEST, e.getMessage(), null); }
    @ExceptionHandler(BadCredentialsException.class)
    ResponseEntity<Map<String, Object>> creds(BadCredentialsException e) { return body(HttpStatus.UNAUTHORIZED, "Invalid email or password", null); }
    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<Map<String, Object>> denied(AccessDeniedException e) { return body(HttpStatus.FORBIDDEN, "You do not have permission to perform this action", null); }
    @ExceptionHandler(Exception.class)
    ResponseEntity<Map<String, Object>> other(Exception e) {
        log.error("Unhandled error: {}", e.getClass().getSimpleName(), e);
        return body(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected server error", null);
    }
}
