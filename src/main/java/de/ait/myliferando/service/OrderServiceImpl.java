package de.ait.myliferando.service;

import de.ait.myliferando.domain.Client;
import de.ait.myliferando.domain.Courier;
import de.ait.myliferando.domain.Order;
import de.ait.myliferando.domain.User;
import de.ait.myliferando.domain.enums.CourierStatus;
import de.ait.myliferando.domain.enums.OrderStatus;
import de.ait.myliferando.domain.enums.Role;
import de.ait.myliferando.dto.mapping.OrderMapper;
import de.ait.myliferando.dto.order.OrderCreateRequest;
import de.ait.myliferando.dto.order.OrderResponse;
import de.ait.myliferando.exceptions.types.EntityNotFoundException;
import de.ait.myliferando.exceptions.types.InvalidStatusException;
import de.ait.myliferando.repository.ClientRepository;
import de.ait.myliferando.repository.CourierRepository;
import de.ait.myliferando.repository.OrderRepository;
import de.ait.myliferando.repository.UserRepository;
import de.ait.myliferando.service.interfaces.OrderService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    private final ClientRepository clientRepository;
    private final CourierRepository courierRepository;
    private final OrderRepository orderRepository;
    private final OrderMapper mapper;
    private final UserRepository userRepository;

    public OrderServiceImpl(ClientRepository clientRepository,
                            CourierRepository courierRepository,
                            OrderRepository orderRepository,
                            OrderMapper mapper, UserRepository userRepository) {
        this.clientRepository = clientRepository;
        this.courierRepository = courierRepository;
        this.orderRepository = orderRepository;
        this.mapper = mapper;
        this.userRepository = userRepository;
    }

    @Override
    public OrderResponse create(OrderCreateRequest request, String username) {
        Client client = clientRepository.findById(request.getClientId()).orElseThrow(() ->
                new EntityNotFoundException(Client.class, request.getClientId()));

        checkIsOwnClient(client, username);
        Order entity = mapper.mapDtoToEntity(request);
        entity.setClient(client);
        orderRepository.save(entity);
        return mapper.mapEntityToDto(entity);
    }

    @Override
    public List<OrderResponse> findAll(String username) {
        User caller = userRepository.findByUsername(username).orElseThrow(()
                -> new EntityNotFoundException("Username " + username + " not found"));
        List<Order> orders;
        if (caller.getRole().equals(Role.DISPATCHER)) {
            orders = orderRepository.findAll();
        } else if (caller.getRole().equals(Role.CLIENT)) {
            orders = orderRepository.findByClientUserUsername(username);
        } else if (caller.getRole().equals(Role.COURIER)) {
            orders = orderRepository.findByCourierUserUsername(username);
        } else if (caller.getRole().equals(Role.CUSTOMER)) {
            orders = orderRepository.findByCustomerUsernameOrderByCreatedAtDesc(username);
        } else {
            // Роль без своего правила заказов не видит
            orders = List.of();
        }
        return orders
                .stream()
                .map(mapper::mapEntityToDto)
                .toList();
    }

    @Override
    public OrderResponse getById(Long orderId, String username) {
        Order order = orderRepository.findById(orderId).orElseThrow(()
                -> new EntityNotFoundException(Order.class, orderId));
        User caller = userRepository.findByUsername(username).orElseThrow(()
                -> new EntityNotFoundException("Username " + username + " not found"));
        // Запрещено по умолчанию: заказ видят только роли, перечисленные здесь.
        // Новая роль без своей ветки получит 403, а не чужой заказ.
        if (caller.getRole().equals(Role.DISPATCHER)) {
            // диспетчер видит любой заказ
        } else if (caller.getRole().equals(Role.CLIENT)) {
            checkIsOwnClient(order.getClient(), username);
        } else if (caller.getRole().equals(Role.COURIER)) {
            if (order.getCourier() == null) {
                throw new AccessDeniedException("Order " + orderId
                        + " is not assigned to you");
            }
            checkCourierOwnsOrder(order, username);
        } else if (caller.getRole().equals(Role.CUSTOMER)) {
            checkCustomerOwnsOrder(order, username);
        } else {
            throw new AccessDeniedException("Order " + orderId + " is not yours");
        }

        return mapper.mapEntityToDto(order);
    }


    @Override
    @Transactional
    public OrderResponse assignCourier(Long orderId, Long courierId) {
        Order order = orderRepository.findById(orderId).orElseThrow(()
                -> new EntityNotFoundException(Order.class, orderId));
        Courier courier = courierRepository.findById(courierId).orElseThrow(()
                -> new EntityNotFoundException(Courier.class, courierId));
        if (order.getStatus() != OrderStatus.CREATED) {
            throw new InvalidStatusException("Order: " + orderId + " cannot be assigned in status: "
                    + order.getStatus());
        }
        if (courier.getStatus() != CourierStatus.AVAILABLE) {
            throw new InvalidStatusException("Courier: " + courierId + " is not available, status: "
                    + courier.getStatus());
        }
        order.setCourier(courier);
        order.setStatus(OrderStatus.ASSIGNED);
        courier.setStatus(CourierStatus.BUSY);
        orderRepository.save(order);
        courierRepository.save(courier);
        return mapper.mapEntityToDto(order);
    }


    @Override
    @Transactional
    public OrderResponse pickUp(Long orderId, String username) {
        Order order = orderRepository.findById(orderId).orElseThrow(()
                -> new EntityNotFoundException(Order.class, orderId));
        if (order.getStatus() != OrderStatus.ASSIGNED) {
            throw new InvalidStatusException("Order: " + orderId + " cannot be picked up in status: "
                    + order.getStatus());

        }
        checkCourierOwnsOrder(order, username);
        order.setStatus(OrderStatus.PICKED_UP);
        orderRepository.save(order);
        return mapper.mapEntityToDto(order);
    }

    @Override
    @Transactional
    public OrderResponse deliver(Long orderId, String username) {
        Order order = orderRepository.findById(orderId).orElseThrow(()
                -> new EntityNotFoundException(Order.class, orderId));
        if (order.getStatus() != OrderStatus.PICKED_UP) {
            throw new InvalidStatusException("Order: " + orderId + " cannot be delivered in status: "
                    + order.getStatus());
        }
        checkCourierOwnsOrder(order, username);
        order.setStatus(OrderStatus.DELIVERED);
        order.setDeliveredAt(LocalDateTime.now());
        Courier courier = order.getCourier();
        courier.setStatus(CourierStatus.AVAILABLE);
        orderRepository.save(order);
        courierRepository.save(courier);
        return mapper.mapEntityToDto(order);
    }

    @Override
    @Transactional
    public OrderResponse cancel(Long orderId, String username) {
        Order order = orderRepository.findById(orderId).orElseThrow(()
                -> new EntityNotFoundException(Order.class, orderId));
        if (order.getStatus() == OrderStatus.DELIVERED ||
                order.getStatus() == OrderStatus.CANCELLED) {
            throw new InvalidStatusException("Order: " + orderId + " cannot be cancelled in status: "
                    + order.getStatus());
        }
        User caller = userRepository.findByUsername(username).orElseThrow(()
                -> new EntityNotFoundException("Username " + username + " not found"));
        if (caller.getRole().equals(Role.CUSTOMER)) {
            // Покупатель отменяет только свой заказ и только пока курьер не назначен
            checkCustomerOwnsOrder(order, username);
            if (order.getStatus() != OrderStatus.CREATED) {
                throw new InvalidStatusException("Order: " + orderId
                        + " can be cancelled by the customer only before a courier is assigned");
            }
        } else {
            checkIsOwnClient(order.getClient(), username);
        }

        order.setStatus(OrderStatus.CANCELLED);
        Courier courier = order.getCourier();
        if (courier != null) {
            courier.setStatus(CourierStatus.AVAILABLE);
            courierRepository.save(courier);
        }
        orderRepository.save(order);
        return mapper.mapEntityToDto(order);
    }


    private void checkCourierOwnsOrder(Order order, String username) {
        User courierUser = order.getCourier().getUser();
        if (courierUser == null || !courierUser.getUsername().equals(username)) {
            throw new AccessDeniedException(
                    "Order " + order.getId() + " is assigned to another courier");
        }
    }

    private void checkCustomerOwnsOrder(Order order, String username) {
        User customer = order.getCustomer();
        if (customer == null || !customer.getUsername().equals(username)) {
            throw new AccessDeniedException("Order " + order.getId() + " is not yours");
        }
    }

    private void checkIsOwnClient(Client client, String username) {
        User caller = userRepository.findByUsername(username).orElseThrow(()
                -> new EntityNotFoundException("Username " + username + " not found"));
        if (caller.getRole().equals(Role.CLIENT)) {
            User clientUser = client.getUser();
            if (clientUser == null || !clientUser.getUsername().equals(username)) {
                throw new AccessDeniedException("Client " + client.getId()
                        + " is not your account");
            }
        }
    }
}
