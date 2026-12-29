package com.slotsure;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.function.IntFunction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
class BookingServiceTest {
    @Autowired private BookingService service;
    @Autowired private JdbcTemplate jdbc;

    @BeforeEach
    void clearBookings() {
        jdbc.update("DELETE FROM bookings");
    }

    @Test
    void doesNotOverbook() throws InterruptedException {
        bookTogether(2, i -> new Candidate(i, "Candidate " + i)); // slot 2 has 1 seat

        assertEquals(1, service.find(2).bookedCount());
    }

    @Test
    void sameCandidateCannotBookTwice() throws InterruptedException {
        bookTogether(3, i -> new Candidate(1, "Candidate 1")); // slot 3 has 5 seats

        assertEquals(1, service.find(3).bookedCount());
    }

    private void bookTogether(int slotId, IntFunction<Candidate> candidateFor)
            throws InterruptedException {
        List<Callable<Boolean>> requests = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            Candidate candidate = candidateFor.apply(i);
            requests.add(() -> service.book(slotId, candidate));
        }

        var pool = Executors.newFixedThreadPool(100);
        pool.invokeAll(requests);
        pool.shutdown();
    }
}