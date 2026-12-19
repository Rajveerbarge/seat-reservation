package com.rajveer.reservation.Controller;

import java.util.UUID;
import java.util.concurrent.TimeUnit;
import com.rajveer.reservation.Service.DatabaseSeatService;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class SeatBookingIntegrationTest {
    @Autowired WebApplicationContext context;
    @Autowired JdbcTemplate jdbc;
    @Autowired DatabaseSeatService databaseSeats;

    @Test
    void wrongCustomerCannotConfirmHeldSeat() throws Exception {
        MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).build();
        long showId = 999L;
        String seatNo = "TEST-" + UUID.randomUUID();
        String seatsUrl = "/shows/" + showId + "/seats";
        String seatUrl = seatsUrl + "/" + seatNo;

        jdbc.update("INSERT INTO seats (show_id, seat_no, status) VALUES (?, ?, 'AVAILABLE')",
                showId, seatNo);

        try {
            mvc.perform(post(seatUrl + "/hold")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"customerId\":\"C1\"}"))
                    .andExpect(status().isNoContent());

            mvc.perform(post(seatUrl + "/confirm")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"customerId\":\"C1\"}"))
                    .andExpect(status().isNoContent());

            mvc.perform(get(seatsUrl))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[?(@.seatNo == '" + seatNo + "')].status")
                            .value(org.hamcrest.Matchers.contains("BOOKED")));
        } finally {
            jdbc.update("DELETE FROM seats WHERE show_id = ? AND seat_no = ?", showId, seatNo);
        }
    }



    @Test
    void onlyOneCustomerCanHoldTheSameSeat() throws Exception {
        long showId = 999L;
        String seatNo = "RACE-" + UUID.randomUUID();
        jdbc.update("INSERT INTO seats (show_id, seat_no, status) VALUES (?, ?, 'AVAILABLE')",
                showId, seatNo);

        var ready = new CountDownLatch(2);
        var start = new CountDownLatch(1);
        var pool = Executors.newFixedThreadPool(2);

        try {
            var c1 = pool.submit(() -> {
                ready.countDown();
                start.await();
                return databaseSeats.holdSeatInDB(showId, seatNo, "C1");
            });
            var c2 = pool.submit(() -> {
                ready.countDown();
                start.await();
                return databaseSeats.holdSeatInDB(showId, seatNo, "C2");
            });

            assertTrue(ready.await(5, TimeUnit.SECONDS), "Both workers should be ready");
            start.countDown();

            boolean c1Won = c1.get(10, TimeUnit.SECONDS);
            boolean c2Won = c2.get(10, TimeUnit.SECONDS);
            assertTrue(c1Won ^ c2Won, "Exactly one hold should succeed");

            var row = jdbc.queryForMap(
                    "SELECT status, customer_id FROM seats WHERE show_id = ? AND seat_no = ?",
                    showId, seatNo);
            assertEquals("HELD", row.get("status"));
            assertEquals(c1Won ? "C1" : "C2", row.get("customer_id"));
        } finally {
            pool.shutdownNow();
            if (pool.awaitTermination(10, TimeUnit.SECONDS)) {
                jdbc.update("DELETE FROM seats WHERE show_id = ? AND seat_no = ?", showId, seatNo);
            }
        }
    }
}