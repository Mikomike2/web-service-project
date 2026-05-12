package com.barbershop.modules.shop.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.barbershop.modules.shared.exception.ResourceNotFoundException;
import com.barbershop.modules.shop.dto.request.AssignBarberRequest;
import com.barbershop.modules.shop.dto.request.SeatRequest;
import com.barbershop.modules.shop.dto.response.SeatResponse;
import com.barbershop.modules.shop.model.entity.BarberShopAssociation;
import com.barbershop.modules.shop.model.entity.Seat;
import com.barbershop.modules.shop.model.entity.Shop;
import com.barbershop.modules.shop.repository.BarberShopAssociationRepository;
import com.barbershop.modules.shop.repository.SeatRepository;
import com.barbershop.modules.shop.repository.ShopRepository;

@Service
@Transactional
public class SeatServiceImpl implements SeatService {

    private final SeatRepository seatRepository;
    private final ShopRepository shopRepository;
    private final BarberShopAssociationRepository associationRepository;

    public SeatServiceImpl(SeatRepository seatRepository, ShopRepository shopRepository,
            BarberShopAssociationRepository associationRepository) {
        this.seatRepository = seatRepository;
        this.shopRepository = shopRepository;
        this.associationRepository = associationRepository;
    }

    @Override
    public SeatResponse createSeat(Long shopId, SeatRequest request) {
        Shop shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new ResourceNotFoundException("Shop not found: " + shopId));
        Seat seat = new Seat(request.getSeatName(), shop);
        return toResponse(seatRepository.save(seat));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SeatResponse> getSeatsByShop(Long shopId) {
        return seatRepository.findAllByShopId(shopId).stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public SeatResponse getSeatById(Long shopId, Long seatId) {
        return toResponse(getSeatEntity(seatId));
    }

    @Override
    public SeatResponse removeSeatById(Long shopId, Long seatId) {
        Seat seat = getSeatEntity(seatId);
        SeatResponse response = toResponse(seat);
        seatRepository.delete(seat);
        return response;
    }

    @Override
    public SeatResponse updateSeatById(Long shopId, Long seatId, SeatRequest request) {
        Seat seat = getSeatEntity(seatId);
        seat.setSeatName(request.getSeatName());
        return toResponse(seatRepository.save(seat));
    }

    @Override
    public SeatResponse assignSeatToBarber(Long shopId, Long seatId, AssignBarberRequest request) {
        Seat seat = getSeatEntity(seatId);
        BarberShopAssociation association = associationRepository.findById(request.getAssociationId())
                .orElseThrow(() -> new ResourceNotFoundException("Association not found: " + request.getAssociationId()));
        seat.setAssociation(association);
        return toResponse(seatRepository.save(seat));
    }

    private Seat getSeatEntity(Long seatId) {
        return seatRepository.findById(seatId)
                .orElseThrow(() -> new ResourceNotFoundException("Seat not found: " + seatId));
    }

    private SeatResponse toResponse(Seat s) {
        BarberShopAssociation assoc = s.getAssociation();
        return new SeatResponse(s.getId(), s.getSeatName(),
                assoc != null ? assoc.getBarber().getId() : null,
                assoc != null ? assoc.getBarber().getFirstName() + " " + assoc.getBarber().getLastName() : null);
    }
}
