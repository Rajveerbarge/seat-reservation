package com.rajveer.reservation.Repository;

import com.rajveer.reservation.Component.SeatStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

@Repository
public class SeatRepository {
    private final JdbcTemplate jdbc;

    public SeatRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public int markHeld(long showId, String seatNo, String customerId, Instant holdExpiresAt) {

        return jdbc.update("""
            UPDATE seats
            SET status = 'HELD',
                customer_id = ?,
                hold_expires_at = ?
            WHERE show_id = ? AND seat_no = ?
            """,
                customerId,
                holdExpiresAt.atOffset(ZoneOffset.UTC),
                showId,
                seatNo);
    }

    public int markBooked(Long showId, String seatNo, String customerId) {

        return jdbc.update("""
            UPDATE seats
            SET status = 'BOOKED',
                hold_expires_at = NULL
            WHERE show_id = ?
              AND seat_no = ?
              AND customer_id = ?
              AND status = 'HELD'
            """, showId, seatNo, customerId);

    }

    public record SeatRow(String seatNo, SeatStatus status) {}

    public List<SeatRow> findByShowId(long showId) {
        return jdbc.query("""
            SELECT seat_no,
                   CASE
                       WHEN status = 'HELD' AND hold_expires_at <= CURRENT_TIMESTAMP
                           THEN 'AVAILABLE'
                       ELSE status
                   END AS status
            FROM seats
            WHERE show_id = ?
            ORDER BY seat_no
            """,
                (rs, rowNum) -> new SeatRow(
                        rs.getString("seat_no"),
                        SeatStatus.valueOf(rs.getString("status"))),
                showId);
    }
    public record LockedSeatRow(
            String seatNo,
            SeatStatus status,
            String customerId,
            Instant holdExpiresAt
    ) {}

    public Optional<LockedSeatRow> findForUpdate(long showId, String seatNo) {
        return jdbc.query("""
            SELECT seat_no, status, customer_id, hold_expires_at
            FROM seats
            WHERE show_id = ? AND seat_no = ?
            FOR UPDATE
            """,
                (rs, rowNum) -> {
                    OffsetDateTime expiry = rs.getObject(
                            "hold_expires_at", OffsetDateTime.class);

                    return new LockedSeatRow(
                            rs.getString("seat_no"),
                            SeatStatus.valueOf(rs.getString("status")),
                            rs.getString("customer_id"),
                            expiry == null ? null : expiry.toInstant());
                },
                showId, seatNo).stream().findFirst();
    }

}