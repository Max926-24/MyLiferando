package de.ait.myliferando.repository;

import de.ait.myliferando.domain.Product;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // Всё меню заведения, включая «нет в наличии»: для кабинета заведения
    List<Product> findByClientIdOrderByCategoryAscNameAsc(Long clientId);

    // Только то, что есть в наличии: для каталога покупателя
    List<Product> findByClientIdAndAvailableTrueOrderByCategoryAscNameAsc(Long clientId);
}
