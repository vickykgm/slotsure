package com.slotsure;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.function.IntFunction;
import org.junit.jupiter.api.Test;

class BookingServiceTest {
    private final BookingService service = new BookingService();

    @Test
    void doesNotOverbook() throws InterruptedException {
        Slot slot = new Slot(1, 1);

        bookTogether(slot, i -> new Candidate(i, "Candidate " + i));

        assertEquals(1, slot.getBookedCount());
    }

    @Test
    void sameCandidateCannotBookTwice() throws InterruptedException {
        Slot slot = new Slot(1, 5);

        bookTogether(slot, i -> new Candidate(1, "Candidate 1"));

        assertEquals(1, slot.getBookedCount());
    }

    // sends 100 booking requests at the same time
    private void bookTogether(Slot slot, IntFunction<Candidate> candidateFor)
            throws InterruptedException {
        List<Callable<Boolean>> requests = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            Candidate candidate = candidateFor.apply(i);
            requests.add(() -> service.book(slot, candidate));
        }

        var pool = Executors.newFixedThreadPool(100);
        pool.invokeAll(requests);
        pool.shutdown();
    }
}