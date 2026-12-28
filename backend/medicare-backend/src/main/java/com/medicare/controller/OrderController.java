package com.medicare.controller;

import java.util.List;
import com.medicare.dto.ApiDtos.OrderResponse;
import com.medicare.dto.ApiDtos.OrderStatusRequest;
import com.medicare.dto.ApiDtos.PlaceOrderRequest;
import com.medicare.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orders;
    public OrderController(OrderService orders) { this.orders = orders; }

    @PostMapping @PreAuthorize("hasAuthority('ROLE_CUSTOMER')") public ResponseEntity<OrderResponse> place(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody PlaceOrderRequest request) { return ResponseEntity.status(HttpStatus.CREATED).body(orders.place(jwt.getSubject(), request)); }
    @GetMapping @PreAuthorize("hasAuthority('ROLE_CUSTOMER')") public List<OrderResponse> getAll(@AuthenticationPrincipal Jwt jwt) { return orders.findForUser(jwt.getSubject()); }
    @GetMapping("/staff") @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_PHARMACIST')") public List<OrderResponse> getAllForStaff() { return orders.findAllForStaff(); }
    @GetMapping("/{id}") @PreAuthorize("hasAuthority('ROLE_CUSTOMER')") public OrderResponse getById(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) { return orders.findForUser(jwt.getSubject(), id); }
    @PatchMapping("/{id}/cancel") @PreAuthorize("hasAuthority('ROLE_CUSTOMER')") public OrderResponse cancel(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) { return orders.cancel(jwt.getSubject(), id); }
    @PatchMapping("/{id}/status") @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_PHARMACIST')") public OrderResponse updateStatus(@PathVariable Long id, @Valid @RequestBody OrderStatusRequest request) { return orders.updateStatus(id, request); }
}
