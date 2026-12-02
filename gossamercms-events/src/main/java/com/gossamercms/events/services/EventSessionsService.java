package com.gossamercms.events.services;

import com.gossamercms.events.data.EventSessionLocationsDbService;
import com.gossamercms.events.data.EventSessionsDbService;
import com.gossamercms.events.dtos.EventDto;
import com.gossamercms.events.dtos.EventSessionDto;
import com.gossamercms.events.dtos.EventSessionLocationDto;
import com.gossamercms.events.dtos.requests.AdminEventSessionRequest;
import com.gossamercms.events.dtos.requests.EventLocationRequest;
import com.gossamercms.events.dtos.responses.AdminEventSessionResponse;
import com.gossamercms.events.dtos.responses.EventSessionResponse;
import com.gossamercms.mvc.annotations.ModuleService;
import com.gossamercms.mvc.jwt.CurrentJwtUser;
import lombok.RequiredArgsConstructor;
import java.util.Map;


@ModuleService
@RequiredArgsConstructor
public class EventSessionsService {

    private final EventSessionsDbService eventSessionsDbService;
    private final EventSessionLocationsDbService eventSessionLocationsDbService;

    public EventSessionResponse create(CurrentJwtUser jwtUser, EventDto event, AdminEventSessionRequest request) {
        EventSessionDto eventSession = eventSessionsDbService.create(jwtUser.getUserContextId(),
                EventSessionDto.builder()
                        .description(request.getDescription())
                        .eventId(event.getId())
                        .title(request.getTitle())
                        .startAt(request.getStartAt())
                        .endAt(request.getEndAt())
                        .sortOrder(request.getSortOrder())
                        .status(request.getStatus())
                        .timezone(request.getTimezone())
                        .build());
        EventSessionLocationDto sessionLocation = null;
        if(request.getLocation() != null) {
            sessionLocation = eventSessionLocationsDbService.create(jwtUser.getUserContextId(),
                    EventSessionLocationDto.builder()
                            .address1(request.getLocation().getAddress1())
                            .address2(request.getLocation().getAddress2())
                            .city(request.getLocation().getCity())
                            .stateProvince(request.getLocation().getStateProvince())
                            .postalCode(request.getLocation().getPostalCode())
                            .countryCode(request.getLocation().getCountryCode())
                            .eventId(event.getId())
                            .sessionId(eventSession.getId())
                            .instructions(request.getLocation().getInstructions())
                            .latitude(request.getLocation().getLatitude())
                            .longitude(request.getLocation().getLongitude())
                            .locationType(request.getLocation().getLocationType())
                            .name(request.getLocation().getName())
                            .onlineUrl(request.getLocation().getOnlineUrl())
                            .build());
        }

        return EventSessionResponse.builder()
                .id(eventSession.getId())
                .eventId(eventSession.getEventId())
                .location(sessionLocation)
                .title(eventSession.getTitle())
                .description(eventSession.getDescription())
                .startAt(eventSession.getStartAt())
                .endAt(eventSession.getEndAt())
                .timezone(eventSession.getTimezone())
                .sortOrder(eventSession.getSortOrder())
                .status(eventSession.getStatus())
                .build();
    }

    public AdminEventSessionResponse getEventSession(EventSessionDto session) {
        EventSessionLocationDto sessionLocation = eventSessionLocationsDbService.getOrNull(
                    Map.of("sessionId", session.getId(),
                            "eventId", session.getEventId())
            );


        return AdminEventSessionResponse.builder()
                .id(session.getId())
                .eventId(session.getEventId())
                .location(sessionLocation)
                .title(session.getTitle())
                .description(session.getDescription())
                .startAt(session.getStartAt())
                .endAt(session.getEndAt())
                .timezone(session.getTimezone())
                .sortOrder(session.getSortOrder())
                .status(session.getStatus())
                .build();
    }

    public EventSessionResponse update(CurrentJwtUser jwtUser, EventSessionDto eventSession, AdminEventSessionRequest request) {
        EventSessionDto updatedSession = eventSessionsDbService.updateById(jwtUser.getUserContextId(),
                EventSessionDto.builder()
                        .description(request.getDescription())
                        .title(request.getTitle())
                        .startAt(request.getStartAt())
                        .endAt(request.getEndAt())
                        .sortOrder(request.getSortOrder())
                        .status(request.getStatus())
                        .timezone(request.getTimezone())
                        .build(),
                eventSession.getId());

        EventSessionLocationDto sessionLocation = saveLocation(jwtUser, updatedSession, request.getLocation());

        return EventSessionResponse.builder()
                .id(updatedSession.getId())
                .eventId(updatedSession.getEventId())
                .location(sessionLocation)
                .title(updatedSession.getTitle())
                .description(updatedSession.getDescription())
                .startAt(updatedSession.getStartAt())
                .endAt(updatedSession.getEndAt())
                .timezone(updatedSession.getTimezone())
                .sortOrder(updatedSession.getSortOrder())
                .status(updatedSession.getStatus())
                .build();
    }

    private EventSessionLocationDto saveLocation(CurrentJwtUser jwtUser, EventSessionDto eventSession, EventLocationRequest requestLocation) {

        EventSessionLocationDto sessionLocation = eventSessionLocationsDbService.getOrNull(Map.of("sessionId", eventSession.getId(), "eventId", eventSession.getEventId()));
        if(sessionLocation != null) {
            sessionLocation = eventSessionLocationsDbService.updateById(jwtUser.getUserContextId(),
                    EventSessionLocationDto.builder()
                            .address1(requestLocation.getAddress1())
                            .address2(requestLocation.getAddress2())
                            .city(requestLocation.getCity())
                            .stateProvince(requestLocation.getStateProvince())
                            .postalCode(requestLocation.getPostalCode())
                            .countryCode(requestLocation.getCountryCode())
                            .eventId(eventSession.getEventId())
                            .sessionId(eventSession.getId())
                            .instructions(requestLocation.getInstructions())
                            .latitude(requestLocation.getLatitude())
                            .longitude(requestLocation.getLongitude())
                            .locationType(requestLocation.getLocationType())
                            .name(requestLocation.getName())
                            .onlineUrl(requestLocation.getOnlineUrl())
                            .build(),
                    sessionLocation.getId()
            );
        } else {
            sessionLocation = eventSessionLocationsDbService.create(jwtUser.getUserContextId(),
                    EventSessionLocationDto.builder()
                            .address1(requestLocation.getAddress1())
                            .address2(requestLocation.getAddress2())
                            .city(requestLocation.getCity())
                            .stateProvince(requestLocation.getStateProvince())
                            .postalCode(requestLocation.getPostalCode())
                            .countryCode(requestLocation.getCountryCode())
                            .eventId(eventSession.getEventId())
                            .sessionId(eventSession.getId())
                            .instructions(requestLocation.getInstructions())
                            .latitude(requestLocation.getLatitude())
                            .longitude(requestLocation.getLongitude())
                            .locationType(requestLocation.getLocationType())
                            .name(requestLocation.getName())
                            .onlineUrl(requestLocation.getOnlineUrl())
                            .build());
        }

        return sessionLocation;
    }
}

