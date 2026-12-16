package de.ait.myliferando.service;

import de.ait.myliferando.config.DeliverySettings;
import de.ait.myliferando.domain.Client;
import de.ait.myliferando.domain.Order;
import de.ait.myliferando.domain.OrderItem;
import de.ait.myliferando.domain.Product;
import de.ait.myliferando.domain.User;
import de.ait.myliferando.domain.enums.ClientType;
import de.ait.myliferando.dto.mapping.OrderMapper;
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
import de.ait.myliferando.service.interfaces.CheckoutService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class CheckoutServiceImpl implements CheckoutService {

    static final int MAX_QUANTITY = 99;

    private final ClientRepository clientRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final OrderMapper mapper;
    private final DeliverySettings deliverySettings;

    public CheckoutServiceImpl(ClientRepository clientRepository,
                               ProductRepository productRepository,
                               OrderRepository orderRepository,
                               UserRepository userRepository,
                               OrderMapper mapper,
                               DeliverySettings deliverySettings) {
        this.clientRepository = clientRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.mapper = mapper;
        this.deliverySettings = deliverySettings;
    }

    @Override
    @Transactional
    public OrderResponse checkout(CheckoutRequest request, String username) {
        User customer = userRepository.findByUsername(username).orElseThrow(()
                -> new EntityNotFoundException("Username " + username + " not found"));

        // Заказать можно только в заведении, которое покупатель видит в каталоге
        Client partner = clientRepository
                .findInCatalogById(request.getClientId(), ClientType.hiddenFromCatalog())
                .orElseThrow(() -> new EntityNotFoundException("Partner with id "
                        + request.getClientId() + " not found in catalog"));

        // Один и тот же товар двумя строками складываем в одну строку
        Map<Long, Integer> quantities = new LinkedHashMap<>();
        for (CheckoutItemRequest line : request.getItems()) {
            quantities.merge(line.getProductId(), line.getQuantity(), Integer::sum);
        }

        Order order = new Order();
        order.setClient(partner);
        order.setCustomer(customer);
        order.setDeliveryAddress(request.getDeliveryAddress());
        order.setRecipientName(request.getRecipientName());
        order.setRecipientPhone(request.getRecipientPhone());
        order.setDescription(request.getComment());

        BigDecimal itemsTotal = BigDecimal.ZERO;
        for (Map.Entry<Long, Integer> line : quantities.entrySet()) {
            Long productId = line.getKey();
            int quantity = line.getValue();
            if (quantity > MAX_QUANTITY) {
                throw new InvalidRequestException("Product " + productId
                        + ": quantity must be at most " + MAX_QUANTITY);
            }
            Product product = productRepository.findById(productId).orElseThrow(()
                    -> new EntityNotFoundException(Product.class, productId));
            // Правило «одна корзина — одно заведение»
            if (!product.getClient().getId().equals(partner.getId())) {
                throw new InvalidRequestException("Product " + productId
                        + " does not belong to partner " + partner.getId()
                        + ": one order can contain products of one partner only");
            }
            if (!product.isAvailable()) {
                throw new InvalidStatusException("Product " + productId + " is out of stock");
            }
            // Цену и название берём из меню сейчас и сохраняем в заказе
            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setProductName(product.getName());
            item.setPrice(product.getPrice());
            item.setQuantity(quantity);
            order.addItem(item);
            itemsTotal = itemsTotal.add(item.getLineTotal());
        }

        BigDecimal deliveryFee = deliverySettings.getFee();
        order.setItemsTotal(itemsTotal);
        order.setDeliveryFee(deliveryFee);
        order.setTotal(itemsTotal.add(deliveryFee));

        orderRepository.save(order);
        return mapper.mapEntityToDto(order);
    }
}
