package com.medicare.service;

import com.medicare.dto.ApiDtos.AddCartItemRequest;
import com.medicare.dto.ApiDtos.CartResponse;
import com.medicare.dto.ApiDtos.QuantityRequest;

public interface CartService {
    CartResponse getCart(String email);
    CartResponse add(String email, AddCartItemRequest request);
    CartResponse update(String email, Long medicineId, QuantityRequest request);
    CartResponse remove(String email, Long medicineId);
}
