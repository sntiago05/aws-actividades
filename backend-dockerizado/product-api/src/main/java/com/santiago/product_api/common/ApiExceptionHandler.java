package com.santiago.product_api.common;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
class ApiExceptionHandler extends ResponseEntityExceptionHandler {
    @ExceptionHandler({BadCredentialsException.class, AccountStatusException.class})
    ProblemDetail handleBadCredentials() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail handleConflict(DataIntegrityViolationException exception) {
        String constraintName = exception.getCause() instanceof ConstraintViolationException constraint
                ? constraint.getConstraintName() : null;
        String detail = switch (constraintName) {
            case "uk_products_sku" -> "El SKU ya existe.";
            case "users_username_key" -> "El nombre de usuario ya existe.";
            case "users_email_key" -> "El correo ya existe.";
            case null, default -> "Los datos entran en conflicto con una restricción de integridad.";
        };
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, detail);
    }

    @ExceptionHandler(DataAccessException.class)
    ProblemDetail handleDatabaseError() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo completar la consulta.");
    }
}
