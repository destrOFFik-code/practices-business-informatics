package ru.edu.pr10;

import java.util.ArrayList;
import java.util.List;

public class BookingRepository {
    private final List<Booking> data = new ArrayList<>();

    public void save(Booking booking) {
        data.add(booking);
    }

    public List<Booking> findByRoom(String roomId) {
        return data.stream()
                .filter(booking -> booking.roomId().equals(roomId))
                .toList();
    }
}
