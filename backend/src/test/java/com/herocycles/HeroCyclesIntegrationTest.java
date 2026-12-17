package com.herocycles;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.herocycles.dto.*;
import com.herocycles.entity.ComponentStatus;
import com.herocycles.entity.ComponentType;
import com.herocycles.entity.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class HeroCyclesIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String adminToken;
    private String salesToken;

    @BeforeEach
    void setUp() throws Exception {
        if (adminToken == null) {
            adminToken = loginAndGetToken("admin", "Admin@123");
            salesToken = loginAndGetToken("sales1", "Sales@123");
        }
    }

    private String loginAndGetToken(String username, String password) throws Exception {
        LoginRequest req = new LoginRequest(username, password);
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("token").asText();
    }

    @Test
    void loginWithInvalidPasswordShouldReturn401() throws Exception {
        LoginRequest req = new LoginRequest("admin", "WrongPassword");
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void salespersonCannotModifyComponentsOrPrices() throws Exception {
        ComponentCreateRequest createReq = new ComponentCreateRequest(
                "TEST-001", "Unauthorized Part", ComponentType.ACCESSORY,
                "Should fail", "UNIVERSAL", new BigDecimal("100.00"), "Test");

        mockMvc.perform(post("/api/components")
                        .header("Authorization", "Bearer " + salesToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isForbidden());

        PriceUpdateRequest priceReq = new PriceUpdateRequest(new BigDecimal("999.00"), "Hack attempt");
        mockMvc.perform(put("/api/components/1/price")
                        .header("Authorization", "Bearer " + salesToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(priceReq)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/components/1/price-history")
                        .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void pricingEngineShouldCalculateExactPromptExampleTotal4680() throws Exception {
        Long steelFrameId = findComponentIdByCode("FRM-STL-26");
        Long gear21Id = findComponentIdByCode("GER-021-SH");
        Long premiumTyreId = findComponentIdByCode("TYR-PRM-26");
        Long discBrakeId = findComponentIdByCode("BRK-DSC-01");

        PricingCalculationRequest req = new PricingCalculationRequest(
                List.of(steelFrameId, gear21Id, premiumTyreId, discBrakeId));

        mockMvc.perform(post("/api/pricing/calculate")
                        .header("Authorization", "Bearer " + salesToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPrice").value(4680.0))
                .andExpect(jsonPath("$.validForSave").value(true))
                .andExpect(jsonPath("$.itemCount").value(4));
    }

    @Test
    void pricingEngineShouldRejectInactiveComponentAndIncompatibleFrameBrakes() throws Exception {
        Long inactiveFrameId = findComponentIdByCode("FRM-CLB-24");
        Long discOnlyFrameId = findComponentIdByCode("FRM-ALU-27");
        Long gear21Id = findComponentIdByCode("GER-021-SH");
        Long tyreId = findComponentIdByCode("TYR-PRM-26");
        Long rimBrakeId = findComponentIdByCode("BRK-VBR-01");

        // Inactive component rejection
        PricingCalculationRequest inactiveReq = new PricingCalculationRequest(List.of(inactiveFrameId));
        mockMvc.perform(post("/api/pricing/calculate")
                        .header("Authorization", "Bearer " + salesToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inactiveReq)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("INACTIVE")));

        // Incompatible DISC_ONLY frame + RIM brakes
        PricingCalculationRequest incompatibleReq = new PricingCalculationRequest(
                List.of(discOnlyFrameId, gear21Id, tyreId, rimBrakeId));
        mockMvc.perform(post("/api/pricing/calculate")
                        .header("Authorization", "Bearer " + salesToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(incompatibleReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.validForSave").value(false))
                .andExpect(jsonPath("$.validationMessages[0]", containsString("Incompatible")));
    }

    @Test
    void priceUpdatePreservesHistoryAndOldSavedConfigurationsRetainOriginalPrices() throws Exception {
        // 1. Admin creates a new test accessory component at ₹500
        ComponentCreateRequest createReq = new ComponentCreateRequest(
                "ACC-TST-99", "Test Alloy Carrier", ComponentType.ACCESSORY,
                "Rear luggage carrier", "UNIVERSAL", new BigDecimal("500.00"), "Launch price");

        MvcResult createRes = mockMvc.perform(post("/api/components")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isCreated())
                .andReturn();
        Long carrierId = objectMapper.readTree(createRes.getResponse().getContentAsString()).get("id").asLong();

        // 2. Salesperson saves a configuration using Steel Frame (2200) + 21S Gear (1700) + Tyre (230) + Disc (550) + Carrier (500) = ₹5,180
        Long frameId = findComponentIdByCode("FRM-STL-26");
        Long gearId = findComponentIdByCode("GER-021-SH");
        Long tyreId = findComponentIdByCode("TYR-PRM-26");
        Long brakeId = findComponentIdByCode("BRK-DSC-01");

        ConfigurationCreateRequest configReq = new ConfigurationCreateRequest(
                "Snapshot Test Bike",
                List.of(frameId, gearId, tyreId, brakeId, carrierId),
                "Testing price snapshot immutability"
        );

        MvcResult saveRes = mockMvc.perform(post("/api/configurations")
                        .header("Authorization", "Bearer " + salesToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(configReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalPrice").value(5180.0))
                .andReturn();
        Long configId = objectMapper.readTree(saveRes.getResponse().getContentAsString()).get("id").asLong();

        // 3. Admin updates carrier price from ₹500 -> ₹750
        PriceUpdateRequest priceUpdate = new PriceUpdateRequest(new BigDecimal("750.00"), "Supplier hike");
        mockMvc.perform(put("/api/components/" + carrierId + "/price")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(priceUpdate)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentPrice").value(750.0));

        // 4. Verify Price History has 2 entries: new ₹750 (current=true) and old ₹500 (current=false, effectiveTo != null)
        MvcResult historyRes = mockMvc.perform(get("/api/components/" + carrierId + "/price-history")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andReturn();
        JsonNode historyArray = objectMapper.readTree(historyRes.getResponse().getContentAsString());
        assertTrue(historyArray.get(0).get("current").asBoolean());
        assertEquals(0, new BigDecimal("750.00").compareTo(historyArray.get(0).get("price").decimalValue()));
        assertFalse(historyArray.get(1).get("current").asBoolean());
        assertFalse(historyArray.get(1).get("effectiveTo").isNull());

        // 5. Verify saved configuration STILL retains total ₹5,180 and carrier unitPrice ₹500
        mockMvc.perform(get("/api/configurations/" + configId)
                        .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPrice").value(5180.0))
                .andExpect(jsonPath("$.items[?(@.componentCode=='ACC-TST-99')].unitPrice").value(hasItem(500.0)))
                .andExpect(jsonPath("$.items[?(@.componentCode=='ACC-TST-99')].currentCatalogPrice").value(hasItem(750.0)))
                .andExpect(jsonPath("$.items[?(@.componentCode=='ACC-TST-99')].priceChangedSinceCreation").value(hasItem(true)));

        // 6. Verify admin can deactivate component
        ComponentStatusUpdateRequest statusReq = new ComponentStatusUpdateRequest(ComponentStatus.INACTIVE);
        mockMvc.perform(patch("/api/components/" + carrierId + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(statusReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INACTIVE"));
    }

    @Test
    void registrationAndAdminUserManagementWorkWithRoleRestrictions() throws Exception {
        // 1. Public self-registration creates a SALESPERSON account and returns a working JWT
        RegisterRequest regReq = new RegisterRequest("newsales", "newsales@herocycles.com", "New Sales", "Pass@123");
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(regReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.role").value("SALESPERSON"));

        // 2. Salesperson cannot access admin user management
        mockMvc.perform(get("/api/users")
                        .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());

        // 3. Admin creates an additional ADMIN user (e.g., admin1) and logs in with it
        UserCreateRequest createAdminReq = new UserCreateRequest(
                "admin1", "admin1@herocycles.com", "Second Admin", "Admin@1234", Role.ADMIN);
        MvcResult createRes = mockMvc.perform(post("/api/users")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createAdminReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("admin1"))
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andReturn();
        Long newAdminId = objectMapper.readTree(createRes.getResponse().getContentAsString()).get("id").asLong();

        String admin1Token = loginAndGetToken("admin1", "Admin@1234");
        assertNotNull(admin1Token);

        // 4. Admin can disable and re-enable another user
        mockMvc.perform(patch("/api/users/" + newAdminId + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UserStatusUpdateRequest(false))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));
    }

    private Long findComponentIdByCode(String code) throws Exception {
        MvcResult res = mockMvc.perform(get("/api/components")
                        .param("search", code)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode arr = objectMapper.readTree(res.getResponse().getContentAsString());
        for (JsonNode node : arr) {
            if (code.equals(node.get("componentCode").asText())) {
                return node.get("id").asLong();
            }
        }
        fail("Component not found for code: " + code);
        return -1L;
    }
}
