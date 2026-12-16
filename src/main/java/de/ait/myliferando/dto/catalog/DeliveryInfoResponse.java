package de.ait.myliferando.dto.catalog;

import java.math.BigDecimal;

// Условия доставки, которые покупатель видит до оформления заказа
public class DeliveryInfoResponse {

    private BigDecimal deliveryFee;

    public DeliveryInfoResponse() {
    }

    public DeliveryInfoResponse(BigDecimal deliveryFee) {
        this.deliveryFee = deliveryFee;
    }

    public BigDecimal getDeliveryFee() {
        return deliveryFee;
    }

    public void setDeliveryFee(BigDecimal deliveryFee) {
        this.deliveryFee = deliveryFee;
    }
}
