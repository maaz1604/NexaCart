package com.maaz.ecommerce.controller;

import com.maaz.ecommerce.service.PaymentService;
import com.maaz.ecommerce.service.EmailService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import com.maaz.ecommerce.dto.OrderDTO;
import com.maaz.ecommerce.service.OrderService;

import java.util.Map;
import java.io.UnsupportedEncodingException;
import jakarta.mail.MessagingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;

@RestController
@RequestMapping("/payments")
@CrossOrigin("*")
public class PaymentController {
    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);

    private final PaymentService paymentService;
    private final OrderService orderService;
    private final EmailService emailService;

    public PaymentController(
            PaymentService paymentService,
            OrderService orderService,
            EmailService emailService) {
        this.paymentService = paymentService;
        this.orderService = orderService;
        this.emailService = emailService;
    }

    @PostMapping("/create-order")
    public Map<String, Object> createOrder() throws Exception {

        String email =
                SecurityContextHolder.getContext()
                        .getAuthentication()
                        .getName();

        return paymentService.createOrder(email);
    }

    @PostMapping("/verify")
    public OrderDTO verifyPayment(
            @RequestParam String razorpayOrderId,
            @RequestParam String razorpayPaymentId,
            @RequestParam String razorpaySignature) throws Exception {

        boolean verified = paymentService.verifyPayment(
                razorpayOrderId,
                razorpayPaymentId,
                razorpaySignature
        );

        if (!verified) {
            throw new IllegalArgumentException("Payment verification failed");
        }

        String email =
                SecurityContextHolder.getContext()
                        .getAuthentication()
                        .getName();

        OrderDTO order = orderService.checkout(email);
        // Checkout has already committed. A mail failure must not trigger a second checkout.
        try {
            emailService.sendOrderConfirmation(email);
        } catch (MailException | MessagingException | UnsupportedEncodingException ex) {
            log.warn("Confirmation email failed for order {} ({})", order.getId(), ex.getClass().getSimpleName());
        }
        return order;
    }
}
