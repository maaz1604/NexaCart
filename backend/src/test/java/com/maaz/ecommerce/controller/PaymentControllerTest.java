package com.maaz.ecommerce.controller;

import com.maaz.ecommerce.dto.OrderDTO;
import com.maaz.ecommerce.service.EmailService;
import com.maaz.ecommerce.service.OrderService;
import com.maaz.ecommerce.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

class PaymentControllerTest {
    @Test
    void returnsCompletedOrderWhenGmailRejectsPassword() throws Exception {
        var payments = mock(PaymentService.class);
        var orders = mock(OrderService.class);
        var mail = mock(EmailService.class);
        var controller = new PaymentController(payments, orders, mail);
        var order = mock(OrderDTO.class);
        String email = "buyer@example.com";
        when(payments.verifyPayment("order", "payment", "signature")).thenReturn(true);
        when(orders.checkout(email)).thenReturn(order);
        doThrow(new MailAuthenticationException("SMTP authentication failed")).when(mail).sendOrderConfirmation(email);
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken(email, null));
        try {
            assertSame(order, controller.verifyPayment("order", "payment", "signature"));
            verify(mail).sendOrderConfirmation(email);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
