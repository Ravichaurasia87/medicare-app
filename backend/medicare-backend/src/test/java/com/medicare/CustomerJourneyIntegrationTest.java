package com.medicare;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class CustomerJourneyIntegrationTest {
    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper mapper;
    @Autowired private JdbcTemplate jdbc;

    @Test
    void customerJourneyAndSecurityBoundaries() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String customerEmail = "journey-" + suffix + "@example.test";
        String otherEmail = "other-" + suffix + "@example.test";
        String adminEmail = "admin-" + suffix + "@example.test";
        String pharmacistEmail = "pharmacist-" + suffix + "@example.test";
        String password = "Secure-test-Password-45";

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        String customerToken = register(customerEmail, password);
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(registration(customerEmail, password)))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + customerEmail + "\",\"password\":\"wrong-password\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/me").header("Authorization", bearer(customerToken)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.role").value("ROLE_CUSTOMER"));
        mvc.perform(get("/api/cart")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/medicines/manage").header("Authorization", bearer(customerToken)))
                .andExpect(status().isForbidden());

        MvcResult search = mvc.perform(get("/api/medicines").param("q", "Paracetamol"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].name").value("Paracetamol 500 mg")).andReturn();
        long paracetamolId = json(search).path(0).path("id").asLong();
        mvc.perform(get("/api/medicines").param("q", "no-such-product-" + suffix))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
        mvc.perform(get("/api/medicines/" + paracetamolId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(paracetamolId));

        MvcResult categoriesResult = mvc.perform(get("/api/categories")).andExpect(status().isOk()).andReturn();
        JsonNode categories = json(categoriesResult);
        JsonNode painRelief = null;
        for (JsonNode category : categories) if ("pain-relief".equals(category.path("slug").asText())) painRelief = category;
        if (painRelief == null) throw new AssertionError("Seed category pain-relief was not available.");
        long categoryId = painRelief.path("id").asLong();

        mvc.perform(post("/api/cart/items").header("Authorization", bearer(customerToken))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"medicineId\":" + paracetamolId + ",\"quantity\":2}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.itemCount").value(2));
        mvc.perform(put("/api/cart/items/" + paracetamolId).header("Authorization", bearer(customerToken))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"quantity\":3}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.itemCount").value(3));
        mvc.perform(put("/api/cart/items/" + paracetamolId).header("Authorization", bearer(customerToken))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"quantity\":0}"))
                .andExpect(status().isBadRequest());

        String adminToken = registerAndPromote(adminEmail, password, "ROLE_ADMIN");
        mvc.perform(get("/api/medicines/manage").header("Authorization", bearer(adminToken)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThan(0)));
        mvc.perform(post("/api/categories").header("Authorization", bearer(customerToken))
                        .contentType(MediaType.APPLICATION_JSON).content(categoryRequest("Forbidden", "forbidden-" + suffix)))
                .andExpect(status().isForbidden());
        MvcResult createdCategory = mvc.perform(post("/api/categories").header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON).content(categoryRequest("Journey category", "journey-" + suffix)))
                .andExpect(status().isCreated()).andReturn();
        long createdCategoryId = json(createdCategory).path("id").asLong();
        mvc.perform(put("/api/categories/" + createdCategoryId).header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON).content(categoryRequest("Journey category updated", "journey-" + suffix)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Journey category updated"));
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/categories/" + createdCategoryId)
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isNoContent());
        MvcResult createdMedicine = mvc.perform(post("/api/medicines").header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON).content(medicineRequest(categoryId, true)))
                .andExpect(status().isCreated()).andReturn();
        long createdMedicineId = json(createdMedicine).path("id").asLong();
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/medicines/" + createdMedicineId)
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/medicines/" + createdMedicineId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false));
        mvc.perform(get("/api/orders/staff").header("Authorization", bearer(customerToken)))
                .andExpect(status().isForbidden());

        mvc.perform(put("/api/medicines/" + paracetamolId).header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON).content(medicineRequest(categoryId, false)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.available").value(false));
        String validOrder = orderRequest("cod", "+919876543210", "560001");
        mvc.perform(post("/api/orders").header("Authorization", bearer(customerToken))
                        .contentType(MediaType.APPLICATION_JSON).content(validOrder))
                .andExpect(status().isBadRequest());
        mvc.perform(put("/api/medicines/" + paracetamolId).header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON).content(medicineRequest(categoryId, true)))
                .andExpect(status().isOk());

        mvc.perform(post("/api/orders").header("Authorization", bearer(customerToken))
                        .contentType(MediaType.APPLICATION_JSON).content(orderRequest("upi", "+919876543210", "560001")))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/orders").header("Authorization", bearer(customerToken))
                        .contentType(MediaType.APPLICATION_JSON).content(orderRequest("cod", "123", "bad")))
                .andExpect(status().isBadRequest());
        MvcResult orderResult = mvc.perform(post("/api/orders").header("Authorization", bearer(customerToken))
                        .contentType(MediaType.APPLICATION_JSON).content(validOrder))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("PLACED"))
                .andExpect(jsonPath("$.paymentMethod").value("cod")).andExpect(jsonPath("$.items[0].quantity").value(3))
                .andReturn();
        long orderId = json(orderResult).path("id").asLong();
        mvc.perform(get("/api/cart").header("Authorization", bearer(customerToken)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.itemCount").value(0));
        mvc.perform(get("/api/orders").header("Authorization", bearer(customerToken)))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(orderId));
        mvc.perform(get("/api/orders/" + orderId).header("Authorization", bearer(customerToken)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.orderNumber").isNotEmpty());
        mvc.perform(patch("/api/orders/" + orderId + "/status").header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"DELIVERED\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(patch("/api/orders/" + orderId + "/status").header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"PROCESSING\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("PROCESSING"));
        mvc.perform(patch("/api/orders/" + orderId + "/status").header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"SHIPPED\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("SHIPPED"));
        mvc.perform(patch("/api/orders/" + orderId + "/status").header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"DELIVERED\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("DELIVERED"));

        String secondCustomerToken = register(otherEmail, password);
        MockMultipartFile validPdf = new MockMultipartFile("file", "doctor-note.pdf", "application/pdf",
                "%PDF-1.7\nvalid test prescription".getBytes(StandardCharsets.UTF_8));
        MvcResult uploadResult = mvc.perform(multipart("/api/prescriptions").file(validPdf)
                        .header("Authorization", bearer(customerToken)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("PENDING")).andReturn();
        long prescriptionId = json(uploadResult).path("id").asLong();
        mvc.perform(get("/api/prescriptions").header("Authorization", bearer(customerToken)))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(prescriptionId));
        mvc.perform(get("/api/prescriptions/" + prescriptionId + "/file").header("Authorization", bearer(customerToken)))
                .andExpect(status().isOk()).andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content().contentType("application/pdf"));
        mvc.perform(get("/api/prescriptions/" + prescriptionId).header("Authorization", bearer(secondCustomerToken)))
                .andExpect(status().isNotFound());
        MockMultipartFile spoofedPng = new MockMultipartFile("file", "spoof.png", "image/png",
                "%PDF-1.7\nnot a png".getBytes(StandardCharsets.UTF_8));
        mvc.perform(multipart("/api/prescriptions").file(spoofedPng).header("Authorization", bearer(customerToken)))
                .andExpect(status().isBadRequest());
        mvc.perform(patch("/api/prescriptions/" + prescriptionId + "/review").header("Authorization", bearer(customerToken))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"APPROVED\"}"))
                .andExpect(status().isForbidden());

        MvcResult antibioticSearch = mvc.perform(get("/api/medicines").param("q", "Amoxicillin"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].prescriptionRequired").value(true)).andReturn();
        long antibioticId = json(antibioticSearch).path(0).path("id").asLong();
        mvc.perform(post("/api/cart/items").header("Authorization", bearer(customerToken))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"medicineId\":" + antibioticId + ",\"quantity\":1}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/orders").header("Authorization", bearer(customerToken))
                        .contentType(MediaType.APPLICATION_JSON).content(validOrder))
                .andExpect(status().isBadRequest());

        String pharmacistToken = registerAndPromote(pharmacistEmail, password, "ROLE_PHARMACIST");
        mvc.perform(get("/api/orders/staff").header("Authorization", bearer(pharmacistToken)))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
        mvc.perform(patch("/api/prescriptions/" + prescriptionId + "/review").header("Authorization", bearer(pharmacistToken))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"APPROVED\",\"reviewNote\":\"Verified for test journey\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("APPROVED"));
        mvc.perform(get("/api/prescriptions/" + prescriptionId + "/file").header("Authorization", bearer(pharmacistToken)))
                .andExpect(status().isOk()).andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content().contentType("application/pdf"));
        mvc.perform(post("/api/orders").header("Authorization", bearer(customerToken))
                        .contentType(MediaType.APPLICATION_JSON).content(validOrder))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.items[0].medicine.prescriptionRequired").value(true));
    }

    private String register(String email, String password) throws Exception {
        MvcResult result = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(registration(email, password)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.user.role").value("ROLE_CUSTOMER")).andReturn();
        return json(result).path("accessToken").asText();
    }

    private String registerAndPromote(String email, String password, String role) throws Exception {
        register(email, password);
        jdbc.update("UPDATE users SET role = ? WHERE email = ?", role, email);
        MvcResult login = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.user.role").value(role)).andReturn();
        return json(login).path("accessToken").asText();
    }

    private String registration(String email, String password) {
        return "{\"fullName\":\"Journey Tester\",\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
    }

    private String orderRequest(String paymentMethod, String phone, String postalCode) {
        return "{\"address\":{\"label\":\"Home\",\"recipient\":\"Journey Tester\",\"phone\":\"" + phone
                + "\",\"line\":\"1 Test Street\",\"city\":\"Bengaluru\",\"postalCode\":\"" + postalCode
                + "\"},\"paymentMethod\":\"" + paymentMethod + "\"}";
    }

    private String medicineRequest(long categoryId, boolean available) {
        return "{\"name\":\"Paracetamol 500 mg\",\"manufacturer\":\"Mediwell Healthcare\",\"brand\":\"Mediwell\","
                + "\"strength\":\"500 mg\",\"price\":32,\"mrp\":40,\"discountPercent\":20,\"prescriptionRequired\":false,"
                + "\"available\":" + available + ",\"image\":\"/assets/medicines/paracetamol.svg\",\"imageAlt\":\"Paracetamol pack\","
                + "\"composition\":\"Paracetamol 500 mg\",\"description\":\"Test item\",\"categoryId\":" + categoryId
                + ",\"gallery\":[\"/assets/medicines/paracetamol.svg\"]}";
    }

    private String categoryRequest(String name, String slug) {
        return "{\"name\":\"" + name + "\",\"slug\":\"" + slug + "\",\"description\":\"Integration test category\",\"image\":\"\"}";
    }

    private JsonNode json(MvcResult result) throws Exception { return mapper.readTree(result.getResponse().getContentAsString()); }
    private String bearer(String token) { return "Bearer " + token; }
}
