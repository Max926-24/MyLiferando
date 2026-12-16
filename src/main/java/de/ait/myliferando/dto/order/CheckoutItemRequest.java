package de.ait.myliferando.dto.order;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Строка корзины: только товар и количество.
 * Цену покупатель не присылает: её берёт сервер из меню, иначе цену можно было бы подделать.
 */
public class CheckoutItemRequest {

    @NotNull
    @Schema(description = "Номер товара из меню заведения", example = "1")
    private Long productId;

    @Min(1)
    @Max(99)
    @Schema(description = "Сколько штук, от 1 до 99", example = "2")
    private int quantity;

    public CheckoutItemRequest() {
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
