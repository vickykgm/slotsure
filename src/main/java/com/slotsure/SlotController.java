package com.slotsure;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class SlotController {
    private final BookingService service;
    private final Slot slot = new Slot(1, 2); // one slot, two seats

    public SlotController(BookingService service) {
        this.service = service;
    }

    @GetMapping("/slots/1")
    public Slot view() {
        return slot;
    }

    @PostMapping("/slots/1/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    public void book(@RequestBody Candidate candidate) throws InterruptedException {
        if (!service.book(slot, candidate)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Booking not allowed");
        }
    }
}