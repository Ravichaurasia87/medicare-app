package com.medicare.serviceimpl;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import com.medicare.dto.ApiDtos.AddressRequest;
import com.medicare.dto.ApiDtos.OrderItemResponse;
import com.medicare.dto.ApiDtos.OrderResponse;
import com.medicare.dto.ApiDtos.OrderStatusRequest;
import com.medicare.dto.ApiDtos.PlaceOrderRequest;
import com.medicare.entity.AppUser;
import com.medicare.entity.Cart;
import com.medicare.entity.CartItem;
import com.medicare.entity.Order;
import com.medicare.entity.OrderItem;
import com.medicare.exception.ResourceNotFoundException;
import com.medicare.repository.CartItemRepository;
import com.medicare.repository.CartRepository;
import com.medicare.repository.OrderItemRepository;
import com.medicare.repository.OrderRepository;
import com.medicare.repository.PrescriptionRepository;
import com.medicare.repository.UserRepository;
import com.medicare.service.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.medicare.dto.ApiDtos.MedicineResponse;

@Service
public class OrderServiceImpl implements OrderService {
    private final UserRepository users;
    private final CartRepository carts;
    private final CartItemRepository cartItems;
    private final OrderRepository orders;
    private final OrderItemRepository orderItems;
    private final PrescriptionRepository prescriptions;

    public OrderServiceImpl(UserRepository users, CartRepository carts, CartItemRepository cartItems, OrderRepository orders, OrderItemRepository orderItems, PrescriptionRepository prescriptions) {
        this.users = users; this.carts = carts; this.cartItems = cartItems; this.orders = orders; this.orderItems = orderItems; this.prescriptions = prescriptions;
    }

    @Override @Transactional
    public OrderResponse place(String email, PlaceOrderRequest request) {
        AppUser user = user(email);
        Cart cart = carts.findByUserId(user.getId()).orElseThrow(() -> new IllegalArgumentException("Your cart is empty."));
        List<CartItem> lines = cartItems.findAllByCartId(cart.getId());
        if (lines.isEmpty()) throw new IllegalArgumentException("Your cart is empty.");
        String method = request.paymentMethod().toLowerCase(Locale.ROOT);
        if (!"cod".equals(method)) throw new IllegalArgumentException("Online payments are not available yet. Select cash on delivery.");

        boolean prescriptionRequired = false;
        for (CartItem line : lines) {
            if (!line.getMedicine().isAvailable()) throw new IllegalArgumentException(line.getMedicine().getName() + " is no longer available.");
            prescriptionRequired |= line.getMedicine().isPrescriptionRequired();
        }
        if (prescriptionRequired && !prescriptions.existsByUser_IdAndStatus(user.getId(), "APPROVED")) {
            throw new IllegalArgumentException("An approved prescription is required before ordering prescription medicines.");
        }

        BigDecimal subtotal = BigDecimal.ZERO; BigDecimal discount = BigDecimal.ZERO;
        for (CartItem line : lines) {
            BigDecimal quantity = BigDecimal.valueOf(line.getQuantity());
            subtotal = subtotal.add(line.getMedicine().getMrp().multiply(quantity));
            discount = discount.add(line.getMedicine().getMrp().subtract(line.getMedicine().getPrice()).multiply(quantity));
        }
        AddressRequest address = request.address();
        Order order = new Order();
        order.setOrderNumber("MC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT));
        order.setUser(user); order.setStatus("PLACED"); order.setPaymentMethod(method);
        order.setAddressLabel(address.label()); order.setRecipient(address.recipient()); order.setPhone(address.phone());
        order.setAddressLine(address.line()); order.setCity(address.city()); order.setPostalCode(address.postalCode());
        order.setSubtotal(subtotal); order.setDiscountTotal(discount); order.setAmountDue(subtotal.subtract(discount));
        order.setCreatedAt(Instant.now());
        order = orders.save(order);
        for (CartItem line : lines) {
            OrderItem item = new OrderItem(); item.setOrder(order); item.setMedicine(line.getMedicine());
            item.setQuantity(line.getQuantity()); item.setUnitPrice(line.getMedicine().getPrice()); item.setMrp(line.getMedicine().getMrp());
            orderItems.save(item);
        }
        cartItems.deleteAllByCartId(cart.getId());
        return response(order);
    }

    @Override @Transactional(readOnly = true)
    public List<OrderResponse> findForUser(String email) {
        AppUser user = user(email);
        return orders.findAllByUserIdOrderByCreatedAtDesc(user.getId()).stream().map(this::response).toList();
    }

    @Override @Transactional(readOnly = true)
    public List<OrderResponse> findAllForStaff() {
        return orders.findAllByOrderByCreatedAtDesc().stream().map(this::response).toList();
    }

    @Override @Transactional(readOnly = true)
    public OrderResponse findForUser(String email, Long id) { return response(orderFor(email, id)); }

    @Override @Transactional
    public OrderResponse cancel(String email, Long id) {
        Order order = orderFor(email, id);
        if (!List.of("PLACED", "PROCESSING").contains(order.getStatus())) throw new IllegalArgumentException("This order can no longer be cancelled.");
        order.setStatus("CANCELLED");
        return response(orders.save(order));
    }

    @Override @Transactional
    public OrderResponse updateStatus(Long id, OrderStatusRequest request) {
        Order order = orders.findById(id).orElseThrow(() -> new ResourceNotFoundException("Order was not found."));
        String next = request.status();
        boolean allowed = switch (order.getStatus()) {
            case "PLACED" -> List.of("PROCESSING", "CANCELLED").contains(next);
            case "PROCESSING" -> List.of("SHIPPED", "CANCELLED").contains(next);
            case "SHIPPED" -> "DELIVERED".equals(next);
            default -> false;
        };
        if (!allowed) throw new IllegalArgumentException("Order cannot move from " + order.getStatus() + " to " + next + ".");
        order.setStatus(next);
        return response(orders.save(order));
    }

    private AppUser user(String email) { return users.findByEmailIgnoreCase(email).orElseThrow(() -> new ResourceNotFoundException("Account was not found.")); }
    private Order orderFor(String email, Long id) { return orders.findByIdAndUserId(id, user(email).getId()).orElseThrow(() -> new ResourceNotFoundException("Order was not found.")); }

    private OrderResponse response(Order order) {
        AddressRequest address = new AddressRequest(order.getAddressLabel(), order.getRecipient(), order.getPhone(), order.getAddressLine(), order.getCity(), order.getPostalCode());
        List<OrderItemResponse> lines = orderItems.findAllByOrderId(order.getId()).stream()
                .map(item -> new OrderItemResponse(MedicineResponse.from(item.getMedicine()), item.getQuantity(), item.getUnitPrice(), item.getMrp())).toList();
        return new OrderResponse(order.getId(), order.getOrderNumber(), order.getStatus(), order.getCreatedAt(), address,
                order.getPaymentMethod(), lines, order.getSubtotal(), order.getDiscountTotal(), order.getAmountDue());
    }
}
