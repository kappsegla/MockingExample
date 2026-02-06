package com.example;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BookingSystem.cancelBooking")
class BookingSystemCancelBookingTest {

    @Mock TimeProvider timeProvider;
    @Mock RoomRepository roomRepository;
    @Mock NotificationService notificationService;

    private BookingSystem sut() {
        return new BookingSystem(timeProvider, roomRepository, notificationService);
    }

    private static LocalDateTime t(int hour) {
        return LocalDateTime.of(2030, 1, 1, hour, 0, 0);
    }

    static Stream<String> notFoundIds() {
        return Stream.of("", "   ", "MISSING");
    }

    @Test
    @DisplayName("validering: bookingId är null")
    void throwsIfNullId() {
        assertThatThrownBy(() -> sut().cancelBooking(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("kan inte vara null");
    }

    @ParameterizedTest(name = "returnerar false när bookingId=\"{0}\" inte hittas")
    @MethodSource("notFoundIds")
    @DisplayName("misslyckat scenario: bokningen hittas inte")
    void returnsFalseWhenNotFound(String bookingId) {
        when(roomRepository.findAll()).thenReturn(List.of(new Room("R1", "Rum 1")));

        boolean result = sut().cancelBooking(bookingId);

        assertThat(result).isFalse();
        verify(roomRepository, never()).save(any());
        verifyNoInteractions(notificationService);
    }

    @Test
    @DisplayName("misslyckat scenario: kan inte avboka om bokningen redan startat")
    void throwsIfAlreadyStarted() {
        when(timeProvider.getCurrentTime()).thenReturn(t(10));

        Room room = new Room("R1", "Rum 1");
        room.addBooking(new Booking("B1", "R1", t(9), t(11)));

        when(roomRepository.findAll()).thenReturn(List.of(room));

        assertThatThrownBy(() -> sut().cancelBooking("B1"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Kan inte avboka");

        verify(roomRepository, never()).save(any());
        verifyNoInteractions(notificationService);
    }
    @Test
    @DisplayName("lyckat scenario: tar bort bokning, sparar och notifierar")
    void cancelsSuccessfully() throws Exception {
        when(timeProvider.getCurrentTime()).thenReturn(t(10));

        Room room = new Room("R1", "Rum 1");
        room.addBooking(new Booking("B1", "R1", t(11), t(12)));

        when(roomRepository.findAll()).thenReturn(List.of(room));

        boolean result = sut().cancelBooking("B1");

        assertThat(result).isTrue();
        assertThat(room.hasBooking("B1")).isFalse();
        verify(roomRepository).save(eq(room));
        verify(notificationService).sendCancellationConfirmation(any(Booking.class));
    }

    @Test
    @DisplayName("lyckat scenario: returnerar true även om notifiering misslyckas")
    void stillReturnsTrueWhenCancellationNotificationFails() throws Exception {
        when(timeProvider.getCurrentTime()).thenReturn(t(10));

        Room room = new Room("R1", "Rum 1");
        room.addBooking(new Booking("B1", "R1", t(11), t(12)));

        when(roomRepository.findAll()).thenReturn(List.of(room));

        doThrow(new NotificationException("sms nere"))
                .when(notificationService).sendCancellationConfirmation(any(Booking.class));

        boolean result = sut().cancelBooking("B1");

        assertThat(result).isTrue();
        verify(roomRepository).save(eq(room));
    }
}
