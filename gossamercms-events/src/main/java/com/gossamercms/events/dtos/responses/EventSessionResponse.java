package com.gossamercms.events.dtos.responses;

import com.gossamercms.events.dtos.EventSessionLocationDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EventSessionResponse {
    private UUID id;
    private UUID eventId;
    private EventSessionLocationDto location;
    private String title;
    private String description;
    private Instant startAt;
    private Instant endAt;
    private String timezone;
    private Integer sortOrder;
    private String status;
}
