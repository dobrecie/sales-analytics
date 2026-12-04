package by.bsuir.sales.dto;

/**
 * Единый формат ошибки API.
 *
 * @param code    машинный код ошибки (VALIDATION_ERROR, NOT_FOUND, ...)
 * @param message человекочитаемое сообщение на русском языке
 * @param field   поле запроса, к которому относится ошибка (может быть null)
 */
public record ApiError(String code, String message, String field) {

    public static ApiError of(String code, String message) {
        return new ApiError(code, message, null);
    }
}
