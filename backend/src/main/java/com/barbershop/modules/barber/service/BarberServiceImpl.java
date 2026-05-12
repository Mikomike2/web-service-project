package com.barbershop.modules.barber.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.barbershop.modules.auth.model.entity.User;
import com.barbershop.modules.auth.repository.UserRepository;
import com.barbershop.modules.barber.dto.request.BarberRequest;
import com.barbershop.modules.barber.dto.response.BarberResponse;
import com.barbershop.modules.barber.model.entity.Barber;
import com.barbershop.modules.barber.repository.BarberRepository;
import com.barbershop.modules.shared.exception.ResourceNotFoundException;

@Service
@Transactional
public class BarberServiceImpl implements BarberService {

    private final BarberRepository barberRepository;
    private final UserRepository userRepository;

    public BarberServiceImpl(BarberRepository barberRepository, UserRepository userRepository) {
        this.barberRepository = barberRepository;
        this.userRepository = userRepository;
    }

    @Override
    public BarberResponse createBarberProfile(Long userId, BarberRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        Barber barber = new Barber(user, request.getFirstName(), request.getLastName(),
                request.getPhoneNumber(), request.getSummary(), request.getSkills(),
                request.getExperienceYears());
        return toResponse(barberRepository.save(barber));
    }

    @Override
    @Transactional(readOnly = true)
    public BarberResponse getBarberProfileByUserId(Long userId) {
        return toResponse(barberRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Barber profile not found for user: " + userId)));
    }

    @Override
    public BarberResponse updateBarberProfile(Long userId, BarberRequest request) {
        Barber barber = barberRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Barber profile not found for user: " + userId));
        barber.setFirstName(request.getFirstName());
        barber.setLastName(request.getLastName());
        barber.setPhoneNumber(request.getPhoneNumber());
        barber.setSummary(request.getSummary());
        barber.setSkills(request.getSkills());
        barber.setExperienceYears(request.getExperienceYears());
        return toResponse(barberRepository.save(barber));
    }

    @Override
    public void deleteBarberProfile(Long userId) {
        Barber barber = barberRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Barber profile not found for user: " + userId));
        barberRepository.delete(barber);
    }

    @Override
    public void deleteBarberById(Long barberId) {
        barberRepository.deleteById(barberId);
    }

    @Override
    @Transactional(readOnly = true)
    public BarberResponse getBarberProfileById(Long barberId) {
        return toResponse(barberRepository.findById(barberId)
                .orElseThrow(() -> new ResourceNotFoundException("Barber not found: " + barberId)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BarberResponse> getAllBarbers() {
        return barberRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BarberResponse> getBarbersByShopId(Long shopId) {
        return barberRepository.findByShopId(shopId).stream().map(this::toResponse).collect(Collectors.toList());
    }

    private BarberResponse toResponse(Barber b) {
        return new BarberResponse(
                b.getId(), b.getFirstName(), b.getLastName(), b.getEmail(),
                b.getPhoneNumber(), b.getSummary(), b.getSkills(), b.getExperienceYears(),
                b.getUser().getId(),
                b.getShop() != null ? b.getShop().getId() : null,
                b.getShop() != null ? b.getShop().getName() : null);
    }
}
