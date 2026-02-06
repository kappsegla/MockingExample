package com.example;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("BookingSystem.getAvailableRooms")
class BookingSystemGetAvailableRoomsTest {

    @Mock TimeProvider timeProvider;
    @Mock RoomRepository roomRepository;
    @Mock NotificationService notificationService;

    private BookingSystem sut() {
        return new BookingSystem(timeProvider, roomRepository, notificationService);
    }

    private static LocalDateTime t(int hour) {
        return LocalDateTime.of(2030, 1, 1, hour, 0, 0);
    }

    @Test
    @DisplayName("validering: startTime är null")
    void throwsIfStartNull() {
        assertThatThrownBy(() -> sut().getAvailableRooms(null, t(12)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("start- och sluttid");
    }

    @Test
    @DisplayName("validering: endTime är null")
    void throwsIfEndNull() {
        assertThatThrownBy(() -> sut().getAvailableRooms(t(11), null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("start- och sluttid");
    }

    @Test
    @DisplayName("validering: endTime före startTime")
    void throwsIfEndBeforeStart() {
        assertThatThrownBy(() -> sut().getAvailableRooms(t(12), t(11)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Sluttid");
    }

    @Test
    @DisplayName("lyckat scenario: returnerar endast tillgängliga rum")
    void returnsOnlyAvailableRooms() {
        Room available = new Room("R1", "Rum 1");

        Room unavailable = new Room("R2", "Rum 2");
        unavailable.addBooking(new Booking("B1", "R2", t(11), t(12)));

        when(roomRepository.findAll()).thenReturn(List.of(available, unavailable));

        List<Room> result = sut().getAvailableRooms(t(11), t(12));

        assertThat(result)
                .extracting(Room::getId)
                .containsExactly("R1");
    }
}
