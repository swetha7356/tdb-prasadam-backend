package com.tdb.prasadam;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.tdb.prasadam.entity.OrderStatus;
import com.tdb.prasadam.repository.OrderRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** Not @Transactional on purpose: every request must commit on its own, as it would in production. */
class DailyLimitApiTest extends ApiTestSupport {

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void orderOverDailyLimitIsRejected() throws Exception {
        long aravana = createItem("LMT", "Aravana", "100.00", true, 5);
        placeOrderId(orderJson("LMT", TOMORROW, line(aravana, 4)));

        placeOrder(orderJson("LMT", TOMORROW, line(aravana, 2)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("DAILY_LIMIT_EXCEEDED"));

        placeOrder(orderJson("LMT", TOMORROW, line(aravana, 1)))
                .andExpect(status().isCreated());

        String dayAfter = FixedClockConfig.TODAY.plusDays(2).toString();
        placeOrder(orderJson("LMT", dayAfter, line(aravana, 5)))
                .andExpect(status().isCreated());
    }

    @Test
    void limitHoldsUnderSimultaneousOrders() throws Exception {
        long aravana = createItem("CNC", "Aravana", "100.00", true, 5);
        String order = orderJson("CNC", TOMORROW, line(aravana, 1));
        int requests = 20;

        ExecutorService pool = Executors.newFixedThreadPool(requests);
        CountDownLatch startGate = new CountDownLatch(1);
        List<Future<Integer>> results = new ArrayList<>();
        try {
            for (int i = 0; i < requests; i++) {
                results.add(pool.submit(() -> {
                    startGate.await();
                    return placeOrder(order).andReturn().getResponse().getStatus();
                }));
            }
            startGate.countDown();

            List<Integer> statuses = new ArrayList<>();
            for (Future<Integer> result : results) {
                statuses.add(result.get());
            }
            assertThat(statuses).filteredOn(s -> s == 201).hasSize(5);
            assertThat(statuses).filteredOn(s -> s == 409).hasSize(15);
        } finally {
            pool.shutdownNow();
        }

        long ordered = orderRepository.sumQuantity(aravana, LocalDate.parse(TOMORROW), OrderStatus.PLACED);
        assertThat(ordered).isEqualTo(5);
    }
}
