package com.trainbooking.api.service;

import com.trainbooking.api.model.Booking;
import com.trainbooking.api.model.Schedule;
import com.trainbooking.api.model.User;
import com.trainbooking.api.repository.BookingRepository;
import com.trainbooking.api.repository.ScheduleRepository;
import com.trainbooking.api.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public Booking createBooking(Long userId, Long scheduleId, Integer numberOfSeats) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new RuntimeException("Schedule not found"));

        if (schedule.getAvailableSeats() < numberOfSeats) {
            throw new RuntimeException("Not enough seats available");
        }

        // Deduct seats
        schedule.setAvailableSeats(schedule.getAvailableSeats() - numberOfSeats);
        scheduleRepository.save(schedule);

        // Create booking
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setSchedule(schedule);
        booking.setNumberOfSeats(numberOfSeats);
        booking.setTotalAmount(schedule.getFare() * numberOfSeats);
        booking.setStatus("CONFIRMED");
        booking.setBookingDate(LocalDateTime.now());
        booking.setPnr(UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        return bookingRepository.save(booking);
    }

    public List<Booking> getUserBookings(Long userId) {
        return bookingRepository.findByUserId(userId);
    }

    @Transactional
    public void cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (!booking.getStatus().equals("CONFIRMED")) {
            throw new RuntimeException("Booking is already cancelled");
        }

        Schedule schedule = booking.getSchedule();
        schedule.setAvailableSeats(schedule.getAvailableSeats() + booking.getNumberOfSeats());
        scheduleRepository.save(schedule);

        booking.setStatus("CANCELLED");
        bookingRepository.save(booking);
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    @Transactional
    public void deleteBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        if (booking.getStatus().equals("CONFIRMED")) {
            Schedule schedule = booking.getSchedule();
            schedule.setAvailableSeats(schedule.getAvailableSeats() + booking.getNumberOfSeats());
            scheduleRepository.save(schedule);
        }
        
        bookingRepository.delete(booking);
    }
}
