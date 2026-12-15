package de.ait.myliferando.repository;

import de.ait.myliferando.domain.Client;
import de.ait.myliferando.domain.enums.ClientType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {

    boolean existsByInn(String inn);

    boolean existsByEmail(String email);

    Optional<Client> findByInn(String inn);

    Optional<Client> findByUserUsername(String username);

    List<Client> findByNameContainingIgnoreCase(String name);

    Optional<Client> findByEmail(String email);

    // Каталог для покупателей: только заведения, у которых есть хоть один товар в наличии
    // (пустой магазин покупателю показывать незачем) и тип которых не скрыт
    // (hidden = ClientType.hiddenFromCatalog()). type = null — все типы.
    @Query("""
            select c from Client c
            where exists (select p from Product p where p.client = c and p.available = true)
              and c.clientType not in :hidden
              and (:type is null or c.clientType = :type)
            order by c.name
            """)
    List<Client> findForCatalog(@Param("type") ClientType type,
                                @Param("hidden") List<ClientType> hidden);

    @Query("""
            select c from Client c
            where c.id = :id
              and exists (select p from Product p where p.client = c and p.available = true)
              and c.clientType not in :hidden
            """)
    Optional<Client> findInCatalogById(@Param("id") Long id,
                                       @Param("hidden") List<ClientType> hidden);
}
