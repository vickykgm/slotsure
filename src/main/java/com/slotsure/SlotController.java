package com.slotsure;

import java.util.Collection;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/slots")
public class SlotController {
    private final BookingService service;

    // id -> slot
    private final Map<Integer, Slot> slots = Map.of(
            1, new Slot(1, 2),
            2, new Slot(2, 1),
            3, new Slot(3, 5));

    public SlotController(BookingService service) {
        this.service = service;
    }

    @GetMapping
    public Collection<Slot> all() {
        return slots.values();
    }

    @GetMapping("/{id}")
    public Slot one(@PathVariable("id") int id) {
        return find(id);
    }

    @PostMapping("/{id}/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    public void book(@PathVariable("id") int id, @RequestBody Candidate candidate)
            throws InterruptedException {
        if (!service.book(find(id), candidate)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Booking not allowed");
        }
    }

    private Slot find(int id) {
        Slot slot = slots.get(id);
        if (slot == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Slot not found");
        }
        return slot;
    }
}