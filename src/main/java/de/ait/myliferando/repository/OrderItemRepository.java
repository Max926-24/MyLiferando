package de.ait.myliferando.repository;

import de.ait.myliferando.domain.OrderItem;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    // Товар уже покупали: удалять нельзя, только скрыть
    boolean existsByProductId(Long productId);
}
