//package com.rajveer.reservation.Controller;
//
//import com.rajveer.reservation.Service.SeatService;
//import org.junit.jupiter.api.Test;
//import org.springframework.http.MediaType;
//import org.springframework.test.web.servlet.MockMvc;
//import org.springframework.test.web.servlet.setup.MockMvcBuilders;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
//
//class SeatControllerTest {
//
//    @Test
//    void c1CanHoldA1() throws Exception {
//        MockMvc mvc = MockMvcBuilders.standaloneSetup(
//                new SeatController(new SeatService())
//        ).build();
//
//        mvc.perform(post("/shows/1/seats/A1/hold")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content("{\"customerId\":\"C1\"}"))
//                .andExpect(status().isNoContent());
//
//
//
//        // C2 does not own the hold, so confirmation should fail.
//        mvc.perform(post("/shows/1/seats/A1/confirm")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content("{\"customerId\":\"C2\"}"))
//                .andExpect(status().isConflict()); // 409
//
//        mvc.perform(get("/shows/1/seats"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$[0].status").value("HELD"));
//
//// C1 owns the hold, so confirmation should succeed.
//        mvc.perform(post("/shows/1/seats/A1/confirm")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content("{\"customerId\":\"C1\"}"))
//                .andExpect(status().isNoContent()); // 204
//
//        mvc.perform(get("/shows/1/seats"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$[0].status").value("BOOKED"))
//                .andExpect(jsonPath("$[1].status").value("AVAILABLE"));
//    }
//}