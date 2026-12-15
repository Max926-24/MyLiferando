package de.ait.myliferando.controller;

import de.ait.myliferando.dto.product.ProductRequest;
import de.ait.myliferando.dto.product.ProductResponse;
import de.ait.myliferando.service.interfaces.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

/**
 * Кабинет заведения: своё меню. Доступ только для роли CLIENT (см. SecurityConfig).
 * Публичный каталог для покупателей будет отдельно.
 */
@RestController
@RequestMapping("/products")
@Tag(name = "Меню заведения", description = "Заведение ведёт свои товары и блюда")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Моё меню, включая «нет в наличии»")
    public List<ProductResponse> findMy(Principal principal) {
        return service.findMy(principal.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Добавить товар в моё меню")
    public ProductResponse create(@Valid @RequestBody ProductRequest request, Principal principal) {
        return service.create(request, principal.getName());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Изменить свой товар (цена, наличие и т.д.)")
    public ProductResponse update(@PathVariable Long id,
                                  @Valid @RequestBody ProductRequest request,
                                  Principal principal) {
        return service.update(id, request, principal.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить свой товар")
    public void delete(@PathVariable Long id, Principal principal) {
        service.delete(id, principal.getName());
    }
}
