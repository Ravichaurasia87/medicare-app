package com.medicare.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.medicare.entity.CartItem;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findAllByCartId(Long cartId);
    Optional<CartItem> findByCartIdAndMedicineId(Long cartId, Long medicineId);
    void deleteByCartIdAndMedicineId(Long cartId, Long medicineId);
    void deleteAllByCartId(Long cartId);
}
