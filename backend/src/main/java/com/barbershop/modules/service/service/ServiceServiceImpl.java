package com.barbershop.modules.service.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.barbershop.modules.service.dto.request.ServiceRequest;
import com.barbershop.modules.service.dto.response.ServiceResponse;
import com.barbershop.modules.service.repository.ServiceRepository;
import com.barbershop.modules.shared.exception.ResourceNotFoundException;

// Note: entity class is referenced by FQN below to avoid clash with @Service annotation
@Service
@Transactional
public class ServiceServiceImpl implements ServiceService {

    private final ServiceRepository serviceRepository;

    public ServiceServiceImpl(ServiceRepository serviceRepository) {
        this.serviceRepository = serviceRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceResponse> getAllServices() {
        return serviceRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceResponse> getAllActiveServices() {
        return serviceRepository.findByActiveTrue().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public ServiceResponse createService(ServiceRequest request) {
        com.barbershop.modules.service.model.entity.Service entity =
                new com.barbershop.modules.service.model.entity.Service(
                        request.getName(), request.getDescription(),
                        request.getPrice(), request.getDurationMinutes());
        if (request.getActive() != null) entity.setActive(request.getActive());
        return toResponse(serviceRepository.save(entity));
    }

    @Override
    public ServiceResponse updateService(Long id, ServiceRequest request) {
        com.barbershop.modules.service.model.entity.Service entity = serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found: " + id));
        entity.setName(request.getName());
        entity.setDescription(request.getDescription());
        entity.setPrice(request.getPrice());
        entity.setDurationMinutes(request.getDurationMinutes());
        if (request.getActive() != null) entity.setActive(request.getActive());
        return toResponse(serviceRepository.save(entity));
    }

    @Override
    public void deleteService(Long id) {
        serviceRepository.deleteById(id);
    }

    private ServiceResponse toResponse(com.barbershop.modules.service.model.entity.Service s) {
        return new ServiceResponse(s.getId(), s.getName(), s.getDescription(),
                s.getPrice(), s.getDurationMinutes(), s.getActive());
    }
}
