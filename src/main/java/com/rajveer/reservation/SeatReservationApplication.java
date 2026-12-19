package com.rajveer.reservation;

import com.rajveer.reservation.Repository.SeatRepository;
import com.rajveer.reservation.Service.DatabaseSeatService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootApplication
public class SeatReservationApplication {

	public static void main(String[] args) {
		SpringApplication.run(SeatReservationApplication.class, args);
	}
    @Bean
    ApplicationRunner checkDatabase(JdbcTemplate jdbc) {
        return args -> System.out.println(
                "PostgreSQL check: " + jdbc.queryForObject("SELECT 1", Integer.class));


    }
    @Bean
    ApplicationRunner checkSeats(SeatRepository repository) {
        return args -> System.out.println(repository.findByShowId(1L));
    }



//    @Bean
//    ApplicationRunner checkHold(DatabaseSeatService service, JdbcTemplate jdbc) {
//        return args -> {
//            String sql = """
//                SELECT status, customer_id, hold_expires_at
//                FROM seats WHERE show_id = ? AND seat_no = ?
//                """;
//
//            System.out.println("C1: " + service.holdSeatInDB(999L, "EXPIRED_TEST", "C1"));
//            var afterC1 = jdbc.queryForMap(sql, 999L, "EXPIRED_TEST");
//
//            System.out.println("C2: " + service.holdSeatInDB(999L, "EXPIRED_TEST", "C2"));
//            var afterC2 = jdbc.queryForMap(sql, 999L, "EXPIRED_TEST");
//
//            System.out.println("Stored hold: " + afterC2);
//            System.out.println("Unchanged after C2: " + afterC1.equals(afterC2));
//        };
//    }


//    @Bean
//    ApplicationRunner checkConfirm(DatabaseSeatService service, JdbcTemplate jdbc) {
//        return args -> {
//            long showId = 999L;
//            String seatNo = "CONFIRM_TEST";
//            String sql = """
//                SELECT status, customer_id, hold_expires_at
//                FROM seats
//                WHERE show_id = ? AND seat_no = ?
//                """;
//
//            boolean held = service.holdSeatInDB(showId, seatNo, "C1");
//            System.out.println("C1 hold: " + held);
//            if (!held) {
//                throw new IllegalStateException("Start with an AVAILABLE test seat");
//            }
//
//            boolean wrongCustomer = service.confirmSeatInDB(seatNo, showId, "C2");
//            System.out.println("C2 confirm: " + wrongCustomer);
//            System.out.println("After C2: " + jdbc.queryForMap(sql, showId, seatNo));
//
//            boolean rightCustomer = service.confirmSeatInDB(seatNo, showId, "C1");
//            System.out.println("C1 confirm: " + rightCustomer);
//            System.out.println("After C1: " + jdbc.queryForMap(sql, showId, seatNo));
//        };
//    }
}
