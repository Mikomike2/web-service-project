package com.barbershop.modules.rating.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.barbershop.modules.appointment.model.entity.Appointment;
import com.barbershop.modules.appointment.repository.AppointmentRepository;
import com.barbershop.modules.barber.model.entity.Barber;
import com.barbershop.modules.barber.repository.BarberRepository;
import com.barbershop.modules.customer.model.entity.Customer;
import com.barbershop.modules.customer.repository.CustomerRepository;
import com.barbershop.modules.rating.dto.request.RatingRequest;
import com.barbershop.modules.rating.dto.response.BarberRatingSummary;
import com.barbershop.modules.rating.dto.response.RatingResponse;
import com.barbershop.modules.rating.model.entity.Rating;
import com.barbershop.modules.rating.repository.RatingRepository;
import com.barbershop.modules.shared.exception.ResourceNotFoundException;

@Service
@Transactional
public class RatingServiceImpl implements RatingService {

    private final RatingRepository ratingRepository;
    private final CustomerRepository customerRepository;
    private final BarberRepository barberRepository;
    private final AppointmentRepository appointmentRepository;

    public RatingServiceImpl(RatingRepository ratingRepository, CustomerRepository customerRepository,
            BarberRepository barberRepository, AppointmentRepository appointmentRepository) {
        this.ratingRepository = ratingRepository;
        this.customerRepository = customerRepository;
        this.barberRepository = barberRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Override
    public RatingResponse createRating(Long customerUserId, RatingRequest request) {
        Customer customer = customerRepository.findByUserId(customerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));
        Appointment appointment = appointmentRepository.findById(request.getAppointmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
        Barber barber = appointment.getBarberProfile();

        if (ratingRepository.existsByCustomerAndAppointment(customer, appointment)) {
            throw new RuntimeException("You have already rated this appointment");
        }

        Rating rating = new Rating(request.getRatingScore(), request.getReviewText(),
                customer, barber, appointment);
        return toResponse(ratingRepository.save(rating));
    }

    @Override
    @Transactional(readOnly = true)
    public List<RatingResponse> getBarberRatings(Long barberId) {
        Barber barber = barberRepository.findById(barberId)
                .orElseThrow(() -> new ResourceNotFoundException("Barber not found: " + barberId));
        return ratingRepository.findByBarberOrderByCreatedAtDesc(barber)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public BarberRatingSummary getBarberRatingSummary(Long barberId) {
        Barber barber = barberRepository.findById(barberId)
                .orElseThrow(() -> new ResourceNotFoundException("Barber not found: " + barberId));
        List<RatingResponse> ratings = ratingRepository.findByBarberOrderByCreatedAtDesc(barber)
                .stream().map(this::toResponse).collect(Collectors.toList());
        Double avg = ratingRepository.calculateAverageRating(barber);
        return new BarberRatingSummary(barberId, avg != null ? avg : 0.0, ratings.size(), ratings);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RatingResponse> getMyRatings(Long barberUserId) {
        Barber barber = barberRepository.findByUserId(barberUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Barber profile not found"));
        return ratingRepository.findByBarberOrderByCreatedAtDesc(barber)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private RatingResponse toResponse(Rating r) {
        return new RatingResponse(r.getId(), r.getRatingScore(), r.getReviewText(), r.getCreatedAt(),
                r.getCustomer().getId(),
                r.getCustomer().getFirstName() + " " + r.getCustomer().getLastName(),
                r.getBarber().getId(), r.getAppointment().getId());
    }
}
