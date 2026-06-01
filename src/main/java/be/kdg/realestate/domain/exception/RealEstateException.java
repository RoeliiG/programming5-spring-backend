package be.kdg.realestate.domain.exception;

public class RealEstateException extends RuntimeException {

    private final String errorCode;

    public RealEstateException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}