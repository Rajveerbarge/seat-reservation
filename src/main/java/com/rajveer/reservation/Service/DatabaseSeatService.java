package com.rajveer.reservation.Service;


import com.rajveer.reservation.Component.SeatStatus;
import com.rajveer.reservation.Repository.SeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class DatabaseSeatService {

    private final SeatRepository repository;

    public DatabaseSeatService(SeatRepository repository)
    {
        this.repository = repository;
    }


    public List<SeatRepository.SeatRow> getSeats(long showId) {
        return repository.findByShowId(showId);
    }

    @Transactional
    public boolean holdSeatInDB(long showId,String seatNo,String customerId)
    {

        if (customerId == null || customerId.isBlank()) {
            return false;
        }
        Optional<SeatRepository.LockedSeatRow> result = repository.findForUpdate(showId,seatNo);


        if(result.isEmpty())
        {
            return false;
        }

        SeatRepository.LockedSeatRow seat = result.get();

        Instant now = Instant.now();

        boolean expiredHold = seat.status() == SeatStatus.HELD && seat.holdExpiresAt() != null && !now.isBefore(seat.holdExpiresAt());

        if(seat.status() != SeatStatus.AVAILABLE && !expiredHold)
        {
            return false;
        }

            int updated = repository.markHeld(showId,seatNo,customerId,now.plusSeconds(300));
            if(updated != 1)
            {
                throw new IllegalStateException("Expected to update exactly one seat");
            }
            return true;



    }


    @Transactional
    public boolean confirmSeatInDB(String seatNo,Long showId,String customerId)
    {
        if (customerId == null || customerId.isBlank()) {
            return false;
        }
        Optional<SeatRepository.LockedSeatRow> result = repository.findForUpdate(showId,seatNo);




        if(result.isEmpty())
        {
            return false;

        }

        SeatRepository.LockedSeatRow seat = result.get();

        Instant now = Instant.now();

        boolean canConfirm = seat.status() == SeatStatus.HELD
                && customerId.equals(seat.customerId())
                && seat.holdExpiresAt() != null
                && now.isBefore(seat.holdExpiresAt());
        if(canConfirm)
        {
            int updated = repository.markBooked(showId,seatNo,customerId);
            if(updated != 1)
            {
                throw new IllegalStateException("Expected to update exactly one seat");

            }
            return true;
        }
        return false;


    }
}
