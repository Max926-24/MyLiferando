package de.ait.myliferando.controller;

import de.ait.myliferando.dto.client.ClientCreateRequest;
import de.ait.myliferando.dto.client.ClientResponse;
import de.ait.myliferando.dto.client.ClientUpdateRequest;
import de.ait.myliferando.dto.courier.CourierResponse;
import de.ait.myliferando.dto.courier.CourierUpdateRequest;
import de.ait.myliferando.service.interfaces.ClientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/clients")
@Tag(name = "Заведения", description = "Заведение - отправители: " +
        "управляет диспетчер, своё заведение видит каждый клиент  ")
public class ClientController {

    private final ClientService service;

    public ClientController(ClientService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать заведение")
    public ClientResponse create(@Valid @RequestBody ClientCreateRequest request) {
        return service.save(request);
    }

    @GetMapping
    @Operation(summary = "Список заведений")
    public List<ClientResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/me")
    @Operation(summary = "Моё заведение")
    public ClientResponse me(Principal principal) {
        return service.getByUsername(principal.getName());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Заведение по id")
    public ClientResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Изменить заведение")
    public ClientResponse update(@PathVariable Long id, @Valid @RequestBody ClientUpdateRequest updateRequest) {
        return service.update(id, updateRequest);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить заведение (нельзя, если есть заказы)")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
