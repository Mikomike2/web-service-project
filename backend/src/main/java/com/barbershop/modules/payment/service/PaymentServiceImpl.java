package com.barbershop.modules.payment.service;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.barbershop.modules.appointment.model.entity.Appointment;
import com.barbershop.modules.appointment.model.enums.AppointmentStatus;
import com.barbershop.modules.appointment.repository.AppointmentRepository;
import com.barbershop.modules.customer.repository.CustomerRepository;
import com.barbershop.modules.owner.repository.OwnerRepository;
import com.barbershop.modules.payment.dto.request.PaymentSubmissionRequest;
import com.barbershop.modules.payment.dto.response.PaymentResponse;
import com.barbershop.modules.payment.model.entity.Payment;
import com.barbershop.modules.payment.model.enums.PaymentStatus;
import com.barbershop.modules.payment.repository.PaymentRepository;
import com.barbershop.modules.shared.exception.ResourceNotFoundException;

@Service
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final AppointmentRepository appointmentRepository;
    private final CustomerRepository customerRepository;
    private final OwnerRepository ownerRepository;

    public PaymentServiceImpl(PaymentRepository paymentRepository,
            AppointmentRepository appointmentRepository,
            CustomerRepository customerRepository,
            OwnerRepository ownerRepository) {
        this.paymentRepository = paymentRepository;
        this.appointmentRepository = appointmentRepository;
        this.customerRepository = customerRepository;
        this.ownerRepository = ownerRepository;
    }

    @Override
    public PaymentResponse submitPayment(Long customerUserId, PaymentSubmissionRequest request) {
        Appointment appointment = appointmentRepository.findById(request.getAppointmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));

        Payment payment = new Payment(appointment, appointment.getService().getPrice(),
                request.getPaymentMethod(), request.getTransactionId(), request.getScreenshotUrl());
        payment.setStatus(PaymentStatus.PENDING);

        // Update appointment status
        appointment.setStatus(AppointmentStatus.PAYMENT_SUBMITTED);
        appointmentRepository.save(appointment);

        return toResponse(paymentRepository.save(payment));
    }

    @Override
    public PaymentResponse verifyPayment(Long paymentId, Long ownerId) {
        Payment payment = getPaymentEntity(paymentId);
        payment.setStatus(PaymentStatus.VERIFIED);
        payment.setVerifiedAt(Instant.now());
        payment.setVerifiedByOwnerId(ownerId);

        // Update appointment to CONFIRMED
        Appointment appointment = payment.getAppointment();
        appointment.setStatus(AppointmentStatus.CONFIRMED);
        appointmentRepository.save(appointment);

        return toResponse(paymentRepository.save(payment));
    }

    @Override
    public PaymentResponse rejectPayment(Long paymentId, Long ownerId) {
        Payment payment = getPaymentEntity(paymentId);
        payment.setStatus(PaymentStatus.REJECTED);
        payment.setVerifiedAt(Instant.now());
        payment.setVerifiedByOwnerId(ownerId);

        // Update appointment to PAYMENT_REJECTED
        Appointment appointment = payment.getAppointment();
        appointment.setStatus(AppointmentStatus.PAYMENT_REJECTED);
        appointmentRepository.save(appointment);

        return toResponse(paymentRepository.save(payment));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getPendingPayments() {
        return paymentRepository.findByStatusOrderByCreatedAtDesc(PaymentStatus.PENDING)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private Payment getPaymentEntity(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + id));
    }

    private PaymentResponse toResponse(Payment p) {
        return new PaymentResponse(p.getId(), p.getAppointment().getId(), p.getAmount(),
                p.getPaymentMethod(), p.getTransactionId(), p.getScreenshotUrl(),
                p.getStatus(), p.getCreatedAt(), p.getVerifiedAt(), p.getVerifiedByOwnerId());
    }
}
