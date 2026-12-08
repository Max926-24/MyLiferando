package de.ait.myliferando.controller;


import de.ait.myliferando.dto.order.OrderCreateRequest;
import de.ait.myliferando.dto.order.OrderResponse;
import de.ait.myliferando.service.interfaces.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;


@RestController
@RequestMapping("/orders")
@Tag(name = "Заказы", description = "Оформление и жизненный цикл заказа")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Оформить заказ")
    public OrderResponse create(@Valid @RequestBody OrderCreateRequest request, Principal principal) {
        return service.create(request, principal.getName());
    }

    @GetMapping
    @Operation(summary = "Список заказов (по роли)")
    public List<OrderResponse> findAll(Principal principal) {
        return service.findAll(principal.getName());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Один заказ")
    public OrderResponse getById(@PathVariable Long id, Principal principal) {
        return service.getById(id, principal.getName());
    }

    @PatchMapping("/{orderId}/assign/{courierId}")
    @Operation(summary = "Назначить курьера")
    public OrderResponse assignCourier(@PathVariable Long orderId,
                                       @PathVariable Long courierId) {
        return service.assignCourier(orderId, courierId);
    }

    @PatchMapping("/{id}/pick-up")
    @Operation(summary = "Курьер забрал заказ")
    public OrderResponse pickUp(@PathVariable Long id, Principal principal) {
        return service.pickUp(id, principal.getName());
    }

    @PatchMapping("/{id}/deliver")
    @Operation(summary = "Курьер доставил заказ")
    public OrderResponse deliver(@PathVariable Long id, Principal principal) {
        return service.deliver(id, principal.getName());
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Отменить заказ")
    public OrderResponse cancel(@PathVariable Long id, Principal principal) {
        return service.cancel(id, principal.getName());
    }

}
