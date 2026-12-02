package com.gossamercms.events.data;

import com.gossamercms.events.dtos.EventDto;
import com.gossamercms.mvc.data.DataSourceAdapter;
import com.gossamercms.mvc.data.DataSourceManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@EnabledIfEnvironmentVariable(named = "EVENTS_TEST_POSTGRES_URL", matches = ".+")
class EventSessionsPostgresTest {
    @Test
    void returnsOneActiveSessionLocationAndEventLocations() {
        String url = System.getenv("EVENTS_TEST_POSTGRES_URL");
        String user = System.getenv("EVENTS_TEST_POSTGRES_USER");
        String password = System.getenv("EVENTS_TEST_POSTGRES_PASSWORD");
        String schema = "session_test_" + UUID.randomUUID().toString().replace("-", "");
        var admin = new JdbcTemplate(new DriverManagerDataSource(url, user, password));
        admin.execute("CREATE SCHEMA " + schema);
        try {
            String scopedUrl = url + (url.contains("?") ? "&" : "?") + "currentSchema=" + schema;
            var source = new DriverManagerDataSource(scopedUrl, user, password);
            var jdbc = new JdbcTemplate(source);
            jdbc.execute("""
                    CREATE TABLE events (id UUID PRIMARY KEY, title TEXT, "startAt" TIMESTAMP,
                    "endAt" TIMESTAMP, timezone TEXT)
                    """);
            jdbc.execute("""
                    CREATE TABLE event_ticket_types (id UUID PRIMARY KEY, "eventId" UUID, "sessionId" UUID,
                    name TEXT, status TEXT, currency TEXT, "quantityAvailable" INTEGER,
                    "quantityReserved" INTEGER, price DECIMAL, "quantitySold" INTEGER)
                    """);
            jdbc.execute("""
                    CREATE TABLE event_sessions (id UUID PRIMARY KEY, "eventId" UUID, title TEXT,
                    "startAt" TIMESTAMP, "endAt" TIMESTAMP, timezone TEXT, "sortOrder" INTEGER)
                    """);
            jdbc.execute("""
                    CREATE TABLE event_locations (id UUID PRIMARY KEY, "eventId" UUID, name TEXT, "createdAt" TIMESTAMP)
                    """);
            jdbc.execute("""
                    CREATE TABLE event_session_locations (id UUID PRIMARY KEY, "eventId" UUID, "sessionId" UUID,
                    name TEXT, city TEXT, "createdAt" TIMESTAMP, "deletedAt" TIMESTAMP)
                    """);
            UUID eventId = UUID.randomUUID();
            UUID sessionId = UUID.randomUUID();
            UUID noLocationSessionId = UUID.randomUUID();
            UUID locationId = UUID.randomUUID();
            UUID venueId = UUID.randomUUID();
            UUID ticketId = UUID.randomUUID();
            jdbc.update("INSERT INTO events (id, title) VALUES (?, 'Event')", eventId);
            jdbc.update("""
                    INSERT INTO event_sessions (id, "eventId", title, "startAt", "sortOrder")
                    VALUES (?, ?, 'Opening', '2026-01-02 12:00:00', 1), (?, ?, 'Online', NULL, 2)
                    """, sessionId, eventId, noLocationSessionId, eventId);
            jdbc.update("INSERT INTO event_locations (id, \"eventId\", name) VALUES (?, ?, 'Venue')", venueId, eventId);
            jdbc.update("""
                    INSERT INTO event_session_locations (id, "eventId", "sessionId", name, city, "createdAt")
                    VALUES (?, ?, ?, 'Hall', 'Toronto', '2026-01-01 10:00:00')
                    """, locationId, eventId, sessionId);
            jdbc.update("""
                    INSERT INTO event_session_locations (id, "eventId", "sessionId", name, "deletedAt")
                    VALUES (?, ?, ?, 'Old Hall', CURRENT_TIMESTAMP)
                    """, UUID.randomUUID(), eventId, sessionId);
            jdbc.update("""
                    INSERT INTO event_ticket_types (id, "eventId", "sessionId", name, price)
                    VALUES (?, ?, ?, 'Session ticket', 10)
                    """, ticketId, eventId, sessionId);
            var adapter = mock(DataSourceAdapter.class);
            var manager = mock(DataSourceManager.class);
            when(manager.get(anyString())).thenReturn(adapter);
            when(adapter.getNamedParameterJdbcTemplate()).thenReturn(new NamedParameterJdbcTemplate(source));
            var service = new EventSessionsDbService(manager);
            var event = EventDto.builder().id(eventId).build();

            var result = service.getFullDetails(event);
            assertEquals(venueId, result.getEventLocations().getFirst().id());
            assertTrue(result.getEventTicketTypes().isEmpty());
            assertEquals(2, result.getEventSessions().size());
            var session = result.getEventSessions().getFirst();
            assertEquals(sessionId, session.id());
            assertNotNull(session.startAt());
            assertEquals(locationId, session.eventSessionLocation().id());
            assertEquals(sessionId, session.eventSessionLocation().sessionId());
            assertEquals("Toronto", session.eventSessionLocation().city());
            assertEquals(ticketId, session.eventTicketTypes().getFirst().id());
            assertNull(result.getEventSessions().get(1).eventSessionLocation());
            assertTrue(result.getEventSessions().get(1).eventTicketTypes().isEmpty());

            jdbc.update("""
                    INSERT INTO event_session_locations (id, "eventId", "sessionId", name)
                    VALUES (?, ?, ?, 'Duplicate')
                    """, UUID.randomUUID(), eventId, sessionId);
            assertThrows(DataAccessException.class, () -> service.getFullDetails(event));
        } finally {
            admin.execute("DROP SCHEMA " + schema + " CASCADE");
        }
    }
}
