package com.tdb.prasadam;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.tdb.prasadam.config.ClockConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class CancellationApiTest extends ApiTestSupport {

    @Autowired
    private MutableClock clock;

    @AfterEach
    void resetClock() {
        clock.setInstant(FixedClockConfig.NOW);
    }

    @Test
    void cancelFreesDailyLimitAndIsIdempotent() throws Exception {
        long aravana = createItem("CAN", "Aravana", "100.00", true, 5);
        long orderId = placeOrderId(orderJson("CAN", TOMORROW, line(aravana, 5)));
        placeOrder(orderJson("CAN", TOMORROW, line(aravana, 1)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("DAILY_LIMIT_EXCEEDED"));

        mockMvc.perform(post("/orders/{id}/cancel", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.cancelledAt").exists());

        placeOrder(orderJson("CAN", TOMORROW, line(aravana, 5)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/orders/{id}/cancel", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
        placeOrder(orderJson("CAN", TOMORROW, line(aravana, 1)))
                .andExpect(status().isConflict());
    }

    @Test
    void cannotCancelAfterCollectionDate() throws Exception {
        long appam = createItem("CAN", "Appam", "50.00", true);
        long orderId = placeOrderId(orderJson("CAN", TOMORROW, line(appam, 1)));

        clock.setInstant(FixedClockConfig.TODAY.plusDays(2).atStartOfDay(ClockConfig.IST).toInstant());

        mockMvc.perform(post("/orders/{id}/cancel", orderId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("COLLECTION_DATE_PASSED"));
        mockMvc.perform(post("/orders/{id}/cancel", 999_999))
                .andExpect(status().isNotFound());
    }
}
