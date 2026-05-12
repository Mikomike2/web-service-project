package com.barbershop.modules.appointment.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.barbershop.modules.appointment.dto.request.AppointmentRequest;
import com.barbershop.modules.appointment.dto.response.AppointmentResponse;
import com.barbershop.modules.appointment.model.entity.Appointment;
import com.barbershop.modules.appointment.model.enums.AppointmentStatus;
import com.barbershop.modules.appointment.repository.AppointmentRepository;
import com.barbershop.modules.barber.model.entity.Barber;
import com.barbershop.modules.barber.repository.BarberRepository;
import com.barbershop.modules.customer.model.entity.Customer;
import com.barbershop.modules.customer.repository.CustomerRepository;
import com.barbershop.modules.service.repository.ServiceRepository;
import com.barbershop.modules.shared.exception.ResourceNotFoundException;
import com.barbershop.modules.shop.model.entity.Shop;
import com.barbershop.modules.shop.repository.ShopRepository;

@Service
@Transactional
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final CustomerRepository customerRepository;
    private final BarberRepository barberRepository;
    private final ShopRepository shopRepository;
    private final ServiceRepository serviceRepository;

    public AppointmentServiceImpl(AppointmentRepository appointmentRepository,
            CustomerRepository customerRepository, BarberRepository barberRepository,
            ShopRepository shopRepository, ServiceRepository serviceRepository) {
        this.appointmentRepository = appointmentRepository;
        this.customerRepository = customerRepository;
        this.barberRepository = barberRepository;
        this.shopRepository = shopRepository;
        this.serviceRepository = serviceRepository;
    }

    @Override
    public AppointmentResponse createAppointment(Long customerUserId, AppointmentRequest request) {
        Customer customer = customerRepository.findByUserId(customerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));
        Barber barber = barberRepository.findById(request.getBarberProfileId())
                .orElseThrow(() -> new ResourceNotFoundException("Barber not found"));
        com.barbershop.modules.service.model.entity.Service service = serviceRepository.findById(request.getServiceId())
                .orElseThrow(() -> new ResourceNotFoundException("Service not found"));
        Shop shop = request.getShopId() != null
                ? shopRepository.findById(request.getShopId())
                        .orElseThrow(() -> new ResourceNotFoundException("Shop not found"))
                : null;

        Appointment appointment = new Appointment(
                request.getDesiredTime(),
                AppointmentStatus.PENDING_PAYMENT,
                customer, barber, shop, service);
        return toResponse(appointmentRepository.save(appointment));
    }

    @Override
    public AppointmentResponse confirmAppointment(Long appointmentId, Long barberUserId) {
        Appointment appointment = getAppointmentEntity(appointmentId);
        appointment.setStatus(AppointmentStatus.CONFIRMED);
        return toResponse(appointmentRepository.save(appointment));
    }

    @Override
    public AppointmentResponse approveAppointment(Long appointmentId, Long barberUserId) {
        return confirmAppointment(appointmentId, barberUserId);
    }

    @Override
    public AppointmentResponse cancelAppointment(Long appointmentId, Long requesterUserId) {
        Appointment appointment = getAppointmentEntity(appointmentId);
        appointment.setStatus(AppointmentStatus.CANCELED);
        return toResponse(appointmentRepository.save(appointment));
    }

    @Override
    public AppointmentResponse completeAppointment(Long appointmentId, Long barberUserId) {
        Appointment appointment = getAppointmentEntity(appointmentId);
        appointment.setStatus(AppointmentStatus.COMPLETED);
        return toResponse(appointmentRepository.save(appointment));
    }

    @Override
    @Transactional(readOnly = true)
    public AppointmentResponse getAppointment(Long appointmentId, Long requesterUserId) {
        return toResponse(getAppointmentEntity(appointmentId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getAppointmentsForUser(Long userId) {
        // Try customer first, then barber
        return customerRepository.findByUserId(userId)
                .map(c -> appointmentRepository.findByCustomerProfile(c)
                        .stream().map(this::toResponse).collect(Collectors.toList()))
                .orElseGet(() -> barberRepository.findByUserId(userId)
                        .map(b -> appointmentRepository.findByBarberProfile(b)
                                .stream().map(this::toResponse).collect(Collectors.toList()))
                        .orElse(List.of()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getAppointmentsByShop(Long shopId) {
        Shop shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new ResourceNotFoundException("Shop not found"));
        return appointmentRepository.findByShopOrderByAppointmentTimeDesc(shop)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private Appointment getAppointmentEntity(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found: " + id));
    }

    private AppointmentResponse toResponse(Appointment a) {
        Shop shop = a.getShop();
        Barber barber = a.getBarberProfile();
        Customer customer = a.getCustomerProfile();
        com.barbershop.modules.service.model.entity.Service service = a.getService();
        return new AppointmentResponse(
                a.getId(),
                customer.getId(), customer.getFirstName() + " " + customer.getLastName(),
                barber.getId(), barber.getFirstName() + " " + barber.getLastName(),
                shop != null ? shop.getId() : null,
                shop != null ? shop.getName() : null,
                service.getId(), service.getName(), service.getPrice(), service.getDurationMinutes(),
                a.getAppointmentTime(), a.getStatus());
    }
}
