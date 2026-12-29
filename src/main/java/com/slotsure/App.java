package com.slotsure;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;

public class App {
    public static void main(String[] args) throws InterruptedException {
        Slot slot = new Slot(1, 5); // id 1, only ONE seat
        BookingService service = new BookingService();

        List<Callable<Boolean>> requests = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            Candidate candidate = new Candidate(1, "Candidate 1");
            requests.add(() -> service.book(slot, candidate));
        }

        var pool = Executors.newFixedThreadPool(100);
        pool.invokeAll(requests); // 100 people try to book together
        pool.shutdown();

        System.out.println("Capacity: " + slot.getCapacity());
        System.out.println("Booked:   " + slot.getBookedCount());
    }
}