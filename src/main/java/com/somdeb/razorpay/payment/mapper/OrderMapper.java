package com.somdeb.razorpay.payment.mapper;

import com.somdeb.razorpay.payment.dto.response.OrderResponse;
import com.somdeb.razorpay.payment.entity.OrderRecord;
import org.mapstruct.Mapper;

@Mapper
public interface OrderMapper {

    OrderResponse toOrderResponse(OrderRecord order);
}
