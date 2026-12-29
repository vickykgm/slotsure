package com.slotsure;


import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Slot {
    private final int id;
    private final int capacity;
    private final List<Booking> bookings = new CopyOnWriteArrayList<>();

    public Slot(int id, int capacity) {
        this.id = id;
        this.capacity = capacity;
    }

    public int getId() { return id; }
    public int getCapacity() { return capacity; }
    public int getBookedCount() { return bookings.size(); }
    public boolean hasSpace() { return bookings.size() < capacity; }
    public void add(Booking booking) { bookings.add(booking); }
    public boolean hasBooked(int candidateId) {
    return bookings.stream().anyMatch(b -> b.candidateId() == candidateId);
}
}

