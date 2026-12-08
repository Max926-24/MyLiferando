package de.ait.myliferando.controller;


import de.ait.myliferando.dto.courier.CourierCreateRequest;
import de.ait.myliferando.dto.courier.CourierResponse;
import de.ait.myliferando.dto.courier.CourierUpdateRequest;
import de.ait.myliferando.service.interfaces.CourierService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/couriers")
@Tag(name = "Курьеры", description = "Курьеры и их смены")
public class CourierController {

    private final CourierService service;

    public CourierController(CourierService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать курьера")
    public CourierResponse create(@Valid @RequestBody CourierCreateRequest request) {
        return service.save(request);
    }

    @GetMapping
    @Operation(summary = "Список курьеров")
    public List<CourierResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/me")
    @Operation(summary = "Мой профиль курьера")
    public CourierResponse me(Principal principal) {
        return service.getByUsername(principal.getName());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Курьер по id")
    public CourierResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Изменить курьера")
    public CourierResponse update(@PathVariable Long id, @Valid @RequestBody CourierUpdateRequest updateRequest) {
        return service.update(id, updateRequest);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить курьера(нельзя, если есть заказы)")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);

    }

    @PatchMapping("/{id}/start-shift")
    @Operation(summary = "Начать смену")
    public CourierResponse startShift(@PathVariable Long id, Principal principal) {
        return service.startShift(id, principal.getName());
    }

    @PatchMapping("/{id}/end-shift")
    @Operation(summary = "Закончить смену")
    public CourierResponse endShift(@PathVariable Long id, Principal principal) {
        return service.endShift(id, principal.getName());
    }

}
