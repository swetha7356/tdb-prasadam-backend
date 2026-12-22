package com.tdb.prasadam;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Each test uses its own temple code, so orders from other tests in the shared database don't interfere. */
class OrderSearchApiTest extends ApiTestSupport {

    private static final String PHONE_A = "9876500001";
    private static final String PHONE_B = "9876500002";

    @Test
    void phoneSearchReturnsOnlyThatDevoteesOrders() throws Exception {
        long item = createItem("PHN", "Aravana", "100.00", true);
        long first = placeOrderId(orderJson("PHN", TOMORROW, PHONE_A, line(item, 1)));
        placeOrderId(orderJson("PHN", TOMORROW, PHONE_B, line(item, 1)));
        long second = placeOrderId(orderJson("PHN", TOMORROW, PHONE_A, line(item, 2)));

        mockMvc.perform(get("/temples/PHN/orders").param("phone", PHONE_A))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[0].id").value(first))
                .andExpect(jsonPath("$.content[1].id").value(second))
                .andExpect(jsonPath("$.content[?(@.phone != '" + PHONE_A + "')]").isEmpty());
    }

    @Test
    void pagesHaveNoRepeatsOrGaps() throws Exception {
        long item = createItem("PGE", "Appam", "50.00", true);
        List<Long> placed = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            placed.add(placeOrderId(orderJson("PGE", TOMORROW, line(item, 1))));
        }

        List<Long> page0 = idsOnPage(0, 2);
        List<Long> page1 = idsOnPage(1, 2);
        List<Long> page2 = idsOnPage(2, 2);

        assertThat(page0).hasSize(2);
        assertThat(page1).hasSize(2).doesNotContainAnyElementsOf(page0);
        assertThat(page2).hasSize(1);
        List<Long> allPages = new ArrayList<>(page0);
        allPages.addAll(page1);
        allPages.addAll(page2);
        assertThat(allPages).containsExactlyElementsOf(placed);

        mockMvc.perform(get("/temples/PGE/orders").param("page", "1").param("size", "2"))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.totalPages").value(3));
    }

    @Test
    void filtersByCollectionDateAndStatus() throws Exception {
        long item = createItem("FLT", "Payasam", "80.00", true);
        String dayAfter = FixedClockConfig.TODAY.plusDays(2).toString();
        long tomorrowOrder = placeOrderId(orderJson("FLT", TOMORROW, line(item, 1)));
        placeOrderId(orderJson("FLT", dayAfter, line(item, 1)));

        mockMvc.perform(get("/temples/FLT/orders").param("collectionDate", TOMORROW).param("status", "PLACED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(tomorrowOrder))
                .andExpect(jsonPath("$.content[0].collectionDate").value(TOMORROW));
    }

    @Test
    void invalidSearchParametersReturn400() throws Exception {
        mockMvc.perform(get("/temples/SBM/orders").param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_PARAMETER"));
        mockMvc.perform(get("/temples/SBM/orders").param("page", "-1"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/temples/SBM/orders").param("phone", "12345"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/temples/SBM/orders").param("status", "UNKNOWN"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_PARAMETER"));
        mockMvc.perform(get("/temples/sbm/orders"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_TEMPLE_CODE"));
    }

    private List<Long> idsOnPage(int page, int size) throws Exception {
        String json = mockMvc.perform(get("/temples/PGE/orders")
                        .param("page", String.valueOf(page)).param("size", String.valueOf(size)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        List<Number> ids = JsonPath.read(json, "$.content[*].id");
        return ids.stream().map(Number::longValue).toList();
    }
}
