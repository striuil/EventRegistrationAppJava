package org.striuil.eventregistrationappjava.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.striuil.eventregistrationappjava.model.Event;
import org.striuil.eventregistrationappjava.service.EventService;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventApiController {

    private final EventService eventService;

    public EventApiController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public List<EventSummaryResponse> listEvents(@RequestParam(required = false) String keyword,
                                                 @RequestParam(required = false) Long categoryId) {
        return eventService.browseEvents(keyword, categoryId).stream()
                .map(this::toSummaryResponse)
                .toList();
    }

    @GetMapping("/{id:[0-9]+}")
    public ResponseEntity<EventSummaryResponse> getEvent(@PathVariable Long id) {
        Event event = eventService.getEventDetails(id);
        return ResponseEntity.ok(toSummaryResponse(event));
    }

    private EventSummaryResponse toSummaryResponse(Event event) {
        String categoryName = event.getCategory() != null ? event.getCategory().getName() : null;
        String organizerName = event.getOrganizer() != null ? event.getOrganizer().getUsername() : null;
        return new EventSummaryResponse(
                event.getId(),
                event.getName(),
                event.getDescription(),
                event.getLocation(),
                event.getStartTime(),
                event.getEndTime(),
                event.getRegistrationDeadline(),
                event.getCapacity(),
                event.getStatus(),
                categoryName,
                organizerName
        );
    }

    public record EventSummaryResponse(
            Long id,
            String name,
            String description,
            String location,
            Instant startTime,
            Instant endTime,
            Instant registrationDeadline,
            Integer capacity,
            String status,
            String category,
            String organizer
    ) {}
}
