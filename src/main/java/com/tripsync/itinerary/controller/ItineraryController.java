package com.tripsync.itinerary.controller;

import com.tripsync.itinerary.dto.*;
import com.tripsync.itinerary.service.ItineraryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/trips/{tripId}/itineraries")
public class ItineraryController {

    private final ItineraryService itineraryService;

    @PostMapping
    public ResponseEntity<ItineraryResponse> createItinerary(
            @PathVariable("tripId") Long tripId,
            Authentication authentication,
            @Valid @RequestBody CreateItineraryRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(itineraryService.createItinerary(
                        tripId,
                        authentication.getName(),
                        request
                ));
    }

    @GetMapping
    public List<ItineraryResponse> getAllItineraries(
            @PathVariable("tripId") Long tripId,
            Authentication authentication) {

        return itineraryService.getAllItinerary(
                tripId,
                authentication.getName()
        );
    }

    @GetMapping("/{itineraryId}")
    public ItineraryResponse getItinerary(
            @PathVariable("tripId") Long tripId,
            @PathVariable("itineraryId") Long itineraryId,
            Authentication authentication) {

        return itineraryService.getItinerary(
                tripId,
                itineraryId,
                authentication.getName()
        );
    }

    @PutMapping("/{itineraryId}")
    public ItineraryResponse updateItinerary(
            @PathVariable("tripId") Long tripId,
            @PathVariable("itineraryId") Long itineraryId,
            Authentication authentication,
            @Valid @RequestBody UpdateItineraryRequest request) {

        return itineraryService.updateItinerary(
                tripId,
                itineraryId,
                authentication.getName(),
                request
        );
    }

    @DeleteMapping("/{itineraryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteItinerary(
            @PathVariable("tripId") Long tripId,
            @PathVariable("itineraryId") Long itineraryId,
            Authentication authentication) {

        itineraryService.deleteItinerary(
                tripId,
                itineraryId,
                authentication.getName()
        );
    }

    // ================= ACTIVITY APIs =================

    @PostMapping("/{itineraryId}/activities")
    @ResponseStatus(HttpStatus.CREATED)
    public ActivityResponse createActivity(
            @PathVariable("tripId") Long tripId,
            @PathVariable("itineraryId") Long itineraryId,
            @Valid @RequestBody CreateActivityRequest request,
            Authentication authentication) {

        return itineraryService.createActivity(
                tripId,
                itineraryId,
                authentication.getName(),
                request
        );
    }

    @GetMapping("/{itineraryId}/activities")
    public List<ActivityResponse> getAllActivities(
            @PathVariable("tripId") Long tripId,
            @PathVariable("itineraryId") Long itineraryId,
            Authentication authentication) {

        return itineraryService.getActivities(
                tripId,
                itineraryId,
                authentication.getName()
        );
    }

    @PutMapping("/{itineraryId}/activities/{activityId}")
    public ActivityResponse updateActivity(
            @PathVariable("tripId") Long tripId,
            @PathVariable("itineraryId") Long itineraryId,
            @PathVariable("activityId") Long activityId,
            @Valid @RequestBody UpdateActivityRequest request,
            Authentication authentication) {

        return itineraryService.updateActivity(
                tripId,
                itineraryId,
                activityId,
                authentication.getName(),
                request
        );
    }

    @DeleteMapping("/{itineraryId}/activities/{activityId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteActivity(
            @PathVariable("tripId") Long tripId,
            @PathVariable("itineraryId") Long itineraryId,
            @PathVariable("activityId") Long activityId,
            Authentication authentication) {

        itineraryService.deleteActivity(
                tripId,
                itineraryId,
                activityId,
                authentication.getName()
        );
    }
}