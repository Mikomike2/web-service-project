package com.barbershop.modules.shop.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.barbershop.modules.owner.model.entity.Owner;
import com.barbershop.modules.owner.repository.OwnerRepository;
import com.barbershop.modules.shared.exception.ResourceNotFoundException;
import com.barbershop.modules.shop.dto.request.ShopRequest;
import com.barbershop.modules.shop.dto.response.SeatResponse;
import com.barbershop.modules.shop.dto.response.ShopResponse;
import com.barbershop.modules.shop.model.entity.Shop;
import com.barbershop.modules.shop.repository.ShopRepository;

@Service
@Transactional
public class ShopServiceImpl implements ShopService {

    private final ShopRepository shopRepository;
    private final OwnerRepository ownerRepository;

    public ShopServiceImpl(ShopRepository shopRepository, OwnerRepository ownerRepository) {
        this.shopRepository = shopRepository;
        this.ownerRepository = ownerRepository;
    }

    @Override
    public ShopResponse createShop(Long ownerId, ShopRequest request) {
        Owner owner = ownerRepository.findByUserId(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner profile not found for user: " + ownerId));
        Shop shop = new Shop(request.getName(), request.getAddress(), owner);
        return toResponse(shopRepository.save(shop));
    }

    @Override
    @Transactional(readOnly = true)
    public ShopResponse getShopById(Long shopId) {
        return toResponse(shopRepository.findById(shopId)
                .orElseThrow(() -> new ResourceNotFoundException("Shop not found: " + shopId)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShopResponse> getAllShops() {
        return shopRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public ShopResponse updateShop(Long ownerId, Long shopId, ShopRequest request) {
        Shop shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new ResourceNotFoundException("Shop not found: " + shopId));
        shop.setName(request.getName());
        shop.setAddress(request.getAddress());
        return toResponse(shopRepository.save(shop));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShopResponse> getShopsByOwner(Long ownerId) {
        Owner owner = ownerRepository.findByUserId(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner profile not found for user: " + ownerId));
        return shopRepository.findByOwner(owner).stream().map(this::toResponse).collect(Collectors.toList());
    }

    private ShopResponse toResponse(Shop s) {
        List<SeatResponse> seats = s.getSeats().stream()
                .map(seat -> new SeatResponse(seat.getId(), seat.getSeatName(),
                        seat.getAssociation() != null ? seat.getAssociation().getBarber().getId() : null,
                        seat.getAssociation() != null
                                ? seat.getAssociation().getBarber().getFirstName() + " "
                                        + seat.getAssociation().getBarber().getLastName()
                                : null))
                .collect(Collectors.toList());
        return new ShopResponse(s.getId(), s.getName(), s.getAddress(), seats);
    }
}
