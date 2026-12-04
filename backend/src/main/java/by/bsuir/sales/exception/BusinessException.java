package by.bsuir.sales.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Нарушение бизнес-правила. По умолчанию → HTTP 400,
 * для конфликтов (дубликаты, связанные данные) → HTTP 409.
 */
@Getter
public class BusinessException extends RuntimeException {

    private final HttpStatus status;
    private final String code;
    private final String field;

    public BusinessException(String message) {
        this(HttpStatus.BAD_REQUEST, "BUSINESS_ERROR", message, null);
    }

    public BusinessException(String message, String field) {
        this(HttpStatus.BAD_REQUEST, "BUSINESS_ERROR", message, field);
    }

    public BusinessException(HttpStatus status, String code, String message, String field) {
        super(message);
        this.status = status;
        this.code = code;
        this.field = field;
    }

    public static BusinessException conflict(String message) {
        return new BusinessException(HttpStatus.CONFLICT, "CONFLICT", message, null);
    }

    public static BusinessException conflict(String message, String field) {
        return new BusinessException(HttpStatus.CONFLICT, "CONFLICT", message, field);
    }
}
