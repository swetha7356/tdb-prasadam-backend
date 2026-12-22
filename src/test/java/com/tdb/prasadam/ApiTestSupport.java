package com.tdb.prasadam;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Shared setup for API tests: real H2 database, MockMvc and a fixed clock. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(FixedClockConfig.class)
public abstract class ApiTestSupport {

    protected static final String TOMORROW = FixedClockConfig.TODAY.plusDays(1).toString();

    @Autowired
    protected MockMvc mockMvc;

    protected long createItem(String templeCode, String name, String price, boolean active) throws Exception {
        return createItem(templeCode, name, price, active, null);
    }

    protected long createItem(String templeCode, String name, String price, boolean active, Integer dailyLimit)
            throws Exception {
        String body = """
                {"name": "%s", "price": %s, "active": %s, "dailyLimit": %s}
                """.formatted(name, price, active, dailyLimit);
        String json = mockMvc.perform(post("/temples/{code}/items", templeCode)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }

    protected ResultActions placeOrder(String json) throws Exception {
        return mockMvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    protected static String orderJson(String templeCode, String date, String linesJson) {
        return orderJson(templeCode, date, "9876543210", linesJson);
    }

    protected static String orderJson(String templeCode, String date, String phone, String linesJson) {
        return """
                {"templeCode": "%s", "devoteeName": "Ravi Kumar", "phone": "%s",
                 "collectionCounter": "Sannidhanam", "collectionDate": "%s", "lines": [%s]}
                """.formatted(templeCode, phone, date, linesJson);
    }

    /** Places an order that must succeed and returns its id. */
    protected long placeOrderId(String json) throws Exception {
        String response = placeOrder(json).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(response, "$.id")).longValue();
    }

    protected static String line(long itemId, int quantity) {
        return """
                {"itemId": %d, "quantity": %d}""".formatted(itemId, quantity);
    }
}
