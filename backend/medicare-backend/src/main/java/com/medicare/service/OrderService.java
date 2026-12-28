package com.medicare.service;

import java.util.List;
import com.medicare.dto.ApiDtos.OrderResponse;
import com.medicare.dto.ApiDtos.OrderStatusRequest;
import com.medicare.dto.ApiDtos.PlaceOrderRequest;

public interface OrderService {
    OrderResponse place(String email, PlaceOrderRequest request);
    List<OrderResponse> findForUser(String email);
    List<OrderResponse> findAllForStaff();
    OrderResponse findForUser(String email, Long id);
    OrderResponse cancel(String email, Long id);
    OrderResponse updateStatus(Long id, OrderStatusRequest request);
}
