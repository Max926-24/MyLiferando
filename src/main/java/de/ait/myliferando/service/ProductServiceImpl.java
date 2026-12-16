package de.ait.myliferando.service;

import de.ait.myliferando.domain.Client;
import de.ait.myliferando.domain.Product;
import de.ait.myliferando.dto.mapping.ProductMapper;
import de.ait.myliferando.dto.product.ProductRequest;
import de.ait.myliferando.dto.product.ProductResponse;
import de.ait.myliferando.exceptions.types.EntityNotFoundException;
import de.ait.myliferando.exceptions.types.InvalidStatusException;
import de.ait.myliferando.repository.ClientRepository;
import de.ait.myliferando.repository.OrderItemRepository;
import de.ait.myliferando.repository.ProductRepository;
import de.ait.myliferando.service.interfaces.ProductService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository repository;
    private final ProductMapper mapper;
    private final ClientRepository clientRepository;
    private final OrderItemRepository orderItemRepository;

    public ProductServiceImpl(ProductRepository repository,
                              ProductMapper mapper,
                              ClientRepository clientRepository,
                              OrderItemRepository orderItemRepository) {
        this.repository = repository;
        this.mapper = mapper;
        this.clientRepository = clientRepository;
        this.orderItemRepository = orderItemRepository;
    }

    @Override
    public List<ProductResponse> findMy(String username) {
        Client client = findOwnClient(username);
        return repository.findByClientIdOrderByCategoryAscNameAsc(client.getId())
                .stream()
                .map(mapper::mapEntityToDto)
                .toList();
    }

    @Override
    public ProductResponse create(ProductRequest request, String username) {
        Client client = findOwnClient(username);
        Product product = mapper.mapDtoToEntity(request);
        product.setClient(client);
        // при создании «пусто» значит «в наличии»
        product.setAvailable(request.getAvailable() == null || request.getAvailable());
        repository.save(product);
        return mapper.mapEntityToDto(product);
    }

    @Override
    public ProductResponse update(Long id, ProductRequest request, String username) {
        Product product = findOwnProduct(id, username);
        product.setCategory(request.getCategory());
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        // при изменении «пусто» значит «не трогать»
        if (request.getAvailable() != null) {
            product.setAvailable(request.getAvailable());
        }
        repository.save(product);
        return mapper.mapEntityToDto(product);
    }

    @Override
    public void delete(Long id, String username) {
        Product product = findOwnProduct(id, username);
        // Проданный товар есть в старых заказах: удалить нельзя, можно только скрыть (available = false)
        if (orderItemRepository.existsByProductId(id)) {
            throw new InvalidStatusException("Product " + id
                    + " has already been ordered and cannot be deleted; set available = false instead");
        }
        repository.delete(product);
    }

    // Заведение того, кто вошёл. Нет заведения — значит диспетчер ещё не привязал его к пользователю.
    private Client findOwnClient(String username) {
        return clientRepository.findByUserUsername(username).orElseThrow(()
                -> new EntityNotFoundException("Client for user " + username + " not found"));
    }

    // Товар по id, но только из своего меню; чужой товар — 403
    private Product findOwnProduct(Long id, String username) {
        Product product = repository.findById(id).orElseThrow(()
                -> new EntityNotFoundException(Product.class, id));
        Client own = findOwnClient(username);
        if (!product.getClient().getId().equals(own.getId())) {
            throw new AccessDeniedException("Product " + id + " belongs to another client");
        }
        return product;
    }
}
