package com.slotsure;
import org.springframework.stereotype.Service;  
@Service                                          
public class BookingService {
    public boolean book(Slot slot, Candidate candidate) throws InterruptedException {
        synchronized (slot) {
            if (!slot.hasSpace()) {
                return false;
            }
            if (slot.hasBooked(candidate.id())) {
                return false;
            }
            Thread.sleep(50); // simulates a slow database call
            slot.add(new Booking(slot.getId(), candidate.id()));
            return true;
        }
    }
}