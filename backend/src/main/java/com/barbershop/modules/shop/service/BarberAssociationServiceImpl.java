package com.barbershop.modules.shop.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.barbershop.modules.shared.exception.ResourceNotFoundException;
import com.barbershop.modules.shop.model.entity.BarberShopAssociation;
import com.barbershop.modules.shop.repository.BarberShopAssociationRepository;

import java.time.LocalDateTime;

@Service
@Transactional
public class BarberAssociationServiceImpl implements BarberAssociationService {

    private final BarberShopAssociationRepository associationRepository;

    public BarberAssociationServiceImpl(BarberShopAssociationRepository associationRepository) {
        this.associationRepository = associationRepository;
    }

    @Override
    public void terminateAssociation(Long ownerId, Long associationId) {
        BarberShopAssociation association = associationRepository.findById(associationId)
                .orElseThrow(() -> new ResourceNotFoundException("Association not found: " + associationId));
        association.setLeftAt(LocalDateTime.now());
        associationRepository.save(association);
    }
}
