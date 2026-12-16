package de.ait.myliferando.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Настройки доставки из application.yml (раздел delivery).
 * Одно место, откуда их берут и оформление заказа, и каталог.
 */
@Component
public class DeliverySettings {

    private final BigDecimal fee;

    public DeliverySettings(@Value("${delivery.fee}") BigDecimal fee) {
        // всегда два знака после запятой: 199 -> 199.00
        this.fee = fee.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getFee() {
        return fee;
    }
}
