package de.ait.myliferando.controller;

import de.ait.myliferando.dto.order.CheckoutRequest;
import de.ait.myliferando.dto.order.OrderResponse;
import de.ait.myliferando.service.interfaces.CheckoutService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

/**
 * Покупатель оформляет заказ из корзины. Доступ только для роли CUSTOMER (см. SecurityConfig).
 * Свои заказы покупатель потом смотрит и отменяет через обычные GET /orders и PATCH /orders/{id}/cancel.
 */
@RestController
@RequestMapping("/orders/checkout")
@Tag(name = "Заказы", description = "Оформление и жизненный цикл заказа")
public class CheckoutController {

    private final CheckoutService service;

    public CheckoutController(CheckoutService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Покупатель: оформить заказ из корзины (сумму считает сервер)")
    public OrderResponse checkout(@Valid @RequestBody CheckoutRequest request, Principal principal) {
        return service.checkout(request, principal.getName());
    }
}
