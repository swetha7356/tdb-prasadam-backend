package com.tdb.prasadam;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.tdb.prasadam.repository.OrderRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class OrderApiTest extends ApiTestSupport {

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void orderTotalIsComputedOnServer() throws Exception {
        long aravana = createItem("SBM", "Aravana", "100.00", true);
        long appam = createItem("SBM", "Appam", "50.00", true);

        String json = placeOrder(orderJson("SBM", TOMORROW, line(aravana, 2) + "," + line(appam, 1)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalAmount").value(250.0))
                .andExpect(jsonPath("$.status").value("PLACED"))
                .andExpect(jsonPath("$.lines.length()").value(2))
                .andReturn().getResponse().getContentAsString();

        long orderId = ((Number) JsonPath.read(json, "$.id")).longValue();
        BigDecimal stored = orderRepository.findById(orderId).orElseThrow().getTotalAmount();
        assertThat(stored).isEqualByComparingTo("250.00");

        mockMvc.perform(get("/orders/{id}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAmount").value(250.0))
                .andExpect(jsonPath("$.collectionCounter").value("Sannidhanam"));
    }

    @Test
    void orderForInactiveItemIsRejected() throws Exception {
        long payasam = createItem("SBM", "Payasam", "80.00", false);

        placeOrder(orderJson("SBM", TOMORROW, line(payasam, 1)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("ITEM_INACTIVE"))
                .andExpect(jsonPath("$.path").value("/orders"));
    }

    @Test
    void invalidOrderReturnsValidationErrors() throws Exception {
        String json = """
                {"templeCode": "sbm", "devoteeName": "", "phone": "12345",
                 "collectionCounter": "Pamba", "collectionDate": "%s", "lines": []}
                """.formatted(TOMORROW);

        placeOrder(json)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.details[?(@.field == 'phone')]").exists())
                .andExpect(jsonPath("$.details[?(@.field == 'lines')]").exists())
                .andExpect(jsonPath("$.details[?(@.field == 'templeCode')]").exists());
    }

    @Test
    void collectionDateInThePastIsRejected() throws Exception {
        long aravana = createItem("SBM", "Aravana", "100.00", true);
        String yesterday = FixedClockConfig.TODAY.minusDays(1).toString();

        placeOrder(orderJson("SBM", yesterday, line(aravana, 1)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("COLLECTION_DATE_IN_PAST"));
    }

    @Test
    void sameItemTwiceInOneOrderIsRejected() throws Exception {
        long aravana = createItem("SBM", "Aravana", "100.00", true);

        placeOrder(orderJson("SBM", TOMORROW, line(aravana, 1) + "," + line(aravana, 2)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("DUPLICATE_ITEM"));
    }

    @Test
    void itemOfAnotherTempleIsRejected() throws Exception {
        long otherTempleItem = createItem("GVR", "Palpayasam", "60.00", true);

        placeOrder(orderJson("SBM", TOMORROW, line(otherTempleItem, 1)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("ITEM_NOT_IN_TEMPLE"));
    }

    @Test
    void unknownItemAndOrderReturn404() throws Exception {
        placeOrder(orderJson("SBM", TOMORROW, line(999_999, 1)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("ITEM_NOT_FOUND"));

        mockMvc.perform(get("/orders/{id}", 999_999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("ORDER_NOT_FOUND"));
    }

    @Test
    void malformedJsonAndBadIdUseTheSameErrorFormat() throws Exception {
        placeOrder("{not json")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("MALFORMED_REQUEST"));

        mockMvc.perform(get("/orders/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_PARAMETER"));
    }
}
