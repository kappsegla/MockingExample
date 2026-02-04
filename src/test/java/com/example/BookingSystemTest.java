package com.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingSystemTest {

    @Mock TimeProvider timeProvider;
    @Mock RoomRepository roomRepository;
    @Mock NotificationService notificationService;

    @InjectMocks BookingSystem bookingSystem;

    private Room room;
    private static final String ROOM_ID = "1";

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 2,3, 12, 0);
    private static final LocalDateTime VALID_START_TIME = NOW.plusDays(1);
    private static final LocalDateTime VALID_END_TIME = VALID_START_TIME.plusDays(1);

    @BeforeEach
    void startup(){
        lenient().when(timeProvider.getCurrentTime()).thenReturn(NOW);

        room = new Room(ROOM_ID, "Conference Room 1");
    }

    @Test
    void createBookingForValidInputParameters() {
        when(roomRepository.findById(ROOM_ID)).thenReturn(Optional.of(room));

        assertThat(bookingSystem.bookRoom(ROOM_ID, VALID_START_TIME, VALID_END_TIME)).isTrue();
    }

    @Test
    void bookingFailsIfRoomIsUnavailable() {
        when(roomRepository.findById(ROOM_ID)).thenReturn(Optional.of(room));

        bookingSystem.bookRoom(ROOM_ID, VALID_START_TIME, VALID_END_TIME);

        assertThat(bookingSystem.bookRoom(ROOM_ID, VALID_START_TIME, VALID_END_TIME)).isFalse();
    }

    @Test
    void returnAvailableRooms() {
        when(roomRepository.findAll()).thenReturn(List.of(room));

        assertThat(bookingSystem.getAvailableRooms(VALID_START_TIME, VALID_END_TIME))
                .hasSize(1)
                .containsOnly(room);

    }

    /**
     * Create "Mock" booking in order to maintain single line of responsibility.
     * If test fails it is because the cancellation failed - not because the booking failed.
     */
    @Test
    void cancelExistingBooking() {
        String bookingId = "1";

        Booking booking = mock(Booking.class);
        when(booking.getId()).thenReturn(bookingId);
        when(booking.getStartTime()).thenReturn(VALID_START_TIME);
        room.addBooking(booking);

        when(roomRepository.findAll()).thenReturn(List.of(room));

        assertThat(bookingSystem.cancelBooking(bookingId)).isTrue();
        verify(roomRepository).save(room);
    }

    @ParameterizedTest
    @MethodSource("provideTimeValuesAsNull")
    void bookRoomShouldThrowExceptionWhenTimeVariablesAreNull(LocalDateTime startTime, LocalDateTime endTime) {
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> bookingSystem.bookRoom(ROOM_ID, startTime, endTime))
                .withMessage("Bokning kräver giltiga start- och sluttider samt rum-id");
    }

    @ParameterizedTest
    @MethodSource("provideTimeValuesAsNull")
    void getAvailableRoomsShouldThrowExceptionWhenTimeVariablesAreNull(LocalDateTime startTime, LocalDateTime endTime) {
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> bookingSystem.getAvailableRooms(startTime, endTime))
                .withMessage("Måste ange både start- och sluttid");
    }

    @Test
    void throwExceptionWhenRoomNumberIsNull() {
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> bookingSystem.bookRoom(null, VALID_START_TIME, VALID_END_TIME))
                .withMessage("Bokning kräver giltiga start- och sluttider samt rum-id");
    }

    @Test
    void throwExceptionIfBookingIdIsNull() {
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> bookingSystem.cancelBooking(null))
                .withMessage("Boknings-id kan inte vara null");
    }

    @Test
    void throwExceptionWhenBookingIsInPast() {
        LocalDateTime invalidStartTime = NOW.minusHours(1);

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> bookingSystem.bookRoom(ROOM_ID, invalidStartTime, VALID_END_TIME))
                .withMessage("Kan inte boka tid i dåtid");

    }

    @Test
    void bookRoomShouldThrowExceptionWhenEndTimeBeforeStartTime() {
        LocalDateTime invalidEndTime = VALID_START_TIME.minusDays(1);

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> bookingSystem.bookRoom(ROOM_ID, VALID_START_TIME, invalidEndTime))
                .withMessage("Sluttid måste vara efter starttid");

    }

    @Test
    void getAvailableRoomsShouldThrowExceptionWhenEndTimeBeforeStartTime() {
        LocalDateTime invalidEndTime = VALID_START_TIME.minusDays(1);

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> bookingSystem.getAvailableRooms(VALID_START_TIME, invalidEndTime))
                .withMessage("Sluttid måste vara efter starttid");

    }

    @Test
    void throwExceptionIfRoomDoesNotExist() {
        String nonExistingRoomNumber = "13";

        Mockito.when(roomRepository.findById(nonExistingRoomNumber))
                .thenReturn(Optional.empty());

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> bookingSystem.bookRoom(nonExistingRoomNumber, VALID_START_TIME, VALID_END_TIME))
                .withMessage("Rummet existerar inte");
    }

    private static Stream<Arguments> provideTimeValuesAsNull(){
        return Stream.of(
                Arguments.of(null, VALID_END_TIME),
                Arguments.of(VALID_START_TIME, null)
        );
    }
}
