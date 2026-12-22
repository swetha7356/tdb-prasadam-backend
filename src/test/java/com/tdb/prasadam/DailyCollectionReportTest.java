package com.tdb.prasadam;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.tdb.prasadam.config.ClockConfig;
import com.tdb.prasadam.dto.DailyCollectionReport;
import com.tdb.prasadam.dto.ItemCollection;
import com.tdb.prasadam.service.ReportService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** Each test uses its own temple code so other tests' orders don't change the totals. */
class DailyCollectionReportTest extends ApiTestSupport {

    @Autowired
    private MutableClock clock;

    @Autowired
    private ReportService reportService;

    @AfterEach
    void resetClock() {
        clock.setInstant(FixedClockConfig.NOW);
    }

    @Test
    void cancelledOrderIsNotCounted() throws Exception {
        long aravana = createItem("RPC", "Aravana", "100.00", true);
        placeOrderId(orderJson("RPC", TOMORROW, line(aravana, 2)));
        long cancelled = placeOrderId(orderJson("RPC", TOMORROW, line(aravana, 3)));
        mockMvc.perform(post("/orders/{id}/cancel", cancelled)).andExpect(status().isOk());

        mockMvc.perform(get("/temples/RPC/reports/daily-collection").param("date", FixedClockConfig.TODAY.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderCount").value(1))
                .andExpect(jsonPath("$.totalAmount").value(200.0))
                .andExpect(jsonPath("$.items[0].itemName").value("Aravana"))
                .andExpect(jsonPath("$.items[0].quantity").value(2));
    }

    @Test
    void orderAt0015IstCountsOnThatDate() throws Exception {
        long appam = createItem("RPT", "Appam", "50.00", true);
        LocalDate day = FixedClockConfig.TODAY.plusDays(1);
        // 00:15 IST on 23 Dec is still 22 Dec (18:45) in UTC
        clock.setInstant(ZonedDateTime.of(2026, 12, 23, 0, 15, 0, 0, ClockConfig.IST).toInstant());
        placeOrderId(orderJson("RPT", day.toString(), line(appam, 1)));

        assertThat(reportService.dailyCollection("RPT", day).orderCount()).isEqualTo(1);
        assertThat(reportService.dailyCollection("RPT", day.minusDays(1)).orderCount()).isZero();
    }

    @Test
    void totalEqualsSumOfItemTotalsToThePaisa() throws Exception {
        long payasam = createItem("RPS", "Payasam", "33.33", true);
        long appam = createItem("RPS", "Appam", "0.10", true);
        long aravana = createItem("RPS", "Aravana", "99.99", true);
        placeOrderId(orderJson("RPS", TOMORROW, line(payasam, 3) + "," + line(appam, 7)));
        placeOrderId(orderJson("RPS", TOMORROW, line(payasam, 1) + "," + line(aravana, 1)));

        DailyCollectionReport report = reportService.dailyCollection("RPS", FixedClockConfig.TODAY);

        BigDecimal sumOfItems = report.items().stream().map(ItemCollection::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertThat(report.totalAmount()).isEqualByComparingTo(sumOfItems);
        // 4 x 33.33 + 7 x 0.10 + 1 x 99.99 = 133.32 + 0.70 + 99.99 = 234.01
        assertThat(report.totalAmount()).isEqualByComparingTo("234.01");
        assertThat(report.items()).extracting(ItemCollection::quantity).containsExactly(4L, 7L, 1L);
    }

    @Test
    void invalidReportRequestsReturn400() throws Exception {
        mockMvc.perform(get("/temples/RPS/reports/daily-collection"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("MISSING_PARAMETER"));
        mockMvc.perform(get("/temples/rps/reports/daily-collection").param("date", "2026-12-22"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_TEMPLE_CODE"));
    }
}
