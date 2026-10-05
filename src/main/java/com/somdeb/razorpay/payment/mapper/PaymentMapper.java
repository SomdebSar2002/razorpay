package com.somdeb.razorpay.payment.mapper;

import com.somdeb.razorpay.payment.dto.response.PaymentResponse;
import com.somdeb.razorpay.payment.entity.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PaymentMapper {
    @Mapping(target = "orderId", source = "order.id")
    PaymentResponse toPaymentResponse(Payment payment);
    @Mapping(target = "orderId", source = "order.id")
    List<PaymentResponse> toPaymentResponseList(List<Payment> payments);

}
