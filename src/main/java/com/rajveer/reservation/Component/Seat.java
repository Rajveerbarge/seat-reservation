package com.rajveer.reservation.Component;

import java.time.Instant;

public class Seat {

    public String getSeatNo() {
        return seatNo;
    }

    private final String seatNo;

    public SeatStatus getStatus() {
        return status;
    }

//    public void setStatus(SeatStatus status) {
//        this.status = status;
//    }

    public Instant getHoldExpiresAt() {
        return holdExpiresAt;
    }


    private SeatStatus status = SeatStatus.AVAILABLE;

    public String getCustomerId() {
        return customerId;
    }


    private String customerId;
    private Instant holdExpiresAt;
    public Seat(String seatNo)
    {
        this.seatNo = seatNo;

    }


    private boolean isHoldExpired(Instant now){

        return this.status == SeatStatus.HELD && !now.isBefore(this.holdExpiresAt);


    }

    public synchronized SeatStatus getStatusAt(Instant now)
    {
        return isHoldExpired(now) ? SeatStatus.AVAILABLE : status;
    }

    public synchronized boolean hold(String customerId, Instant now)
    {

        if(customerId == null || customerId.isBlank())
        {
            return false;
        }
        if(this.status.equals(SeatStatus.AVAILABLE) || isHoldExpired(now))
        {
            holdExpiresAt = now.plusSeconds(300);
            this.status = SeatStatus.HELD;
            this.customerId = customerId;
            return true;
        }
        return false;
    }

    public synchronized boolean confirm(String customerId,Instant now)
    {
        if(this.status.equals(SeatStatus.HELD) && this.customerId.equals(customerId) && !isHoldExpired(now))

        {
            this.status = SeatStatus.BOOKED;
            return true;

        }
        return false;
    }

}
