package com.medicare.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.medicare.entity.Category;
import com.medicare.entity.Medicine;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class ApiDtos {
    private ApiDtos() { }

    public record RegisterRequest(@NotBlank @Size(max = 120) String fullName, @NotBlank @Email @Size(max = 190) String email,
                                  @NotBlank @Size(min = 8, max = 72) String password) { }
    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) { }
    public record UserResponse(String id, String fullName, String email, String role) { }
    public record AuthResponse(String accessToken, String tokenType, UserResponse user) { }

    public record CategoryResponse(Long id, String name, String slug, String description, String image) {
        public static CategoryResponse from(Category category) {
            return new CategoryResponse(category.getId(), category.getName(), category.getSlug(), category.getDescription(), category.getImage());
        }
    }
    public record CategoryRequest(@NotBlank @Size(max = 100) String name, @NotBlank @Size(max = 120) String slug,
                                  @Size(max = 500) String description, @Size(max = 500) String image) { }

    public record MedicineResponse(Long id, String name, String manufacturer, String brand, String strength, String category,
                                   BigDecimal price, BigDecimal mrp, Integer discountPercent, boolean prescriptionRequired,
                                   boolean available, String image, String imageAlt, String composition,
                                   String description, List<String> gallery) {
        public static MedicineResponse from(Medicine medicine) {
            return new MedicineResponse(medicine.getId(), medicine.getName(), medicine.getManufacturer(), medicine.getBrand(),
                    medicine.getStrength(), medicine.getCategory().getName(), medicine.getPrice(), medicine.getMrp(),
                    medicine.getDiscountPercent(), medicine.isPrescriptionRequired(), medicine.isAvailable(), medicine.getImage(),
                    medicine.getImageAlt(), medicine.getComposition(), medicine.getDescription(),
                    medicine.getGallery() == null ? List.of() : List.copyOf(medicine.getGallery()));
        }
    }
    public record MedicineRequest(@NotBlank @Size(max = 180) String name, @NotBlank @Size(max = 160) String manufacturer,
                                  @NotBlank @Size(max = 100) String brand, @NotBlank @Size(max = 160) String strength,
                                  @NotNull @Min(0) BigDecimal price, @NotNull @Min(0) BigDecimal mrp,
                                  @NotNull @Min(0) @Max(100) Integer discountPercent, boolean prescriptionRequired,
                                  boolean available, @NotBlank @Size(max = 500) String image, @NotBlank @Size(max = 250) String imageAlt,
                                  @Size(max = 500) String composition, @Size(max = 2000) String description,
                                  @NotNull Long categoryId, List<String> gallery) { }

    public record AddCartItemRequest(@NotNull Long medicineId, @Min(1) @Max(99) int quantity) { }
    public record QuantityRequest(@Min(1) @Max(99) int quantity) { }
    public record CartItemResponse(MedicineResponse medicine, int quantity) { }
    public record CartResponse(List<CartItemResponse> items, int itemCount, BigDecimal subtotal,
                               BigDecimal discountTotal, BigDecimal amountDue) { }

    public record AddressRequest(@NotBlank @Size(max = 30) String label, @NotBlank @Size(max = 120) String recipient,
                                 @NotBlank @Pattern(regexp = "^(?:\\+91[- ]?)?[6-9][0-9]{9}$", message = "must be a valid Indian mobile number") @Size(max = 30) String phone,
                                 @NotBlank @Size(max = 300) String line, @NotBlank @Size(max = 100) String city,
                                 @NotBlank @Pattern(regexp = "^[1-9][0-9]{5}$", message = "must be a valid six-digit postal code") String postalCode) { }
    public record PlaceOrderRequest(@Valid @NotNull AddressRequest address, @NotBlank String paymentMethod) { }
    public record OrderItemResponse(MedicineResponse medicine, int quantity, BigDecimal unitPrice, BigDecimal mrp) { }
    public record OrderResponse(Long id, String orderNumber, String status, Instant createdAt, AddressRequest address,
                                String paymentMethod, List<OrderItemResponse> items, BigDecimal subtotal,
                                BigDecimal discountTotal, BigDecimal amountDue) { }
    public record OrderStatusRequest(@NotBlank String status) { }

    public record PrescriptionResponse(Long id, String fileName, String status, String reviewNote, Instant uploadedAt) { }
    public record PrescriptionFileResponse(String fileName, String contentType, byte[] contents) { }
    public record PrescriptionReviewRequest(@NotBlank String status, @Size(max = 500) String reviewNote) { }
}
