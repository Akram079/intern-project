package com.rentbd.housing_platform.controller;

import com.rentbd.housing_platform.dto.request.CreatePaymentRequest;
import com.rentbd.housing_platform.dto.request.CreateRefundRequest;
import com.rentbd.housing_platform.dto.response.PaymentResponse;
import com.rentbd.housing_platform.dto.response.RefundResponse;
import com.rentbd.housing_platform.entity.User;
import com.rentbd.housing_platform.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<PaymentResponse> makePayment(
            @RequestBody CreatePaymentRequest request,
            @AuthenticationPrincipal User currentUser
    ) {
        return ResponseEntity.ok(paymentService.makePayment(request, currentUser));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<List<PaymentResponse>> getMyPayments(
            @AuthenticationPrincipal User currentUser
    ) {
        return ResponseEntity.ok(paymentService.getMyPayments(currentUser));
    }

    @GetMapping("/landlord")
    @PreAuthorize("hasRole('LANDLORD')")
    public ResponseEntity<List<PaymentResponse>> getLandlordPayments(
            @AuthenticationPrincipal User currentUser
    ) {
        return ResponseEntity.ok(paymentService.getLandlordPayments(currentUser));
    }

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<List<PaymentResponse>> getPaymentsForBooking(
            @PathVariable Long bookingId
    ) {
        return ResponseEntity.ok(paymentService.getPaymentsForBooking(bookingId));
    }

    @PostMapping("/refund")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<RefundResponse> requestRefund(
            @RequestBody CreateRefundRequest request,
            @AuthenticationPrincipal User currentUser
    ) {
        return ResponseEntity.ok(paymentService.requestRefund(request, currentUser));
    }

    @GetMapping("/refunds/my")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<List<RefundResponse>> getMyRefunds(
            @AuthenticationPrincipal User currentUser
    ) {
        return ResponseEntity.ok(paymentService.getMyRefunds(currentUser));
    }
}