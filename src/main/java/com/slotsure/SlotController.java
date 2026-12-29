package com.slotsure;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/slots")
public class SlotController {
    private final BookingService service;

    public SlotController(BookingService service) {
        this.service = service;
    }

    @GetMapping
    public List<Slot> all() {
        return service.all();
    }

    @GetMapping("/{id}")
    public Slot one(@PathVariable("id") int id) {
        Slot slot = service.find(id);
        if (slot == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Slot not found");
        }
        return slot;
    }

    @PostMapping("/{id}/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    public void book(@PathVariable("id") int id, @RequestBody Candidate candidate) {
        one(id); // gives 404 for an unknown slot
        if (!service.book(id, candidate)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Booking not allowed");
        }
    }
}