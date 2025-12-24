package com.poolmein.controller;

import com.poolmein.dto.BookingRequest;
import com.poolmein.model.Booking;
import com.poolmein.model.Trip;
import com.poolmein.model.User;
import com.poolmein.model.UserType;
import com.poolmein.service.BookingService;
import com.poolmein.service.TripService;
import com.poolmein.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = {
    "http://127.0.0.1:5500", 
    "http://localhost:5500", 
    "http://192.168.89.247:5500"  // Replace with your computer's IP address
}) // Ensuring CORS is enabled for frontend
public class BookingController {
    @Autowired
    private BookingService bookingService;

    @Autowired
    private UserService userService;

    @Autowired
    private TripService tripService;

    @PostMapping
    public ResponseEntity<?> createBooking(@RequestBody BookingRequest bookingRequest) {
        try {
            User user = userService.findByUserId(bookingRequest.getUserId());
            Trip trip = tripService.getTripById(bookingRequest.getTripId());

            if (user == null || trip == null) {
                return ResponseEntity.status(400).body("Invalid user or trip ID");
            }

            int maxSeats = 0;
            switch (trip.getCarType()) {
                case "Sedan":
                    maxSeats = 2;
                    break;
                case "Compact":
                    maxSeats = 3;
                    break;
                case "SUV":
                    maxSeats = 5;
                    break;
            }

            if (trip.getPassengers().size() >= maxSeats && user.getUserType() != UserType.DRIVER) {
                return ResponseEntity.status(400).body("No available seats");
            }

            Booking booking = new Booking();
            booking.setUser(user);
            booking.setTrip(trip);
            booking.setBookingTime(LocalDateTime.now());
          
            Booking createdBooking = bookingService.createBooking(booking);

            if (user.getUserType() == UserType.DRIVER) {
                // Update trip with driver's details
                trip.setDriverName(user.getName());
                trip.setDriverPhone(user.getPhone());
                trip.setCarName(user.getCarName());
                trip.setCarNumber(user.getCarNumber());
                trip.setDriverId(user.getId());
            }
            else {
                // Add user to passengers list
                trip.getPassengers().add(user.getName());
            }

          
            tripService.createTrip(trip); // Save the updated trip
       // Update the user's travel ID and save the user
       user.setTravelId(trip.getTravelId());
       userService.saveUser(user); 



            return ResponseEntity.ok(createdBooking);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Server error: " + e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<Booking>> getAllBookings() {
        List<Booking> bookings = bookingService.getAllBookings();
        return ResponseEntity.ok(bookings);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Booking> getBookingById(@PathVariable Long id) {
        Booking booking = bookingService.getBookingById(id);
        return ResponseEntity.ok(booking);
    }
}
