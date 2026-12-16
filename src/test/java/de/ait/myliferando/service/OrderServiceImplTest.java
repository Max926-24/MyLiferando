package de.ait.myliferando.service;

import de.ait.myliferando.domain.Client;
import de.ait.myliferando.domain.Courier;
import de.ait.myliferando.domain.Order;
import de.ait.myliferando.domain.User;
import de.ait.myliferando.domain.enums.CourierStatus;
import de.ait.myliferando.domain.enums.OrderStatus;
import de.ait.myliferando.domain.enums.Role;
import de.ait.myliferando.dto.mapping.OrderMapperImpl;
import de.ait.myliferando.dto.order.OrderCreateRequest;
import de.ait.myliferando.dto.order.OrderResponse;
import de.ait.myliferando.exceptions.types.EntityNotFoundException;
import de.ait.myliferando.exceptions.types.InvalidStatusException;
import de.ait.myliferando.repository.ClientRepository;
import de.ait.myliferando.repository.CourierRepository;
import de.ait.myliferando.repository.OrderRepository;
import de.ait.myliferando.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderServiceImplTest {

    private ClientRepository clientRepository;
    private CourierRepository courierRepository;
    private OrderRepository orderRepository;
    private OrderServiceImpl service;
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        clientRepository = Mockito.mock(ClientRepository.class);
        courierRepository = Mockito.mock(CourierRepository.class);
        orderRepository = Mockito.mock(OrderRepository.class);
        userRepository = Mockito.mock(UserRepository.class);
        service = new OrderServiceImpl(clientRepository, courierRepository,
                orderRepository, new OrderMapperImpl(), userRepository);

    }

    @Test
    void assignCourier_whenOrderCreatedAndCourierAvailable_assigns() {

        Order order = new Order();
        order.setId(1L);

        Courier courier = new Courier();
        courier.setId(2L);
        courier.setStatus(CourierStatus.AVAILABLE);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(courierRepository.findById(2L)).thenReturn(Optional.of(courier));

        OrderResponse result = service.assignCourier(1L, 2L);
        assertThat(result.getStatus()).isEqualTo(OrderStatus.ASSIGNED);
        assertThat(result.getCourierId()).isEqualTo(2L);
        assertThat(courier.getStatus()).isEqualTo(CourierStatus.BUSY);
        verify(orderRepository).save(order);
        verify(courierRepository).save(courier);

    }

    @Test
    void assignCourier_whenOrderNotCreated_throwsException() {

        Order order = new Order();
        order.setId(1L);
        order.setStatus(OrderStatus.CANCELLED);

        Courier courier = new Courier();
        courier.setId(2L);
        courier.setStatus(CourierStatus.AVAILABLE);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(courierRepository.findById(2L)).thenReturn(Optional.of(courier));

        assertThatThrownBy(() -> service.assignCourier(1L, 2L))
                .isInstanceOf(InvalidStatusException.class);

        verify(orderRepository, never()).save(any());
        verify(courierRepository, never()).save(any());

    }

    @Test
    void assignCourier_whenCourierNotAvailable_throwsException() {

        Order order = new Order();
        order.setId(1L);

        Courier courier = new Courier();
        courier.setId(2L);
        courier.setStatus(CourierStatus.BUSY);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(courierRepository.findById(2L)).thenReturn(Optional.of(courier));

        assertThatThrownBy(() -> service.assignCourier(1L, 2L))
                .isInstanceOf(InvalidStatusException.class);

        verify(orderRepository, never()).save(any());
        verify(courierRepository, never()).save(any());

    }

    @Test
    void pickUp_whenAssigned_becomesPickedUp() {
        Order order = new Order();
        order.setId(1L);
        order.setStatus(OrderStatus.ASSIGNED);
        User user = new User();
        user.setUsername("courier1");
        Courier courier = new Courier();
        courier.setUser(user);
        order.setCourier(courier);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        OrderResponse result = service.pickUp(1L, "courier1");
        assertThat(result.getStatus()).isEqualTo(OrderStatus.PICKED_UP);
        verify(orderRepository).save(order);

    }

    @Test
    void pickUp_whenAnotherCourier_throwsException() {
        Order order = new Order();
        order.setId(1L);
        order.setStatus(OrderStatus.ASSIGNED);
        User user = new User();
        user.setUsername("courier1");
        Courier courier = new Courier();
        courier.setUser(user);
        order.setCourier(courier);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        assertThatThrownBy(() -> service.pickUp(1L, "courier2"))
                .isInstanceOf(AccessDeniedException.class);
        verify(orderRepository, never()).save(any());

    }

    @Test
    void pickUp_whenNotAssigned_throwsException() {
        Order order = new Order();
        order.setId(1L);
        order.setStatus(OrderStatus.CREATED);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        assertThatThrownBy(() -> service.pickUp(1L, "courier1"))
                .isInstanceOf(InvalidStatusException.class);
        verify(orderRepository, never()).save(any());

    }

    @Test
    void deliver_whenPickedUp_becomesDelivered() {
        String username = "courier1";
        Courier courier = new Courier();
        courier.setId(2L);
        courier.setStatus(CourierStatus.BUSY);

        Order order = new Order();
        order.setId(1L);
        order.setStatus(OrderStatus.PICKED_UP);
        order.setCourier(courier);

        User user = new User();
        user.setUsername(username);
        courier.setUser(user);


        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        OrderResponse result = service.deliver(1L, username);
        assertThat(result.getStatus()).isEqualTo(OrderStatus.DELIVERED);
        assertThat(result.getDeliveredAt()).isNotNull();
        assertThat(courier.getStatus()).isEqualTo(CourierStatus.AVAILABLE);
        verify(orderRepository).save(order);
        verify(courierRepository).save(courier);
    }

    @Test
    void deliver_whenAnotherCourier_throwsException() {
        Order order = new Order();
        order.setId(1L);
        order.setStatus(OrderStatus.PICKED_UP);
        User user = new User();
        user.setUsername("courier1");
        Courier courier = new Courier();
        courier.setUser(user);
        order.setCourier(courier);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        assertThatThrownBy(() -> service.deliver(1L, "courier2"))
                .isInstanceOf(AccessDeniedException.class);
        verify(orderRepository, never()).save(any());
        verify(courierRepository, never()).save(any());


    }

    @Test
    void deliver_whenNotPickedUp_throwsException() {
        Order order = new Order();
        order.setId(1L);
        order.setStatus(OrderStatus.ASSIGNED);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        assertThatThrownBy(() -> service.deliver(1L, "courier1"))
                .isInstanceOf(InvalidStatusException.class);

        verify(orderRepository, never()).save(any());
        verify(courierRepository, never()).save(any());

    }

    @Test
    void cancel_whenHasCourier_releasesCourier() {
        String username = "dispatcher1";
        User dispatcher = new User();
        dispatcher.setRole(Role.DISPATCHER);

        Courier courier = new Courier();
        courier.setId(2L);
        courier.setStatus(CourierStatus.BUSY);

        Order order = new Order();
        order.setId(1L);
        order.setStatus(OrderStatus.ASSIGNED);
        order.setCourier(courier);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(dispatcher));

        OrderResponse result = service.cancel(1L, username);
        assertThat(result.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(courier.getStatus()).isEqualTo(CourierStatus.AVAILABLE);

        verify(orderRepository).save(order);
        verify(courierRepository).save(courier);

    }

    @Test
    void cancel_whenNoCourier_cancelsOnlyOrder() {
        String username = "dispatcher1";
        User dispatcher = new User();
        dispatcher.setRole(Role.DISPATCHER);

        Order order = new Order();
        order.setId(1L);
        order.setStatus(OrderStatus.CREATED);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(dispatcher));

        OrderResponse result = service.cancel(1L, username);
        assertThat(result.getStatus()).isEqualTo(OrderStatus.CANCELLED);

        verify(orderRepository).save(order);
        verify(courierRepository, never()).save(any());

    }

    @Test
    void cancel_whenOwnClient_cancelsOrder() {
        String username = "client1";
        User owner = new User();
        owner.setUsername(username);
        owner.setRole(Role.CLIENT);

        Client client = new Client();
        client.setUser(owner);
        Order order = new Order();
        order.setId(1L);
        order.setStatus(OrderStatus.CREATED);
        order.setClient(client);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(owner));

        OrderResponse result = service.cancel(1L, username);
        assertThat(result.getStatus()).isEqualTo(OrderStatus.CANCELLED);

        verify(orderRepository).save(order);
        verify(courierRepository, never()).save(any());

    }

    @Test
    void cancel_whenAnotherClient_throwsException() {
        String ownerUsername = "client1";
        String callerUsername = "client2";
        User owner = new User();
        owner.setUsername(ownerUsername);
        owner.setRole(Role.CLIENT);

        Client client = new Client();
        client.setUser(owner);
        Order order = new Order();
        order.setId(1L);
        order.setStatus(OrderStatus.CREATED);
        order.setClient(client);

        User caller = new User();
        caller.setUsername(callerUsername);
        caller.setRole(Role.CLIENT);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(userRepository.findByUsername(callerUsername)).thenReturn(Optional.of(caller));

        assertThatThrownBy(() -> service.cancel(1L, callerUsername))
                .isInstanceOf(AccessDeniedException.class);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void cancel_whenDelivered_throwsException() {
        Order order = new Order();
        order.setId(1L);
        order.setStatus(OrderStatus.DELIVERED);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> service.cancel(1L, "dispatcher1"))
                .isInstanceOf(InvalidStatusException.class);
        verify(orderRepository, never()).save(any());
        verify(courierRepository, never()).save(any());
    }

    @Test
    void create_whenClientNotFound_throwsException() {
        OrderCreateRequest createRequest = new OrderCreateRequest();
        createRequest.setClientId(1L);

        when(clientRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(createRequest, "dispatcher1"))
                .isInstanceOf(EntityNotFoundException.class);

        verify(orderRepository, never()).save(any());
    }

    @Test
    void create_whenClientExists_createsOrder() {
        String username = "dispatcher1";
        String address = "MozartStr,1";
        User user = new User();
        user.setRole(Role.DISPATCHER);

        Client client = new Client();
        client.setId(1L);
        client.setName("Pizza");

        OrderCreateRequest createRequest = new OrderCreateRequest();
        createRequest.setClientId(1L);
        createRequest.setDeliveryAddress(address);
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));

        OrderResponse result = service.create(createRequest, username);

        assertThat(result.getClientId()).isEqualTo(1L);
        assertThat(result.getClientName()).isEqualTo("Pizza");
        assertThat(result.getDeliveryAddress()).isEqualTo(address);
        assertThat(result.getStatus()).isEqualTo(OrderStatus.CREATED);

        verify(orderRepository).save(any());

    }

    @Test
    void create_whenAnotherClient_throwsException() {
        String ownerUsername = "client1";
        String callerUsername = "client2";
        User owner = new User();
        owner.setUsername(ownerUsername);
        owner.setRole(Role.CLIENT);

        Client client = new Client();
        client.setUser(owner);
        client.setId(1L);
        OrderCreateRequest createRequest = new OrderCreateRequest();
        createRequest.setClientId(1L);


        User caller = new User();
        caller.setUsername(callerUsername);
        caller.setRole(Role.CLIENT);

        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(userRepository.findByUsername(callerUsername)).thenReturn(Optional.of(caller));

        assertThatThrownBy(() -> service.create(createRequest, callerUsername))
                .isInstanceOf(AccessDeniedException.class);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void findAll_whenDispatcher_returnsAllOrders() {
        String username = "dispatcher1";
        User dispatcher = new User();
        dispatcher.setRole(Role.DISPATCHER);
        Order order = new Order();
        order.setId(1L);

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(dispatcher));
        when(orderRepository.findAll()).thenReturn(List.of(order));

        List<OrderResponse> result = service.findAll(username);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(1L);

    }

    @Test
    void findAll_whenClient_returnsOwnOrders() {
        String username = "client1";
        User caller = new User();
        caller.setRole(Role.CLIENT);
        Order order = new Order();
        order.setId(1L);
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(caller));
        when(orderRepository.findByClientUserUsername(username)).thenReturn(List.of(order));

        List<OrderResponse> result = service.findAll(username);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(1L);

    }

    @Test
    void findAll_whenCourier_returnsAssignedOrders() {
        String username = "courier1";
        User caller = new User();
        caller.setRole(Role.COURIER);
        Order order = new Order();
        order.setId(1L);
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(caller));
        when(orderRepository.findByCourierUserUsername(username)).thenReturn(List.of(order));

        List<OrderResponse> result = service.findAll(username);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(1L);
    }

    @Test
    void getById_whenOrderNotFound_throwsException() {
        String username = "client1";
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getById(1L, username))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void getById_whenDispatcher_returnsOrder() {
        String username = "dispatcher1";
        User dispatcher = new User();
        dispatcher.setRole(Role.DISPATCHER);
        Order order = new Order();
        order.setId(1L);

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(dispatcher));
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        OrderResponse result = service.getById(1L, username);
        assertThat(result.getId()).isEqualTo(1L);

    }

    @Test
    void getById_whenOwnClient_returnOrder() {
        String username = "client1";
        User owner = new User();
        owner.setUsername(username);
        owner.setRole(Role.CLIENT);
        Client client = new Client();
        client.setUser(owner);
        Order order = new Order();
        order.setId(1L);
        order.setClient(client);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(owner));

        OrderResponse result = service.getById(1L, username);
        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    void getById_whenAnotherClient_throwsException() {
        String ownerUserName = "client1";
        String callerUsername = "client2";
        User owner = new User();
        owner.setUsername(ownerUserName);
        owner.setRole(Role.CLIENT);
        Client client = new Client();
        client.setUser(owner);
        Order order = new Order();
        order.setClient(client);
        User caller = new User();
        caller.setUsername(callerUsername);
        caller.setRole(Role.CLIENT);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(userRepository.findByUsername(callerUsername)).thenReturn(Optional.of(caller));
        assertThatThrownBy(() -> service.getById(1L, callerUsername))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void getById_whenAssignedCourier_returnOrder() {
        String username = "courier1";
        User courierUser = new User();
        courierUser.setUsername(username);
        courierUser.setRole(Role.COURIER);
        Courier courier = new Courier();
        courier.setUser(courierUser);
        Order order = new Order();
        order.setId(1L);
        order.setCourier(courier);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(courierUser));

        OrderResponse result = service.getById(1L, username);
        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    void getById_whenOrderHasNoCourier_throwsException() {
        String username = "courier1";
        User caller = new User();
        caller.setUsername(username);
        caller.setRole(Role.COURIER);
        Order order = new Order();
        order.setId(1L);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(caller));

        assertThatThrownBy(() -> service.getById(1L, username))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void getById_whenAnotherCourier_throwsException() {
        String ownerUsername = "courier1";
        String callerUsername = "courier2";
        User owner = new User();
        owner.setUsername(ownerUsername);
        owner.setRole(Role.COURIER);
        Courier courier = new Courier();
        courier.setUser(owner);
        Order order = new Order();
        order.setId(1L);
        order.setCourier(courier);
        User caller = new User();
        caller.setUsername(callerUsername);
        caller.setRole(Role.COURIER);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(userRepository.findByUsername(callerUsername)).thenReturn(Optional.of(caller));

        assertThatThrownBy(() -> service.getById(1L, callerUsername))
                .isInstanceOf(AccessDeniedException.class);

    }

    @Test
    void findAll_whenCustomer_returnsOwnOrders() {
        String username = "customer1";
        User caller = new User();
        caller.setRole(Role.CUSTOMER);
        Order order = new Order();
        order.setId(7L);
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(caller));
        when(orderRepository.findByCustomerUsernameOrderByCreatedAtDesc(username))
                .thenReturn(List.of(order));

        List<OrderResponse> result = service.findAll(username);
        assertThat(result).extracting(OrderResponse::getId).containsExactly(7L);
        verify(orderRepository, never()).findAll();
    }

    @Test
    void getById_whenCustomerIsNotOwner_throwsException() {
        String username = "customer1";
        User caller = new User();
        caller.setUsername(username);
        caller.setRole(Role.CUSTOMER);
        Order order = new Order();
        order.setId(1L);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(caller));

        assertThatThrownBy(() -> service.getById(1L, username))
                .isInstanceOf(AccessDeniedException.class);
    }

    private User customer(String username) {
        User user = new User();
        user.setUsername(username);
        user.setRole(Role.CUSTOMER);
        return user;
    }

    private Order customerOrder(User owner, OrderStatus status) {
        Order order = new Order();
        order.setId(1L);
        order.setCustomer(owner);
        order.setStatus(status);
        return order;
    }

    @Test
    void getById_whenOwnCustomer_returnsOrder() {
        User owner = customer("customer1");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(customerOrder(owner, OrderStatus.CREATED)));
        when(userRepository.findByUsername("customer1")).thenReturn(Optional.of(owner));

        assertThat(service.getById(1L, "customer1").getId()).isEqualTo(1L);
    }

    @Test
    void cancel_whenOwnCustomerAndCreated_cancels() {
        User owner = customer("customer1");
        Order order = customerOrder(owner, OrderStatus.CREATED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(userRepository.findByUsername("customer1")).thenReturn(Optional.of(owner));

        OrderResponse result = service.cancel(1L, "customer1");
        assertThat(result.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        verify(orderRepository).save(order);
    }

    @Test
    void cancel_whenCustomerAndCourierAssigned_throwsException() {
        User owner = customer("customer1");
        Order order = customerOrder(owner, OrderStatus.ASSIGNED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(userRepository.findByUsername("customer1")).thenReturn(Optional.of(owner));

        assertThatThrownBy(() -> service.cancel(1L, "customer1"))
                .isInstanceOf(InvalidStatusException.class);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void cancel_whenAnotherCustomer_throwsException() {
        Order order = customerOrder(customer("customer1"), OrderStatus.CREATED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(userRepository.findByUsername("customer2")).thenReturn(Optional.of(customer("customer2")));

        assertThatThrownBy(() -> service.cancel(1L, "customer2"))
                .isInstanceOf(AccessDeniedException.class);
        verify(orderRepository, never()).save(any());
    }

}
