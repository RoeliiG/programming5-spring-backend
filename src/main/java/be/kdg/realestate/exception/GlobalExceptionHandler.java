package be.kdg.realestate.exception;

import be.kdg.realestate.presentation.dto.ErrorDto;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.CannotGetJdbcConnectionException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.sql.SQLException;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private boolean isApiRequest(HttpServletRequest request) {
        return request.getRequestURI().startsWith("/api/");
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public Object handleResourceNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        logger.warn("Resource not found: {}", ex.getMessage());
        if (isApiRequest(request)) {
            ErrorDto errorDto = new ErrorDto(
                    HttpStatus.NOT_FOUND.value(),
                    ex.getMessage(),
                    ex.getErrorCode()
            );
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorDto);
        }
        ModelAndView mav = new ModelAndView("error");
        mav.setStatus(HttpStatus.NOT_FOUND);
        mav.addObject("errorMessage", ex.getMessage());
        mav.addObject("technicalDetails", ex.toString());
        mav.addObject("requestUrl", request.getRequestURI());
        mav.addObject("timestamp", java.time.LocalDateTime.now());
        return mav;
    }

    @ExceptionHandler(RealEstateException.class)
    public Object handleRealEstateException(RealEstateException ex, HttpServletRequest request) {
        logger.error("RealEstateException at {}: {} (Code: {})",
                request.getRequestURI(), ex.getMessage(), ex.getErrorCode(), ex);
        if (isApiRequest(request)) {
            ErrorDto errorDto = new ErrorDto(
                    HttpStatus.BAD_REQUEST.value(),
                    ex.getMessage(),
                    ex.getErrorCode()
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorDto);
        }
        ModelAndView mav = new ModelAndView("error");
        mav.addObject("errorMessage", ex.getMessage());
        mav.addObject("errorCode", ex.getErrorCode());
        mav.addObject("technicalDetails", ex.toString());
        mav.addObject("requestUrl", request.getRequestURI());
        mav.addObject("timestamp", java.time.LocalDateTime.now());
        return mav;
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ModelAndView handleNoResourceFound(NoResourceFoundException ex,
                                              HttpServletRequest request) {
        logger.debug("Static resource not found: {}", request.getRequestURI());
        ModelAndView mav = new ModelAndView();
        mav.setStatus(HttpStatus.NOT_FOUND);
        return mav;
    }

    @ExceptionHandler({
            DataAccessException.class,
            SQLException.class,
            CannotGetJdbcConnectionException.class,
            DataIntegrityViolationException.class,
            jakarta.persistence.PersistenceException.class
    })
    public Object handleDatabaseException(Exception ex, HttpServletRequest request) {
        logger.error("Database exception occurred at {}: {}",
                request.getRequestURI(), ex.getMessage(), ex);
        if (isApiRequest(request)) {
            ErrorDto errorDto = new ErrorDto(
                    HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    "A database error occurred. Please try again later.",
                    "DATABASE_ERROR"
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorDto);
        }
        ModelAndView mav = new ModelAndView("database-error");
        mav.addObject("errorMessage", "A database error occurred. Please try again later.");
        mav.addObject("technicalDetails", ex.getMessage());
        mav.addObject("requestUrl", request.getRequestURI());
        mav.addObject("timestamp", java.time.LocalDateTime.now());
        return mav;
    }

    @ExceptionHandler(Exception.class)
    public Object handleGenericException(Exception ex, HttpServletRequest request) {
        logger.error("Unexpected exception occurred at {}: {}",
                request.getRequestURI(), ex.getMessage(), ex);
        if (isApiRequest(request)) {
            ErrorDto errorDto = new ErrorDto(
                    HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    "An unexpected error occurred.",
                    "INTERNAL_ERROR"
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorDto);
        }
        ModelAndView mav = new ModelAndView("error");
        mav.addObject("errorMessage", "An unexpected error occurred. Please try again.");
        mav.addObject("technicalDetails", ex.getMessage());
        mav.addObject("requestUrl", request.getRequestURI());
        mav.addObject("timestamp", java.time.LocalDateTime.now());
        return mav;
    }
}
