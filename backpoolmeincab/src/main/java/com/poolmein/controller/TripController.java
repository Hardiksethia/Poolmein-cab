package com.poolmein.controller;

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

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/trips")
@CrossOrigin(origins = {
    "http://127.0.0.1:5500", 
    "http://localhost:5500", 
    "http://192.168.89.247:5500"  // Replace with your computer's IP address
}) // Ensuring CORS is enabled for frontend
public class TripController {

    @Autowired
    private TripService tripService;

    @Autowired
    private UserService userService;

    @Autowired
    private BookingService bookingService;

    @PostMapping
    public ResponseEntity<Trip> createTrip(@RequestBody Trip trip) {
        User hostUser = userService.findByUserId(trip.getUserId());

        if (hostUser == null) {
            throw new RuntimeException("Host user not found");
        }

        trip.setHostName(hostUser.getName());
        trip.setHostPhone(hostUser.getPhone());
        trip.setTravelId(generateTravelId());
        trip.setOtp(generateOtp());

        // Assign a driver to the trip if the host is a student
        if (hostUser.getUserType() == UserType.DRIVER) {
            
            trip.setDriverName(hostUser.getName());
            trip.setDriverPhone(hostUser.getPhone());
            trip.setCarName(hostUser.getCarName());
            trip.setCarNumber(hostUser.getCarNumber());
        } 
            // Add the host to the passengers list if the host is a student or faculty
            if (hostUser.getUserType() == UserType.STUDENT || hostUser.getUserType() == UserType.FACULTY) {
                trip.getPassengers().add(hostUser.getName());
            }

        trip.setTravelId(generateTravelId());
        trip.setOtp(generateOtp());
        Trip createdTrip = tripService.createTrip(trip);

        // Assign travelId to the host user
        hostUser.setTravelId(trip.getTravelId());
        userService.saveUser(hostUser);

        return ResponseEntity.ok(createdTrip);
    }

    

    @GetMapping
    public ResponseEntity<List<Trip>> getAllTrips() {
        List<Trip> trips = tripService.getAllTrips();
        return ResponseEntity.ok(trips);
    }

    @CrossOrigin(origins = {
        "http://127.0.0.1:5500", 
        "http://localhost:5500", 
        "http://192.168.89.247:5500"  // Replace with your computer's IP address
    }) // Ensuring CORS is enabled for frontend
    @GetMapping("/history/{id}")
    public ResponseEntity<List<Trip>> getUserHistory(@PathVariable Long id,@RequestParam String userId) {
        User user = userService.getUserById(id);
        if (user == null) {
            return ResponseEntity.status(404).body(null);
        }

        // Fetch hosted trips
        List<Trip> hostedTrips = tripService.findByUserId(userId);

        // Fetch booked trips
     // Fetch booked trips
     List<Booking> bookings = bookingService.findByUserId(id);
     List<Long> bookedTripIds = bookings.stream().map(booking -> booking.getTrip().getId()).collect(Collectors.toList());
     List<Trip> bookedTrips = tripService.findByIds(bookedTripIds);

        // Combine both lists
        List<Trip> allTrips = new ArrayList<>();
        allTrips.addAll(hostedTrips);
        allTrips.addAll(bookedTrips);

        return ResponseEntity.ok(allTrips);
    }

    @GetMapping("/host")
    public ResponseEntity<Trip> getHostTrip(@RequestParam String userId) {
        User currentUser = userService.findByUserId(userId);

        if (currentUser.getTravelId() == null) {
            return ResponseEntity.notFound().build();
        }

        Trip trip = tripService.findByTravelId(currentUser.getTravelId());
        if (trip == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(trip);
    }
    
    @CrossOrigin(origins = {
        "http://127.0.0.1:5500", 
        "http://localhost:5500", 
        "http://192.168.89.247:5500"  // Replace with your computer's IP address
    }) 
    @GetMapping("/available")
    public ResponseEntity<List<Trip>> getAvailableTrips(
        @RequestParam(required = false) String startingPoint,
        @RequestParam(required = false) String destination,
        @RequestParam(required = false) String date) {

        System.out.println("Params: startingPoint=" + startingPoint + ", destination=" + destination + ", date=" + date);
        
        List<Trip> trips = tripService.getFilteredTrips(startingPoint, destination, date);
        System.out.println("Filtered trips: " + trips);
        return ResponseEntity.ok(trips);
    }

    
    
    
    @GetMapping("/details")
    public ResponseEntity<Trip> getTripDetails(@RequestParam String userId) {
        User user = userService.findByUserId(userId);
        if (user == null || user.getTravelId() == null) {
            return ResponseEntity.status(404).body(null);
        }

        Trip trip = tripService.findByTravelId(user.getTravelId());
        if (trip == null) {
            return ResponseEntity.status(404).body(null);
        }

        return ResponseEntity.ok(trip);
    }

    private String generateTravelId() {
        return "POOL-" + generateOtp();
    }

    private String generateOtp() {
        return String.valueOf((int) (Math.random() * 900) + 1000);
    }
}
