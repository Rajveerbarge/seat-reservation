package com.rajveer.reservation.Service;


import com.rajveer.reservation.Component.Seat;
import com.rajveer.reservation.Component.SeatStatus;
import com.rajveer.reservation.Repository.SeatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class SeatService {




    public List<Seat> getList() {
        return list;
    }

    private final List<Seat> list = List.of(new Seat("A1"),new Seat("A2"));

    public boolean holdSeat(String seatNo,String customerId,Instant now)
    {
        for(Seat seat : getList())
        {
            if(seat.getSeatNo().equals(seatNo))
            {
                return seat.hold(customerId, now);

            }
        }
        return false;
    }


    public boolean confirmS(String seatNo,String CustomerId,Instant now)
    {
        for(Seat seat : getList())
        {
            if(seat.getSeatNo().equals(seatNo))
            {
                return seat.confirm(CustomerId,now);
            }
        }
        return false;
    }








}
