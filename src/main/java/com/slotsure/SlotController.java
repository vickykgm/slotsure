package com.slotsure;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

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
public void book(@PathVariable("id") int id, @AuthenticationPrincipal Jwt user) {
    one(id); // gives 404 for an unknown slot
    int userId = Integer.parseInt(user.getSubject());
    if (!service.book(id, new Candidate(userId, user.getSubject()))) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "Booking not allowed");
    }
}
}