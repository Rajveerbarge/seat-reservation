package com.rajveer.reservation.Service;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SeatServiceConcurrencyTest {

    @Test
    void onlyOneCustomerCanHoldA1() throws Exception {
        SeatService service = new SeatService();
        Instant now = Instant.parse("2026-12-16T10:00:00Z");

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        try {
            Future<Boolean> c1 = pool.submit(() -> {
                ready.countDown();
                start.await();
                return service.holdSeat("A1", "C1", now);
            });

            Future<Boolean> c2 = pool.submit(() -> {
                ready.countDown();
                start.await();
                return service.holdSeat("A1", "C2", now);
            });

            assertTrue(ready.await(5, TimeUnit.SECONDS),
                    "Both workers should reach the starting gate");
            start.countDown();

            boolean c1Held = c1.get(5, TimeUnit.SECONDS);
            boolean c2Held = c2.get(5, TimeUnit.SECONDS);
            int successfulHolds = (c1Held ? 1 : 0) + (c2Held ? 1 : 0);

            assertEquals(1, successfulHolds, "Exactly one customer should hold A1");
        } finally {
            pool.shutdownNow();
        }
    }
}