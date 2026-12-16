package de.ait.myliferando.service;

import de.ait.myliferando.config.DeliverySettings;
import de.ait.myliferando.domain.Client;
import de.ait.myliferando.domain.enums.ClientType;
import de.ait.myliferando.dto.catalog.CatalogPartnerResponse;
import de.ait.myliferando.dto.mapping.ClientMapper;
import de.ait.myliferando.dto.mapping.ProductMapper;
import de.ait.myliferando.dto.product.ProductResponse;
import de.ait.myliferando.exceptions.types.EntityNotFoundException;
import de.ait.myliferando.repository.ClientRepository;
import de.ait.myliferando.repository.ProductRepository;
import de.ait.myliferando.service.interfaces.CatalogService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CatalogServiceImpl implements CatalogService {

    private final ClientRepository clientRepository;
    private final ProductRepository productRepository;
    private final ClientMapper clientMapper;
    private final ProductMapper productMapper;
    private final DeliverySettings deliverySettings;

    public CatalogServiceImpl(ClientRepository clientRepository,
                              ProductRepository productRepository,
                              ClientMapper clientMapper,
                              ProductMapper productMapper,
                              DeliverySettings deliverySettings) {
        this.clientRepository = clientRepository;
        this.productRepository = productRepository;
        this.clientMapper = clientMapper;
        this.productMapper = productMapper;
        this.deliverySettings = deliverySettings;
    }

    @Override
    public BigDecimal getDeliveryFee() {
        return deliverySettings.getFee();
    }

    @Override
    public List<CatalogPartnerResponse> findPartners(ClientType type) {
        return clientRepository.findForCatalog(type, ClientType.hiddenFromCatalog())
                .stream()
                .map(clientMapper::mapEntityToCatalogDto)
                .toList();
    }

    @Override
    public CatalogPartnerResponse getPartner(Long id) {
        return clientMapper.mapEntityToCatalogDto(findPartnerInCatalog(id));
    }

    @Override
    public List<ProductResponse> findMenu(Long partnerId) {
        Client partner = findPartnerInCatalog(partnerId);
        return productRepository.findByClientIdAndAvailableTrueOrderByCategoryAscNameAsc(partner.getId())
                .stream()
                .map(productMapper::mapEntityToDto)
                .toList();
    }

    // Заведения нет, у него нечего купить или его тип скрыт — для покупателя его нет в каталоге: 404
    private Client findPartnerInCatalog(Long id) {
        return clientRepository.findInCatalogById(id, ClientType.hiddenFromCatalog()).orElseThrow(()
                -> new EntityNotFoundException("Partner with id " + id + " not found in catalog"));
    }
}
