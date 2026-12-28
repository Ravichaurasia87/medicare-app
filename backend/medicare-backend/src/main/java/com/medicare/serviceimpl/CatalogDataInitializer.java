package com.medicare.serviceimpl;

import java.math.BigDecimal;
import java.util.List;

import com.medicare.entity.Category;
import com.medicare.entity.Medicine;
import com.medicare.repository.CategoryRepository;
import com.medicare.repository.MedicineRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CatalogDataInitializer implements ApplicationRunner {
    private final CategoryRepository categories;
    private final MedicineRepository medicines;

    public CatalogDataInitializer(CategoryRepository categories, MedicineRepository medicines) {
        this.categories = categories; this.medicines = medicines;
    }

    @Override @Transactional
    public void run(ApplicationArguments args) {
        addCategory("Pain relief", "pain-relief", "Everyday pain relief essentials.", "/assets/categories/pain-relief.svg");
        addCategory("Allergy", "allergy", "Seasonal and everyday allergy care.", "/assets/categories/allergy.svg");
        addCategory("Vitamins & supplements", "vitamins-supplements", "Everyday nutrition and supplements.", "/assets/categories/vitamins.svg");
        addCategory("Digestive health", "digestive-health", "Everyday digestive care products.", "/assets/categories/digestive.svg");
        addCategory("Cold & flu", "cold-flu", "Seasonal cold and flu care.", "/assets/categories/cold-flu.svg");
        if (medicines.count() > 0) return;
        addMedicine("Paracetamol 500 mg", "Mediwell Healthcare", "Mediwell", "500 mg · 15 tablets", "pain-relief", 32, 40, 20, false, "paracetamol.svg", "Paracetamol IP 500 mg", "A familiar over-the-counter medicine presented in a convenient 15 tablet pack. Read the pack information and label before use.");
        addMedicine("Cetirizine Tablets", "Northstar Remedies", "Northstar", "10 mg · 10 tablets", "allergy", 46, 55, 16, false, "cetirizine.svg", "Cetirizine Hydrochloride IP 10 mg", "A 10 tablet pack. Read the package insert and follow directions from your healthcare professional.");
        addMedicine("Vitamin C + Zinc", "Goodwell Nutrition", "Goodwell", "500 mg · 30 tablets", "vitamins-supplements", 299, 349, 14, false, "vitamin-c.svg", "Vitamin C 500 mg with Zinc (as zinc gluconate)", "A 30 tablet nutrition supplement pack. Check the product label for ingredients, directions and storage details.");
        addMedicine("Antacid Oral Suspension", "Greenleaf Pharma", "Greenleaf", "200 ml · mint flavour", "digestive-health", 118, 140, 16, false, "antacid.svg", "Aluminium Hydroxide, Magnesium Hydroxide and Simethicone oral suspension", "A 200 ml mint flavoured oral suspension. Shake well and follow the directions on the label.");
        addMedicine("Herbal Cough Relief", "EverSpring Labs", "EverSpring", "100 ml · sugar free", "cold-flu", 155, 185, 16, false, "cough-syrup.svg", "Herbal extract blend · see pack for full ingredient list", "A 100 ml sugar free herbal syrup. Review ingredients and directions on the product label before use.");
        addMedicine("Pain Relief Gel", "Mediwell Healthcare", "Mediwell", "30 g · topical application", "pain-relief", 89, 105, 15, false, "pain-relief.svg", "Diclofenac Diethylamine topical gel · see pack for full composition", "A 30 g topical gel pack. For external use only. Read all directions and warnings on the product label.");
        addMedicine("Amoxicillin Capsules", "Northstar Remedies", "Northstar", "500 mg · 10 capsules", "cold-flu", 126, 145, 13, true, "paracetamol.svg", "Amoxicillin Trihydrate equivalent to Amoxicillin 500 mg", "Prescription medicine. Use only when prescribed by a registered healthcare professional and follow their directions.");
        addMedicine("Daily Multivitamin", "Goodwell Nutrition", "Goodwell", "60 tablets · adult formula", "vitamins-supplements", 425, 499, 15, false, "vitamin-c.svg", "Multivitamin and mineral blend · see pack for full ingredient list", "A 60 tablet adult nutrition supplement. Check the label for ingredients, directions and allergen information.");
    }

    private void addCategory(String name, String slug, String description, String image) {
        var existing = categories.findBySlug(slug);
        if (existing.isPresent()) {
            Category category = existing.get();
            if (category.getImage() == null || category.getImage().startsWith("/assets/categories/")) {
                category.setImage(image);
                categories.save(category);
            }
            return;
        }
        Category category = new Category(); category.setName(name); category.setSlug(slug); category.setDescription(description); category.setImage(image);
        categories.save(category);
    }

    private void addMedicine(String name, String manufacturer, String brand, String strength, String categorySlug,
                             int price, int mrp, int discount, boolean prescriptionRequired, String imageName,
                             String composition, String description) {
        Category category = categories.findBySlug(categorySlug).orElseThrow();
        String image = "/assets/medicines/" + imageName;
        Medicine medicine = new Medicine(); medicine.setName(name); medicine.setManufacturer(manufacturer); medicine.setBrand(brand);
        medicine.setStrength(strength); medicine.setCategory(category); medicine.setPrice(BigDecimal.valueOf(price));
        medicine.setMrp(BigDecimal.valueOf(mrp)); medicine.setDiscountPercent(discount); medicine.setPrescriptionRequired(prescriptionRequired);
        medicine.setAvailable(true); medicine.setImage(image); medicine.setImageAlt("Illustrated " + name + " product pack");
        medicine.setComposition(composition); medicine.setDescription(description);
        medicine.setGallery(List.of(image, "/assets/medicines/package-detail.svg", "/assets/medicines/tablets.svg"));
        medicines.save(medicine);
    }
}
