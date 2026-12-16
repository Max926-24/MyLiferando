package de.ait.myliferando.exceptions.types;

/**
 * Запрос составлен неправильно по смыслу, хотя поля по отдельности верные.
 * Например, в корзине товар другого заведения. Ответ 400.
 */
public class InvalidRequestException extends RuntimeException {
    public InvalidRequestException(String message) {
        super(message);
    }
}
