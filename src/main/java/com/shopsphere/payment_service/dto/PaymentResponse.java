
package com.shopsphere.payment_service.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PaymentResponse {

    private Long paymentId;

    private Long orderId;

    private BigDecimal amount;

    private String paymentMethod;

    private String status;

    private String transactionId;

    private LocalDateTime paymentDate;

    private String message;
}
