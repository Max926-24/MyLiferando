package de.ait.myliferando.service.interfaces;

import de.ait.myliferando.dto.order.CheckoutRequest;
import de.ait.myliferando.dto.order.OrderResponse;

/**
 * Оформление заказа покупателем из корзины.
 */
public interface CheckoutService {

    // username — покупатель из токена
    OrderResponse checkout(CheckoutRequest request, String username);
}
