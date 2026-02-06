package com.example;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BookingSystem.bookRoom")
class BookingSystemBookRoomTest {

    @Mock TimeProvider timeProvider;
    @Mock RoomRepository roomRepository;
    @Mock NotificationService notificationService;

    @Captor ArgumentCaptor<Booking> bookingCaptor;

    private BookingSystem sut() {
        return new BookingSystem(timeProvider, roomRepository, notificationService);
    }

    private static LocalDateTime t(int hour) {
        return LocalDateTime.of(2030, 1, 1, hour, 0, 0);
    }

    static Stream<NullArgs> nullArgs() {
        var now = t(10);
        return Stream.of(
                new NullArgs(null, now.plusHours(1), now.plusHours(2), "roomId=null"),
                new NullArgs("R1", null, now.plusHours(2), "startTime=null"),
                new NullArgs("R1", now.plusHours(1), null, "endTime=null")
        );
    }

    @ParameterizedTest(name = "kastar IllegalArgumentException när {3}")
    @MethodSource("nullArgs")
    @DisplayName("validering: null-argument")
    void throwsIfAnyArgIsNull(NullArgs args) {
        assertThatThrownBy(() -> sut().bookRoom(args.roomId, args.start, args.end))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Bokning kräver");

        verifyNoInteractions(timeProvider);
        verifyNoInteractions(roomRepository);
        verifyNoInteractions(notificationService);
    }

    @Test
    @DisplayName("validering: starttid i dåtid")
    void throwsIfStartIsInPast() {
        when(timeProvider.getCurrentTime()).thenReturn(t(10));

        assertThatThrownBy(() -> sut().bookRoom("R1", t(9), t(11)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("dåtid");

        verifyNoInteractions(roomRepository);
        verifyNoInteractions(notificationService);
    }

    @Test
    @DisplayName("validering: sluttid före starttid")
    void throwsIfEndBeforeStart() {
        when(timeProvider.getCurrentTime()).thenReturn(t(10));

        assertThatThrownBy(() -> sut().bookRoom("R1", t(12), t(11)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Sluttid");

        verifyNoInteractions(roomRepository);
        verifyNoInteractions(notificationService);
    }

    @Test
    @DisplayName("misslyckat scenario: rummet saknas")
    void throwsIfRoomDoesNotExist() {
        when(timeProvider.getCurrentTime()).thenReturn(t(10));
        when(roomRepository.findById("R404")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sut().bookRoom("R404", t(11), t(12)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("existerar inte");

        verify(roomRepository, never()).save(any());
        verifyNoInteractions(notificationService);
    }

    @Test
    @DisplayName("misslyckat scenario: rummet är inte tillgängligt")
    void returnsFalseIfNotAvailable() {
        when(timeProvider.getCurrentTime()).thenReturn(t(10));

        Room room = new Room("R1", "Rum 1");
        room.addBooking(new Booking("B1", "R1", t(11), t(12)));

        when(roomRepository.findById("R1")).thenReturn(Optional.of(room));

        boolean result = sut().bookRoom("R1", t(11), t(12));

        assertThat(result).isFalse();
        verify(roomRepository, never()).save(any());
        verifyNoInteractions(notificationService);
    }

    @Test
    @DisplayName("lyckat scenario: bokning skapas, sparas och notifiering skickas")
    void returnsTrueAndSavesAndNotifiesOnSuccess() throws Exception {
        when(timeProvider.getCurrentTime()).thenReturn(t(10));

        Room room = new Room("R1", "Rum 1");
        when(roomRepository.findById("R1")).thenReturn(Optional.of(room));

        boolean result = sut().bookRoom("R1", t(11), t(12));

        assertThat(result).isTrue();

        verify(roomRepository).save(eq(room));
        verify(notificationService).sendBookingConfirmation(bookingCaptor.capture());

        Booking created = bookingCaptor.getValue();
        assertThat(created.getId()).isNotBlank();
        assertThat(created.getRoomId()).isEqualTo("R1");
        assertThat(created.getStartTime()).isEqualTo(t(11));
        assertThat(created.getEndTime()).isEqualTo(t(12));
        assertThat(room.hasBooking(created.getId())).isTrue();
    }

    @Test
    @DisplayName("lyckat scenario: returnerar true även om notifiering misslyckas")
    void stillSucceedsWhenNotificationFails() throws Exception {
        when(timeProvider.getCurrentTime()).thenReturn(t(10));

        Room room = new Room("R1", "Rum 1");
        when(roomRepository.findById("R1")).thenReturn(Optional.of(room));

        doThrow(new NotificationException("mail nere"))
                .when(notificationService).sendBookingConfirmation(any(Booking.class));

        boolean result = sut().bookRoom("R1", t(11), t(12));

        assertThat(result).isTrue();
        verify(roomRepository).save(eq(room));
    }

    record NullArgs(String roomId, LocalDateTime start, LocalDateTime end, String label) {
    }
}
