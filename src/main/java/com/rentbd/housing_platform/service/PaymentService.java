package com.rentbd.housing_platform.service;

import com.rentbd.housing_platform.dto.request.CreatePaymentRequest;
import com.rentbd.housing_platform.dto.request.CreateRefundRequest;
import com.rentbd.housing_platform.dto.response.PaymentResponse;
import com.rentbd.housing_platform.dto.response.RefundResponse;
import com.rentbd.housing_platform.entity.Booking;
import com.rentbd.housing_platform.entity.Payment;
import com.rentbd.housing_platform.entity.Refund;
import com.rentbd.housing_platform.entity.User;
import com.rentbd.housing_platform.enums.BookingStatus;
import com.rentbd.housing_platform.enums.PaymentType;
import com.rentbd.housing_platform.enums.RefundStatus;
import com.rentbd.housing_platform.repository.BookingRepository;
import com.rentbd.housing_platform.repository.ListingRepository;
import com.rentbd.housing_platform.repository.PaymentRepository;
import com.rentbd.housing_platform.repository.RefundRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final RefundRepository refundRepository;
    private final BookingRepository bookingRepository;
    private final ListingRepository listingRepository;

    private static final double MINIMUM_PAYMENT = 1000.0;

    public PaymentResponse makePayment(CreatePaymentRequest request, User tenant) {
        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (!booking.getTenant().getId().equals(tenant.getId())) {
            throw new RuntimeException("Not authorized to make payment for this booking");
        }

        if (booking.getStatus() == BookingStatus.FULLY_PAID) {
            throw new RuntimeException("This booking is already fully paid");
        }

        if (booking.getStatus() != BookingStatus.APPROVED
                && booking.getStatus() != BookingStatus.PAYMENT_DUE
                && booking.getStatus() != BookingStatus.PARTIALLY_PAID) {
            throw new RuntimeException("Booking is not in a payable state. Current status: " + booking.getStatus());
        }

        if (request.getAmount() < MINIMUM_PAYMENT) {
            throw new RuntimeException("Minimum payment amount is ৳1,000");
        }

        if (request.getPhoneNumber() == null || request.getPhoneNumber().length() != 11) {
            throw new RuntimeException("Phone number must be 11 digits");
        }

        double rent = booking.getListing().getRent();
        double alreadyPaid = paymentRepository.getTotalPaidForBooking(booking.getId());
        double remaining = rent - alreadyPaid;

        if (request.getAmount() > remaining) {
            throw new RuntimeException("Payment amount exceeds remaining due amount of ৳" + remaining);
        }

        double newTotalPaid = alreadyPaid + request.getAmount();
        double newRemaining = Math.max(0, rent - newTotalPaid);
        boolean isFullyPaid = newRemaining <= 0;

        PaymentType paymentType = isFullyPaid ? PaymentType.FULL : PaymentType.PARTIAL;

        Payment payment = Payment.builder()
                .booking(booking)
                .tenant(tenant)
                .landlord(booking.getLandlord())
                .amount(request.getAmount())
                .provider(request.getProvider())
                .phoneNumber(request.getPhoneNumber())
                .paymentType(paymentType)
                .totalPaid(newTotalPaid)
                .remainingDue(newRemaining)
                .build();

        Payment saved = paymentRepository.save(payment);

        // Update booking status based on payment
        if (isFullyPaid) {
            booking.setStatus(BookingStatus.FULLY_PAID);
            booking.getListing().setIsAvailable(false);
            listingRepository.save(booking.getListing());
        } else {
            booking.setStatus(BookingStatus.PARTIALLY_PAID);
            booking.getListing().setIsAvailable(false);
            listingRepository.save(booking.getListing());
        }
        bookingRepository.save(booking);

        return toPaymentResponse(saved);
    }

    public List<PaymentResponse> getMyPayments(User tenant) {
        return paymentRepository.findByTenantId(tenant.getId())
                .stream()
                .map(this::toPaymentResponse)
                .toList();
    }

    public List<PaymentResponse> getLandlordPayments(User landlord) {
        return paymentRepository.findByLandlordId(landlord.getId())
                .stream()
                .map(this::toPaymentResponse)
                .toList();
    }

    public List<PaymentResponse> getPaymentsForBooking(Long bookingId) {
        return paymentRepository.findByBookingId(bookingId)
                .stream()
                .map(this::toPaymentResponse)
                .toList();
    }

    public RefundResponse requestRefund(CreateRefundRequest request, User tenant) {
        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (!booking.getTenant().getId().equals(tenant.getId())) {
            throw new RuntimeException("Not authorized to request refund for this booking");
        }

        List<Payment> payments = paymentRepository.findByBookingId(booking.getId());
        if (payments.isEmpty()) {
            throw new RuntimeException("No payments found for this booking");
        }

        Payment firstPayment = payments.get(0);
        LocalDate refundDeadline = firstPayment.getCreatedAt().plusDays(7);

        if (LocalDate.now().isAfter(refundDeadline)) {
            throw new RuntimeException("Refund period has expired. Refunds are only allowed within 7 days.");
        }

        if (refundRepository.existsByBookingIdAndStatus(booking.getId(), RefundStatus.REQUESTED)) {
            throw new RuntimeException("A refund request already exists for this booking");
        }

        Payment payment = paymentRepository.findById(request.getPaymentId())
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        Refund refund = Refund.builder()
                .payment(payment)
                .booking(booking)
                .tenant(tenant)
                .reason(request.getReason())
                .amount(request.getAmount())
                .build();

        Refund saved = refundRepository.save(refund);

        // Auto approve refund
        saved.setStatus(RefundStatus.APPROVED);
        refundRepository.save(saved);

        // Restore listing availability
        booking.getListing().setIsAvailable(true);
        listingRepository.save(booking.getListing());

        // Update booking status
        booking.setStatus(BookingStatus.REFUNDED);
        bookingRepository.save(booking);

        return toRefundResponse(saved);
    }

    public List<RefundResponse> getMyRefunds(User tenant) {
        return refundRepository.findByTenantId(tenant.getId())
                .stream()
                .map(this::toRefundResponse)
                .toList();
    }

    // Mappers

    public PaymentResponse toPaymentResponse(Payment payment) {
        Booking booking = payment.getBooking();
        return PaymentResponse.builder()
                .id(payment.getId())
                .bookingId(booking.getId())
                .listingTitle(booking.getListing().getTitle())
                .listingRent(booking.getListing().getRent())
                .tenantId(payment.getTenant().getId())
                .tenantName(payment.getTenant().getName())
                .landlordId(payment.getLandlord().getId())
                .landlordName(payment.getLandlord().getName())
                .amount(payment.getAmount())
                .provider(payment.getProvider())
                .phoneNumber(payment.getPhoneNumber())
                .status(payment.getStatus())
                .paymentType(payment.getPaymentType())
                .totalPaid(payment.getTotalPaid())
                .remainingDue(payment.getRemainingDue())
                .dueDate(payment.getDueDate())
                .createdAt(payment.getCreatedAt())
                .build();
    }

    public RefundResponse toRefundResponse(Refund refund) {
        return RefundResponse.builder()
                .id(refund.getId())
                .paymentId(refund.getPayment().getId())
                .bookingId(refund.getBooking().getId())
                .listingTitle(refund.getBooking().getListing().getTitle())
                .tenantId(refund.getTenant().getId())
                .tenantName(refund.getTenant().getName())
                .reason(refund.getReason())
                .status(refund.getStatus())
                .amount(refund.getAmount())
                .createdAt(refund.getCreatedAt())
                .build();
    }
}