package be.kdg.realestate.controller;

import be.kdg.realestate.domain.exception.RealEstateException;
import be.kdg.realestate.domain.exception.ResourceNotFoundException;
import be.kdg.realestate.webapi.dto.ErrorDto;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.sql.SQLException;
import java.util.stream.Collectors;

// Central error handling: /api/** requests get an ErrorDto as JSON, page requests get an error view.
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private boolean isApiRequest(HttpServletRequest request) {
        return request.getRequestURI().startsWith("/api/");
    }

    // Rethrow so Spring Security turns it into a login redirect or 403; the generic handler below
    // would otherwise swallow it and render a 200 error page.
    @ExceptionHandler(AccessDeniedException.class)
    public void handleAccessDenied(AccessDeniedException ex) {
        throw ex;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Object handleValidationException(MethodArgumentNotValidException ex, HttpServletRequest request) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.joining("; "));
        LOGGER.warn("Validation failed: {}", message);
        if (isApiRequest(request)) {
            ErrorDto errorDto = new ErrorDto(
                    HttpStatus.BAD_REQUEST.value(),
                    message,
                    "VALIDATION_ERROR"
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorDto);
        }
        ModelAndView mav = new ModelAndView("error/error");
        mav.addObject("errorMessage", message);
        mav.addObject("requestUrl", request.getRequestURI());
        mav.addObject("timestamp", java.time.LocalDateTime.now());
        return mav;
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public Object handleResourceNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        LOGGER.warn("Resource not found: {}", ex.getMessage());
        if (isApiRequest(request)) {
            ErrorDto errorDto = new ErrorDto(
                    HttpStatus.NOT_FOUND.value(),
                    ex.getMessage(),
                    ex.getErrorCode()
            );
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorDto);
        }
        ModelAndView mav = new ModelAndView("error/error");
        mav.setStatus(HttpStatus.NOT_FOUND);
        mav.addObject("errorMessage", ex.getMessage());
        mav.addObject("technicalDetails", ex.toString());
        mav.addObject("requestUrl", request.getRequestURI());
        mav.addObject("timestamp", java.time.LocalDateTime.now());
        return mav;
    }

    @ExceptionHandler(RealEstateException.class)
    public Object handleRealEstateException(RealEstateException ex, HttpServletRequest request) {
        LOGGER.error("RealEstateException at {}: {} (Code: {})",
                request.getRequestURI(), ex.getMessage(), ex.getErrorCode(), ex);
        if (isApiRequest(request)) {
            ErrorDto errorDto = new ErrorDto(
                    HttpStatus.BAD_REQUEST.value(),
                    ex.getMessage(),
                    ex.getErrorCode()
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorDto);
        }
        ModelAndView mav = new ModelAndView("error/error");
        mav.addObject("errorMessage", ex.getMessage());
        mav.addObject("errorCode", ex.getErrorCode());
        mav.addObject("technicalDetails", ex.toString());
        mav.addObject("requestUrl", request.getRequestURI());
        mav.addObject("timestamp", java.time.LocalDateTime.now());
        return mav;
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public Object handleNoResourceFound(NoResourceFoundException ex,
                                        HttpServletRequest request) {
        LOGGER.debug("Static resource not found: {}", request.getRequestURI());
        if (isApiRequest(request)) {
            ErrorDto errorDto = new ErrorDto(
                    HttpStatus.NOT_FOUND.value(),
                    "The requested resource was not found.",
                    "NOT_FOUND"
            );
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorDto);
        }
        ModelAndView mav = new ModelAndView();
        mav.setStatus(HttpStatus.NOT_FOUND);
        return mav;
    }

    @ExceptionHandler({
            DataAccessException.class,
            SQLException.class,
            jakarta.persistence.PersistenceException.class
    })
    public Object handleDatabaseException(Exception ex, HttpServletRequest request) {
        LOGGER.error("Database exception occurred at {}: {}",
                request.getRequestURI(), ex.getMessage(), ex);
        if (isApiRequest(request)) {
            ErrorDto errorDto = new ErrorDto(
                    HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    "A database error occurred. Please try again later.",
                    "DATABASE_ERROR"
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorDto);
        }
        ModelAndView mav = new ModelAndView("error/database-error");
        mav.addObject("errorMessage", "A database error occurred. Please try again later.");
        mav.addObject("technicalDetails", ex.getMessage());
        mav.addObject("requestUrl", request.getRequestURI());
        mav.addObject("timestamp", java.time.LocalDateTime.now());
        return mav;
    }

    @ExceptionHandler(Exception.class)
    public Object handleGenericException(Exception ex, HttpServletRequest request) {
        LOGGER.error("Unexpected exception occurred at {}: {}",
                request.getRequestURI(), ex.getMessage(), ex);
        if (isApiRequest(request)) {
            ErrorDto errorDto = new ErrorDto(
                    HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    "An unexpected error occurred.",
                    "INTERNAL_ERROR"
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorDto);
        }
        ModelAndView mav = new ModelAndView("error/error");
        mav.addObject("errorMessage", "An unexpected error occurred. Please try again.");
        mav.addObject("technicalDetails", ex.getMessage());
        mav.addObject("requestUrl", request.getRequestURI());
        mav.addObject("timestamp", java.time.LocalDateTime.now());
        return mav;
    }
}
