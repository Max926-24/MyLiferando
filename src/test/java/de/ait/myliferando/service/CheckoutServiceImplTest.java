package de.ait.myliferando.service;

import de.ait.myliferando.config.DeliverySettings;
import de.ait.myliferando.domain.Client;
import de.ait.myliferando.domain.Order;
import de.ait.myliferando.domain.Product;
import de.ait.myliferando.domain.User;
import de.ait.myliferando.domain.enums.OrderStatus;
import de.ait.myliferando.domain.enums.Role;
import de.ait.myliferando.dto.mapping.OrderMapperImpl;
import de.ait.myliferando.dto.order.CheckoutItemRequest;
import de.ait.myliferando.dto.order.CheckoutRequest;
import de.ait.myliferando.dto.order.OrderResponse;
import de.ait.myliferando.exceptions.types.EntityNotFoundException;
import de.ait.myliferando.exceptions.types.InvalidRequestException;
import de.ait.myliferando.exceptions.types.InvalidStatusException;
import de.ait.myliferando.repository.ClientRepository;
import de.ait.myliferando.repository.OrderRepository;
import de.ait.myliferando.repository.ProductRepository;
import de.ait.myliferando.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class CheckoutServiceImplTest {

    private ClientRepository clientRepository;
    private ProductRepository productRepository;
    private OrderRepository orderRepository;
    private UserRepository userRepository;
    private CheckoutServiceImpl service;

    private User customer;
    private Client partner;

    @BeforeEach
    void setUp() {
        clientRepository = Mockito.mock(ClientRepository.class);
        productRepository = Mockito.mock(ProductRepository.class);
        orderRepository = Mockito.mock(OrderRepository.class);
        userRepository = Mockito.mock(UserRepository.class);
        service = new CheckoutServiceImpl(clientRepository, productRepository, orderRepository,
                userRepository, new OrderMapperImpl(), new DeliverySettings(new BigDecimal("199.00")));

        customer = new User();
        customer.setId(10L);
        customer.setUsername("customer1");
        customer.setRole(Role.CUSTOMER);
        partner = client(4L);

        when(userRepository.findByUsername("customer1")).thenReturn(Optional.of(customer));
        when(clientRepository.findInCatalogById(eq(4L), anyList())).thenReturn(Optional.of(partner));
    }

    private static Client client(Long id) {
        Client client = new Client();
        client.setId(id);
        client.setName("Cafe " + id);
        return client;
    }

    private Product product(Long id, Client owner, String price, boolean available) {
        Product product = new Product();
        product.setId(id);
        product.setClient(owner);
        product.setName("Product " + id);
        product.setPrice(new BigDecimal(price));
        product.setAvailable(available);
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        return product;
    }

    private static CheckoutItemRequest line(Long productId, int quantity) {
        CheckoutItemRequest line = new CheckoutItemRequest();
        line.setProductId(productId);
        line.setQuantity(quantity);
        return line;
    }

    private static CheckoutRequest request(CheckoutItemRequest... lines) {
        CheckoutRequest request = new CheckoutRequest();
        request.setClientId(4L);
        request.setItems(List.of(lines));
        request.setDeliveryAddress("Москва, ул. Тверская, 7");
        request.setRecipientName("Анна");
        request.setRecipientPhone("+79161234567");
        request.setComment("Домофон 12");
        return request;
    }

    @Test
    void checkout_calculatesTotalsOnServer_andCopiesPrices() {
        product(1L, partner, "549.00", true);
        product(2L, partner, "159.50", true);

        OrderResponse result = service.checkout(request(line(1L, 2), line(2L, 1)), "customer1");

        // 2 × 549.00 + 1 × 159.50 = 1257.50; + доставка 199.00 = 1456.50
        assertThat(result.getItemsTotal()).isEqualByComparingTo("1257.50");
        assertThat(result.getDeliveryFee()).isEqualByComparingTo("199.00");
        assertThat(result.getTotal()).isEqualByComparingTo("1456.50");
        assertThat(result.getStatus()).isEqualTo(OrderStatus.CREATED);
        assertThat(result.getClientId()).isEqualTo(4L);
        assertThat(result.getCustomerId()).isEqualTo(10L);
        assertThat(result.getDescription()).isEqualTo("Домофон 12");
        assertThat(result.getItems()).hasSize(2);
        assertThat(result.getItems().get(0).getProductName()).isEqualTo("Product 1");
        assertThat(result.getItems().get(0).getLineTotal()).isEqualByComparingTo("1098.00");
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void checkout_mergesSameProductInOneLine() {
        product(1L, partner, "100.00", true);

        OrderResponse result = service.checkout(request(line(1L, 2), line(1L, 3)), "customer1");

        assertThat(result.getItems()).hasSize(1);
        assertThat(result.getItems().get(0).getQuantity()).isEqualTo(5);
        assertThat(result.getItemsTotal()).isEqualByComparingTo("500.00");
    }

    @Test
    void checkout_whenProductOfAnotherPartner_throwsException() {
        product(1L, partner, "100.00", true);
        product(9L, client(5L), "100.00", true);

        assertThatThrownBy(() -> service.checkout(request(line(1L, 1), line(9L, 1)), "customer1"))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("one partner");
        verify(orderRepository, never()).save(any());
    }

    @Test
    void checkout_whenProductOutOfStock_throwsException() {
        product(1L, partner, "100.00", false);

        assertThatThrownBy(() -> service.checkout(request(line(1L, 1)), "customer1"))
                .isInstanceOf(InvalidStatusException.class);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void checkout_whenPartnerNotInCatalog_throwsException() {
        CheckoutRequest request = request(line(1L, 1));
        request.setClientId(99L);
        when(clientRepository.findInCatalogById(eq(99L), anyList())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.checkout(request, "customer1"))
                .isInstanceOf(EntityNotFoundException.class);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void checkout_whenMergedQuantityTooBig_throwsException() {
        product(1L, partner, "100.00", true);

        assertThatThrownBy(() -> service.checkout(request(line(1L, 60), line(1L, 60)), "customer1"))
                .isInstanceOf(InvalidRequestException.class);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void checkout_savesOrderWithItemsLinkedToOrder() {
        product(1L, partner, "100.00", true);

        service.checkout(request(line(1L, 1)), "customer1");

        ArgumentCaptor<Order> saved = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(saved.capture());
        assertThat(saved.getValue().getCustomer()).isSameAs(customer);
        assertThat(saved.getValue().getItems()).allSatisfy(item ->
                assertThat(item.getOrder()).isSameAs(saved.getValue()));
    }
}
