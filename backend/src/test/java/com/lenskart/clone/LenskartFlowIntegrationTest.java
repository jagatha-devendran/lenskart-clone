package com.lenskart.clone;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class LenskartFlowIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    void publicCatalogAndCouponsEndpointsWork() throws Exception {
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)));

        mockMvc.perform(get("/api/products")
                        .param("categorySlug", "contact-lenses")
                        .param("onlyComplete", "true")
                        .param("sort", "price_asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", not(empty())))
                .andExpect(jsonPath("$.totalElements", greaterThan(0)));

        mockMvc.perform(get("/api/products").param("q", "Acuvue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].brandName", is("Acuvue")));

        mockMvc.perform(get("/api/products/filters").param("categoryId", "3361"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.brands", not(empty())))
                .andExpect(jsonPath("$.priceBuckets", hasSize(5)))
                .andExpect(jsonPath("$.attributes", not(empty())));

        mockMvc.perform(get("/api/products/38716"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(38716)))
                .andExpect(jsonPath("$.images", not(empty())))
                .andExpect(jsonPath("$.variants", not(empty())))
                .andExpect(jsonPath("$.powerTypes", hasSize(0)));

        mockMvc.perform(get("/api/lens-packages").param("frameType", "full_rim"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", not(empty())));

        mockMvc.perform(get("/api/coupons"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))));
    }

    @Test
    void protectedRoutesRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/cart"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void fullShoppingFlowWorksEndToEnd() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String email = "user_" + suffix + "@example.com";

        String signupJson = """
                {
                  "name": "Jagadeva Test",
                  "email": "%s",
                  "phone": "99%s",
                  "password": "password123"
                }
                """.formatted(email, String.valueOf(Math.abs(suffix.hashCode())).substring(0, 8));

        MvcResult signupRes = mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(signupJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token", not(blankOrNullString())))
                .andExpect(jsonPath("$.user.email", is(email)))
                .andReturn();

        JsonNode signupNode = objectMapper.readTree(signupRes.getResponse().getContentAsString());
        String token = signupNode.get("token").asString();
        String bearer = "Bearer " + token;

        // Login with email
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"identifier": "%s", "password": "password123"}
                                """.formatted(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", not(blankOrNullString())));

        // Me
        mockMvc.perform(get("/api/users/me").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email", is(email)));

        // Address CRUD
        MvcResult addrRes = mockMvc.perform(post("/api/addresses")
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "label": "HOME",
                                  "name": "Jagadeva R",
                                  "phone": "9876543210",
                                  "line1": "12, Gandhi Street",
                                  "city": "Erode",
                                  "state": "Tamil Nadu",
                                  "pincode": "638012",
                                  "isDefault": true
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        long addressId = objectMapper.readTree(addrRes.getResponse().getContentAsString()).get("id").asLong();

        // Wishlist
        mockMvc.perform(post("/api/wishlist/38716").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count", is(1)));
        mockMvc.perform(delete("/api/wishlist/38716").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count", is(0)));

        // Find a frame product from eyeglasses category (7267)
        MvcResult frameListRes = mockMvc.perform(get("/api/products")
                        .param("categoryId", "7267")
                        .param("size", "1"))
                .andExpect(status().isOk())
                .andReturn();
        long frameProductId = objectMapper.readTree(frameListRes.getResponse().getContentAsString())
                .get("content").get(0).get("id").asLong();

        // Frame without lensPackageId must return 400
        mockMvc.perform(post("/api/cart/items")
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"productId": %d, "quantity": 1}
                                """.formatted(frameProductId)))
                .andExpect(status().isBadRequest());

        // Frame with lensPackageId succeeds
        mockMvc.perform(post("/api/cart/items")
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"productId": %d, "lensPackageId": "5a1c9e77e4b0e569286ac1f2", "quantity": 1}
                                """.formatted(frameProductId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itemCount", is(1)));

        // Add contact lens (no lensPackageId)
        mockMvc.perform(post("/api/cart/items")
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"productId": 38716, "quantity": 1}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itemCount", is(2)));

        // Apply coupon LENS10
        MvcResult cartCouponRes = mockMvc.perform(post("/api/cart/coupon")
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"code": "LENS10"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.couponCode", is("LENS10")))
                .andReturn();

        JsonNode cartNode = objectMapper.readTree(cartCouponRes.getResponse().getContentAsString());
        BigDecimal subtotal = cartNode.get("subtotal").decimalValue();
        BigDecimal discount = cartNode.get("couponDiscount").decimalValue();
        BigDecimal payable = cartNode.get("payableAmount").decimalValue();
        assertTrue(discount.compareTo(BigDecimal.ZERO) > 0);
        assertEquals(0, subtotal.subtract(discount).compareTo(payable));

        // Place FAKE_PREPAID order
        MvcResult orderRes = mockMvc.perform(post("/api/orders")
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"addressId": %d, "paymentMethod": "FAKE_PREPAID"}
                                """.formatted(addressId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("PLACED")))
                .andExpect(jsonPath("$.paymentStatus", is("PENDING")))
                .andExpect(jsonPath("$.items", hasSize(2)))
                .andReturn();

        long orderId = objectMapper.readTree(orderRes.getResponse().getContentAsString()).get("id").asLong();

        // Cart should now be empty
        mockMvc.perform(get("/api/cart").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itemCount", is(0)));

        // Verify payment
        mockMvc.perform(post("/api/payments/verify")
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"orderId": %d, "success": true}
                                """.formatted(orderId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentStatus", is("PAID")))
                .andExpect(jsonPath("$.orderStatus", is("CONFIRMED")))
                .andExpect(jsonPath("$.transactionRef", startsWith("FAKE-")));

        // Order list & detail
        mockMvc.perform(get("/api/orders").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));

        mockMvc.perform(get("/api/orders/" + orderId).header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CONFIRMED")));

        // Cancel order & restore stock
        mockMvc.perform(put("/api/orders/" + orderId + "/cancel").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CANCELLED")));
    }
}
