package be.kdg.realestate.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.CannotGetJdbcConnectionException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.sql.SQLException;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);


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
    public ModelAndView handleDatabaseException(Exception ex, HttpServletRequest request) {
        logger.error("Database exception occurred at {}: {}",
                request.getRequestURI(), ex.getMessage(), ex);

        ModelAndView mav = new ModelAndView("database-error");
        mav.addObject("errorMessage", "A database error occurred. Please try again later.");
        mav.addObject("technicalDetails", ex.getMessage());
        mav.addObject("requestUrl", request.getRequestURI());
        mav.addObject("timestamp", java.time.LocalDateTime.now());

        return mav;
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleGenericException(Exception ex, HttpServletRequest request) {
        logger.error("Unexpected exception occurred at {}: {}",
                request.getRequestURI(), ex.getMessage(), ex);

        ModelAndView mav = new ModelAndView("error");
        mav.addObject("errorMessage", "An unexpected error occurred. Please try again.");
        mav.addObject("technicalDetails", ex.getMessage());
        mav.addObject("requestUrl", request.getRequestURI());
        mav.addObject("timestamp", java.time.LocalDateTime.now());

        return mav;
    }
}