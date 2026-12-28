package com.medicare.controller;

import com.medicare.dto.ApiDtos.AddCartItemRequest;
import com.medicare.dto.ApiDtos.CartResponse;
import com.medicare.dto.ApiDtos.QuantityRequest;
import com.medicare.service.CartService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    private final CartService cart;
    public CartController(CartService cart) { this.cart = cart; }

    @GetMapping @PreAuthorize("hasAuthority('ROLE_CUSTOMER')") public CartResponse get(@AuthenticationPrincipal Jwt jwt) { return cart.getCart(jwt.getSubject()); }
    @PostMapping("/items") @PreAuthorize("hasAuthority('ROLE_CUSTOMER')") public CartResponse add(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AddCartItemRequest request) { return cart.add(jwt.getSubject(), request); }
    @PutMapping("/items/{medicineId}") @PreAuthorize("hasAuthority('ROLE_CUSTOMER')") public CartResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable Long medicineId, @Valid @RequestBody QuantityRequest request) { return cart.update(jwt.getSubject(), medicineId, request); }
    @DeleteMapping("/items/{medicineId}") @PreAuthorize("hasAuthority('ROLE_CUSTOMER')") public CartResponse remove(@AuthenticationPrincipal Jwt jwt, @PathVariable Long medicineId) { return cart.remove(jwt.getSubject(), medicineId); }
}
