package de.ait.myliferando.service;

import de.ait.myliferando.domain.Client;
import de.ait.myliferando.domain.Product;
import de.ait.myliferando.dto.mapping.ProductMapperImpl;
import de.ait.myliferando.exceptions.types.InvalidStatusException;
import de.ait.myliferando.repository.ClientRepository;
import de.ait.myliferando.repository.OrderItemRepository;
import de.ait.myliferando.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ProductServiceImplTest {

    private ProductRepository repository;
    private ClientRepository clientRepository;
    private OrderItemRepository orderItemRepository;
    private ProductServiceImpl service;
    private Product product;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(ProductRepository.class);
        clientRepository = Mockito.mock(ClientRepository.class);
        orderItemRepository = Mockito.mock(OrderItemRepository.class);
        service = new ProductServiceImpl(repository, new ProductMapperImpl(),
                clientRepository, orderItemRepository);

        Client own = new Client();
        own.setId(4L);
        product = new Product();
        product.setId(1L);
        product.setClient(own);
        product.setName("Маргарита");
        product.setPrice(new BigDecimal("549.00"));

        when(repository.findById(1L)).thenReturn(Optional.of(product));
        when(clientRepository.findByUserUsername("client1")).thenReturn(Optional.of(own));
    }

    @Test
    void delete_whenNeverOrdered_deletes() {
        when(orderItemRepository.existsByProductId(1L)).thenReturn(false);

        service.delete(1L, "client1");

        verify(repository).delete(product);
    }

    @Test
    void delete_whenAlreadyOrdered_throwsException() {
        when(orderItemRepository.existsByProductId(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.delete(1L, "client1"))
                .isInstanceOf(InvalidStatusException.class);
        verify(repository, never()).delete(any());
    }

    @Test
    void delete_whenAnotherClientsProduct_throwsException() {
        Client other = new Client();
        other.setId(5L);
        when(clientRepository.findByUserUsername("client2")).thenReturn(Optional.of(other));

        assertThatThrownBy(() -> service.delete(1L, "client2"))
                .isInstanceOf(AccessDeniedException.class);
        verify(repository, never()).delete(any());
    }
}
