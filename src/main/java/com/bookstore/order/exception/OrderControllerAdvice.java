package com.bookstore.order.exception;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.bookstore.order.response.OrderResponse;
import com.bookstore.order.service.OrderService;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.validation.FieldError;

@RestControllerAdvice
public class OrderControllerAdvice {

    private final OrderService orderService;

    public OrderControllerAdvice(OrderService orderService) {
        this.orderService = orderService;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidationException(MethodArgumentNotValidException exception) {
        Map<String, List<String>> errors = exception.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.groupingBy(
                        FieldError::getField,
                        LinkedHashMap::new,
                        Collectors.mapping(FieldError::getDefaultMessage, 
                            Collectors.toList())));

        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST,
             "Request validation failed");
        problem.setProperty("errors", errors);
        return ResponseEntity.badRequest().body(problem);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> handleUnreadableMessage(HttpMessageNotReadableException exception) {
        return ResponseEntity.badRequest()
                .body(problem(HttpStatus.BAD_REQUEST, "Request body is missing or contains invalid JSON"));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> handleDataIntegrityViolation(
            DataIntegrityViolationException ex,
            HttpServletRequest request
    ) {
        // Check if the violation was specifically our idempotency unique constraint
        if (isIdempotencyConstraintViolation(ex)) {
            String idempotencyKey = request.getHeader("Idempotency-Key");
            if (idempotencyKey != null && !idempotencyKey.isBlank()) {
                OrderResponse existingOrder = orderService.getOrderByIdempotencyKey(idempotencyKey);
                return ResponseEntity.status(HttpStatus.OK).body(existingOrder);
            }
        }

        // Otherwise, it's another DB constraint violation (e.g., duplicate payment_intent_id)
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                "Request conflicts with an existing resource."
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(problem);
    }


    private boolean isIdempotencyConstraintViolation(DataIntegrityViolationException ex) {
        Throwable cause = ex.getCause();
        if (cause instanceof ConstraintViolationException cve) {
            return "uq_orders_idempotency_key".equalsIgnoreCase(cve.getConstraintName());
        }
        return ex.getMessage() != null && ex.getMessage().contains("uq_orders_idempotency_key");
    }

    private ProblemDetail problem(HttpStatus status, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(status.getReasonPhrase());
        return problem;
    }


}
