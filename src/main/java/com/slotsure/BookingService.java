package com.slotsure;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {
    private static final String SELECT_SLOTS = """
            SELECT s.id, s.capacity, COUNT(b.candidate_id) AS booked
            FROM slots s LEFT JOIN bookings b ON b.slot_id = s.id
            """;

    private final JdbcTemplate jdbc;

    public BookingService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Slot> all() {
        return query(SELECT_SLOTS + " GROUP BY s.id ORDER BY s.id");
    }

    public Slot find(int id) {
        List<Slot> found = query(SELECT_SLOTS + " WHERE s.id = ? GROUP BY s.id", id);
        return found.isEmpty() ? null : found.get(0);
    }

    @Transactional
    public boolean book(int slotId, Candidate candidate) {
        // lock this slot's row until the booking is finished
        jdbc.queryForList("SELECT id FROM slots WHERE id = ? FOR UPDATE", slotId);

        Slot slot = find(slotId);
        if (slot == null || slot.bookedCount() >= slot.capacity()) {
            return false;
        }

        // returns 0 if this candidate already booked
        int added = jdbc.update(
                "INSERT INTO bookings VALUES (?, ?) ON CONFLICT DO NOTHING",
                slotId, candidate.id());
        return added == 1;
    }

    private List<Slot> query(String sql, Object... args) {
        return jdbc.query(sql, (rs, row) -> new Slot(
                rs.getInt("id"), rs.getInt("capacity"), rs.getInt("booked")), args);
    }
}