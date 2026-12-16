package de.ait.myliferando.dto.order;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

/**
 * Оформление заказа покупателем: корзина из одного заведения и куда везти.
 * Одно заведение на заказ получается само собой: в запросе одно поле clientId.
 */
public class CheckoutRequest {

    @NotNull
    @Schema(description = "Заведение из каталога", example = "4")
    private Long clientId;

    @NotEmpty
    @Size(max = 50)
    @Valid
    @Schema(description = "Корзина: товары этого заведения, от 1 до 50 строк")
    private List<CheckoutItemRequest> items = new ArrayList<>();

    @NotBlank
    @Size(max = 255)
    @Schema(description = "Адрес доставки", example = "Москва, ул. Тверская, 7, кв. 12")
    private String deliveryAddress;

    @NotBlank
    @Size(max = 255)
    @Schema(description = "Кому отдать", example = "Анна")
    private String recipientName;

    @NotBlank
    @Size(max = 20)
    @Schema(description = "Телефон получателя", example = "+79161234567")
    private String recipientPhone;

    @Size(max = 255)
    @Schema(description = "Комментарий к заказу, необязательно", example = "Домофон 12, без лука")
    private String comment;

    public CheckoutRequest() {
    }

    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public List<CheckoutItemRequest> getItems() {
        return items;
    }

    public void setItems(List<CheckoutItemRequest> items) {
        this.items = items;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public String getRecipientName() {
        return recipientName;
    }

    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }

    public String getRecipientPhone() {
        return recipientPhone;
    }

    public void setRecipientPhone(String recipientPhone) {
        this.recipientPhone = recipientPhone;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
