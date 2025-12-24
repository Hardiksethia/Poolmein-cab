package com.poolmein.service;

import com.poolmein.model.Trip;
import com.poolmein.model.User;
import com.poolmein.repository.TripRepository;
import com.poolmein.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TripService {

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private UserRepository userRepository;

    public Trip createTrip(Trip trip) {
        return tripRepository.save(trip);
    }

    public Trip findByTravelId(String travelId) {
        return tripRepository.findByTravelId(travelId);
    }

    public List<Trip> getAllTrips() {
        return tripRepository.findAll();
    }

    public Trip getTripById(Long id) {
        return tripRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Trip not found"));
    }
      
    public void saveTrip(Trip trip) {
        tripRepository.save(trip);
    }

    public User assignTravelIdToUser(String userId, String travelId) {
        User user = userRepository.findByUserId(userId);
        if (user == null) {
            throw new RuntimeException("User not found");
        }
        user.setTravelId(travelId);
        return userRepository.save(user);
    }

    public List<Trip> findByUserId(String userId) {
        return tripRepository.findByUserId(userId);
    }

    public List<Trip> findByIds(List<Long> ids) {
        return tripRepository.findAllById(ids);
    }
   
    public List<Trip> getFilteredTrips(String startingPoint, String destination, String date) {
        List<Trip> trips = tripRepository.findAll();

        System.out.println("Filtering trips with params: startingPoint=" + startingPoint + ", destination=" + destination + ", date=" + date);

        if (startingPoint != null && !startingPoint.isEmpty()) {
            trips = trips.stream()
                .filter(trip -> {
                    System.out.println("Checking startingPoint: " + trip.getStartingPoint().toLowerCase() + " contains " + startingPoint.toLowerCase());
                    return trip.getStartingPoint().toLowerCase().contains(startingPoint.toLowerCase());
                })
                .collect(Collectors.toList());
        }

        if (destination != null && !destination.isEmpty()) {
            trips = trips.stream()
                .filter(trip -> {
                    System.out.println("Checking destination: " + trip.getDestination().toLowerCase() + " contains " + destination.toLowerCase());
                    return trip.getDestination().toLowerCase().contains(destination.toLowerCase());
                })
                .collect(Collectors.toList());
        }

        if (date != null && !date.isEmpty()) {
            LocalDate filterDate = LocalDate.parse(date);
            trips = trips.stream()
                .filter(trip -> {
                    System.out.println("Checking date: " + trip.getDate() + " equals " + filterDate);
                    return trip.getDate().equals(filterDate);
                })
                .collect(Collectors.toList());
        }

        System.out.println("Filtered trips: " + trips);
        return trips;
    }
}