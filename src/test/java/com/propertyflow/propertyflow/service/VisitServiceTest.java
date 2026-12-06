package com.propertyflow.propertyflow.service;

import com.propertyflow.propertyflow.exception.PropertyUnavailableException;
import com.propertyflow.propertyflow.exception.ResourceNotFoundException;
import com.propertyflow.propertyflow.exception.VisitConflictException;
import com.propertyflow.propertyflow.model.Client;
import com.propertyflow.propertyflow.model.NotificationType;
import com.propertyflow.propertyflow.model.Property;
import com.propertyflow.propertyflow.model.PropertyStatus;
import com.propertyflow.propertyflow.model.User;
import com.propertyflow.propertyflow.model.Visit;
import com.propertyflow.propertyflow.repository.LeadRepository;
import com.propertyflow.propertyflow.repository.PropertyRepository;
import com.propertyflow.propertyflow.repository.VisitRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class VisitServiceTest {

    private VisitRepository visitRepository;
    private PropertyRepository propertyRepository;
    private ClientService clientService;
    private NotificationService notificationService;
    private VisitService service;

    private User actor;
    private Property property;
    private Client client;
    private LocalDateTime start;
    private LocalDateTime end;

    @BeforeEach
    void setUp() {
        visitRepository = mock(VisitRepository.class);
        propertyRepository = mock(PropertyRepository.class);
        LeadRepository leadRepository = mock(LeadRepository.class);
        clientService = mock(ClientService.class);
        notificationService = mock(NotificationService.class);
        service = new VisitService(visitRepository, propertyRepository, leadRepository,
                clientService, notificationService);

        actor = mock(User.class);
        when(actor.getId()).thenReturn(1L);

        property = mock(Property.class);
        when(property.isAvailable()).thenReturn(true);
        when(property.getStatus()).thenReturn(PropertyStatus.AVAILABLE);
        when(property.getTitle()).thenReturn("8 Marla plot in DHA 2");
        when(property.getAgent()).thenReturn(actor);
        when(propertyRepository.findById(10L)).thenReturn(Optional.of(property));

        client = mock(Client.class);
        when(client.getFullName()).thenReturn("Mina");
        when(clientService.findById(5L, actor)).thenReturn(client);

        when(visitRepository.save(any(Visit.class))).thenAnswer(call -> call.getArgument(0));

        start = LocalDateTime.now().plusDays(2).withHour(10).withMinute(0).withSecond(0).withNano(0);
        end = start.plusHours(1);
    }

    private Visit existingVisit() {
        Visit clash = mock(Visit.class);
        when(clash.getStartTime()).thenReturn(start);
        when(clash.getEndTime()).thenReturn(end);
        return clash;
    }

    @Test
    void booksVisitWhenTheSlotIsFree() {
        Visit visit = service.book(10L, 5L, start, end, "first viewing", actor);

        assertNotNull(visit);
        verify(visitRepository).save(any(Visit.class));
        verify(notificationService).publish(eq(actor), eq(NotificationType.VISIT), anyString(), eq("/visits"));
    }

    @Test
    void refusesVisitThatOverlapsAnotherVisitOfTheSameAgent() {
        Visit clash = existingVisit();
        when(visitRepository.findAgentConflicts(any(), any(), any(), any()))
                .thenReturn(List.of(clash));

        VisitConflictException error = assertThrows(VisitConflictException.class,
                () -> service.book(10L, 5L, start, end, null, actor));

        assertTrue(error.getMessage().contains("This agent"));
        verify(visitRepository, never()).save(any(Visit.class));
    }

    @Test
    void refusesVisitThatOverlapsAnotherVisitOnTheSameProperty() {
        Visit clash = existingVisit();
        when(visitRepository.findPropertyConflicts(any(), any(), any(), any()))
                .thenReturn(List.of(clash));

        VisitConflictException error = assertThrows(VisitConflictException.class,
                () -> service.book(10L, 5L, start, end, null, actor));

        assertTrue(error.getMessage().contains("This property"));
        verify(visitRepository, never()).save(any(Visit.class));
    }

    @Test
    void refusesVisitOnAPropertyThatIsNotAvailable() {
        when(property.isAvailable()).thenReturn(false);
        when(property.getStatus()).thenReturn(PropertyStatus.RESERVED);

        assertThrows(PropertyUnavailableException.class,
                () -> service.book(10L, 5L, start, end, null, actor));

        verify(visitRepository, never()).save(any(Visit.class));
    }

    @Test
    void refusesVisitOnAPropertyOwnedByAnotherAgent() {
        User owner = mock(User.class);
        when(owner.getId()).thenReturn(2L);
        when(property.getAgent()).thenReturn(owner);

        assertThrows(AccessDeniedException.class,
                () -> service.book(10L, 5L, start, end, null, actor));

        verify(visitRepository, never()).save(any(Visit.class));
    }

    @Test
    void reportsMissingPropertyAsNotFound() {
        assertThrows(ResourceNotFoundException.class,
                () -> service.book(99L, 5L, start, end, null, actor));
    }
}