package com.barbershop.modules.shop.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.barbershop.modules.barber.model.entity.Barber;
import com.barbershop.modules.barber.repository.BarberRepository;
import com.barbershop.modules.shared.exception.ResourceNotFoundException;
import com.barbershop.modules.shop.dto.response.ShopApplicationResponse;
import com.barbershop.modules.shop.model.entity.BarberShopAssociation;
import com.barbershop.modules.shop.model.entity.Shop;
import com.barbershop.modules.shop.model.entity.ShopApplication;
import com.barbershop.modules.shop.model.enums.ApplicationStatus;
import com.barbershop.modules.shop.repository.BarberShopAssociationRepository;
import com.barbershop.modules.shop.repository.ShopApplicationRepository;
import com.barbershop.modules.shop.repository.ShopRepository;

@Service
@Transactional
public class ShopApplicationServiceImpl implements ShopApplicationService {

    private final ShopApplicationRepository applicationRepository;
    private final ShopRepository shopRepository;
    private final BarberRepository barberRepository;
    private final BarberShopAssociationRepository associationRepository;

    public ShopApplicationServiceImpl(ShopApplicationRepository applicationRepository,
            ShopRepository shopRepository, BarberRepository barberRepository,
            BarberShopAssociationRepository associationRepository) {
        this.applicationRepository = applicationRepository;
        this.shopRepository = shopRepository;
        this.barberRepository = barberRepository;
        this.associationRepository = associationRepository;
    }

    @Override
    public ShopApplicationResponse barberApplies(Long shopId, Long barberUserId, String message) {
        Shop shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new ResourceNotFoundException("Shop not found: " + shopId));
        Barber barber = barberRepository.findByUserId(barberUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Barber profile not found"));

        ShopApplication application = new ShopApplication(shop, barber,
                ApplicationStatus.PENDING, LocalDateTime.now(), message);
        return toResponse(applicationRepository.save(application));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShopApplicationResponse> getApplications(Long shopId, Long ownerUserId) {
        Shop shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new ResourceNotFoundException("Shop not found: " + shopId));
        return applicationRepository.findByShop(shop).stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public ShopApplicationResponse approveApplication(Long shopId, Long applicationId, Long ownerUserId) {
        ShopApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + applicationId));
        application.setStatus(ApplicationStatus.APPROVED);

        // Create barber-shop association
        BarberShopAssociation association = new BarberShopAssociation(
                application.getShop(), application.getBarber(), LocalDateTime.now(), null);
        associationRepository.save(association);

        // Assign barber to shop
        Barber barber = application.getBarber();
        barber.setShop(application.getShop());
        barberRepository.save(barber);

        return toResponse(applicationRepository.save(application));
    }

    @Override
    public ShopApplicationResponse rejectApplication(Long shopId, Long applicationId, Long ownerUserId) {
        ShopApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + applicationId));
        application.setStatus(ApplicationStatus.REJECTED);
        return toResponse(applicationRepository.save(application));
    }

    private ShopApplicationResponse toResponse(ShopApplication a) {
        return new ShopApplicationResponse(a.getId(), a.getBarber().getId(), a.getShop().getId(),
                a.getStatus().name(), a.getAppliedWhen(), a.getMessage());
    }
}
