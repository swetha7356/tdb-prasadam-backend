package com.tdb.prasadam;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class ItemApiTest extends ApiTestSupport {

    @Test
    void itemCanBeCreatedListedAndDeactivated() throws Exception {
        long id = createItem("KDL", "Unniyappam", "40.00", true);

        mockMvc.perform(get("/temples/KDL/items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Unniyappam"));

        mockMvc.perform(put("/items/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Unniyappam\", \"price\": 45.50, \"active\": false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(45.5))
                .andExpect(jsonPath("$.active").value(false));

        mockMvc.perform(put("/items/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Unniyappam\", \"price\": 50}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        mockMvc.perform(get("/items/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(50.0))
                .andExpect(jsonPath("$.active").value(false));
    }

    @Test
    void invalidItemIsRejected() throws Exception {
        mockMvc.perform(post("/temples/SBM/items").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"\", \"price\": 0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.details.length()").value(2));

        mockMvc.perform(get("/temples/sbm-1/items"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_TEMPLE_CODE"));

        mockMvc.perform(get("/items/{id}", 999_999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("ITEM_NOT_FOUND"));
    }
}
