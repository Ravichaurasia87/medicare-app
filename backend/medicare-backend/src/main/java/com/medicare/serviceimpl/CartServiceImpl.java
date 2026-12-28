package com.medicare.serviceimpl;

import java.math.BigDecimal;
import java.util.List;

import com.medicare.dto.ApiDtos.AddCartItemRequest;
import com.medicare.dto.ApiDtos.CartItemResponse;
import com.medicare.dto.ApiDtos.CartResponse;
import com.medicare.dto.ApiDtos.MedicineResponse;
import com.medicare.dto.ApiDtos.QuantityRequest;
import com.medicare.entity.AppUser;
import com.medicare.entity.Cart;
import com.medicare.entity.CartItem;
import com.medicare.entity.Medicine;
import com.medicare.exception.ResourceNotFoundException;
import com.medicare.repository.CartItemRepository;
import com.medicare.repository.CartRepository;
import com.medicare.repository.MedicineRepository;
import com.medicare.repository.UserRepository;
import com.medicare.service.CartService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartServiceImpl implements CartService {
    private final UserRepository users;
    private final CartRepository carts;
    private final CartItemRepository items;
    private final MedicineRepository medicines;

    public CartServiceImpl(UserRepository users, CartRepository carts, CartItemRepository items, MedicineRepository medicines) {
        this.users = users; this.carts = carts; this.items = items; this.medicines = medicines;
    }

    @Override @Transactional
    public CartResponse getCart(String email) { return response(cartFor(email)); }

    @Override @Transactional
    public CartResponse add(String email, AddCartItemRequest request) {
        Cart cart = cartFor(email);
        Medicine medicine = medicines.findById(request.medicineId()).filter(Medicine::isAvailable)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine is unavailable."));
        CartItem item = items.findByCartIdAndMedicineId(cart.getId(), medicine.getId()).orElseGet(() -> {
            CartItem created = new CartItem(); created.setCart(cart); created.setMedicine(medicine); created.setQuantity(0); return created;
        });
        int newQuantity = item.getQuantity() + request.quantity();
        if (newQuantity > 99) throw new IllegalArgumentException("A medicine quantity cannot exceed 99.");
        item.setQuantity(newQuantity);
        items.save(item);
        return response(cart);
    }

    @Override @Transactional
    public CartResponse update(String email, Long medicineId, QuantityRequest request) {
        Cart cart = cartFor(email);
        CartItem item = items.findByCartIdAndMedicineId(cart.getId(), medicineId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item was not found."));
        if (!item.getMedicine().isAvailable()) throw new IllegalArgumentException("This medicine is no longer available.");
        item.setQuantity(request.quantity());
        items.save(item);
        return response(cart);
    }

    @Override @Transactional
    public CartResponse remove(String email, Long medicineId) {
        Cart cart = cartFor(email);
        if (items.findByCartIdAndMedicineId(cart.getId(), medicineId).isEmpty()) throw new ResourceNotFoundException("Cart item was not found.");
        items.deleteByCartIdAndMedicineId(cart.getId(), medicineId);
        return response(cart);
    }

    private Cart cartFor(String email) {
        AppUser user = users.findByEmailIgnoreCase(email).orElseThrow(() -> new ResourceNotFoundException("Account was not found."));
        return carts.findByUserId(user.getId()).orElseGet(() -> { Cart cart = new Cart(); cart.setUser(user); return carts.save(cart); });
    }

    private CartResponse response(Cart cart) {
        List<CartItem> lines = items.findAllByCartId(cart.getId());
        List<CartItemResponse> cartItems = lines.stream()
                .map(item -> new CartItemResponse(MedicineResponse.from(item.getMedicine()), item.getQuantity())).toList();
        BigDecimal subtotal = BigDecimal.ZERO; BigDecimal discount = BigDecimal.ZERO; int count = 0;
        for (CartItem item : lines) {
            BigDecimal quantity = BigDecimal.valueOf(item.getQuantity());
            subtotal = subtotal.add(item.getMedicine().getMrp().multiply(quantity));
            discount = discount.add(item.getMedicine().getMrp().subtract(item.getMedicine().getPrice()).multiply(quantity));
            count += item.getQuantity();
        }
        return new CartResponse(cartItems, count, subtotal, discount, subtotal.subtract(discount));
    }
}
