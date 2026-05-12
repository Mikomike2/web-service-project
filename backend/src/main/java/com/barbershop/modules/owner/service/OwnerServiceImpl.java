package com.barbershop.modules.owner.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.barbershop.modules.auth.model.entity.User;
import com.barbershop.modules.auth.repository.UserRepository;
import com.barbershop.modules.owner.dto.request.OwnerRequest;
import com.barbershop.modules.owner.dto.response.OwnerResponse;
import com.barbershop.modules.owner.model.entity.Owner;
import com.barbershop.modules.owner.repository.OwnerRepository;
import com.barbershop.modules.shared.exception.ResourceNotFoundException;

@Service
@Transactional
public class OwnerServiceImpl implements OwnerService {

    private final OwnerRepository ownerRepository;
    private final UserRepository userRepository;

    public OwnerServiceImpl(OwnerRepository ownerRepository, UserRepository userRepository) {
        this.ownerRepository = ownerRepository;
        this.userRepository = userRepository;
    }

    @Override
    public OwnerResponse createOwnerProfile(Long userId, OwnerRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        Owner owner = new Owner(user, request.getFirstName(), request.getLastName(), request.getPhoneNumber());
        return toResponse(ownerRepository.save(owner));
    }

    @Override
    @Transactional(readOnly = true)
    public OwnerResponse getOwnerProfileByUserId(Long userId) {
        return toResponse(ownerRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner profile not found for user: " + userId)));
    }

    @Override
    public OwnerResponse updateOwnerProfile(Long userId, OwnerRequest request) {
        Owner owner = ownerRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner profile not found for user: " + userId));
        owner.setFirstName(request.getFirstName());
        owner.setLastName(request.getLastName());
        owner.setPhoneNumber(request.getPhoneNumber());
        return toResponse(ownerRepository.save(owner));
    }

    @Override
    public void deleteOwnerProfile(Long userId) {
        Owner owner = ownerRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner profile not found for user: " + userId));
        ownerRepository.delete(owner);
    }

    private OwnerResponse toResponse(Owner o) {
        return new OwnerResponse(o.getId(), o.getFirstName(), o.getLastName(),
                o.getEmail(), o.getPhoneNumber(), o.getUser().getId());
    }
}
