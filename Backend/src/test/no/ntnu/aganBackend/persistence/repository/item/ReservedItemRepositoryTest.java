package no.ntnu.aganBackend.persistence.repository.item;

import no.ntnu.aganBackend.model.enums.Status;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReservedItemRepositoryTest {

  @Mock
  private JdbcTemplate jdbcTemplate;

  @InjectMocks
  private ReservedItemRepository reservedItemRepository;

  private final Long validItemId = 1L;
  private final Long validUserId = 2L;

  @BeforeEach
  void setUp() {
    // Additional setup if needed
  }

  @Nested
  @DisplayName("Reserve Item Tests")
  class ReserveItemTests {

    @Test
    @DisplayName("Reserve item successfully when item is available")
    void testReserveItem_Success() throws RepositoryException {
      when(jdbcTemplate.update(
              anyString(),
              eq(Status.RESERVED.toString()),
              eq(validUserId),
              eq(validItemId),
              eq(Status.AVAILABLE.toString())))
              .thenReturn(1);

      boolean result = reservedItemRepository.reserveItem(validItemId, validUserId);

      assertTrue(result);
      verify(jdbcTemplate).update(
              anyString(),
              eq(Status.RESERVED.toString()),
              eq(validUserId),
              eq(validItemId),
              eq(Status.AVAILABLE.toString()));
    }

    @Test
    @DisplayName("Throw IllegalArgumentException when item ID is null")
    void testReserveItem_NullItemId() {
      assertThrows(IllegalArgumentException.class, () ->
              reservedItemRepository.reserveItem(null, validUserId));
    }

    @Test
    @DisplayName("Throw IllegalArgumentException when user ID is null")
    void testReserveItem_NullUserId() {
      assertThrows(IllegalArgumentException.class, () ->
              reservedItemRepository.reserveItem(validItemId, null));
    }

    @Test
    @DisplayName("Throw IllegalArgumentException when both IDs are null")
    void testReserveItem_NullBothIds() {
      assertThrows(IllegalArgumentException.class, () ->
              reservedItemRepository.reserveItem(null, null));
    }

    @Test
    @DisplayName("Return false when the item is not available for reservation")
    void testReserveItem_ItemNotAvailable() throws RepositoryException {
      when(jdbcTemplate.update(
              anyString(),
              eq(Status.RESERVED.toString()),
              eq(validUserId),
              eq(validItemId),
              eq(Status.AVAILABLE.toString())))
              .thenReturn(0);

      boolean result = reservedItemRepository.reserveItem(validItemId, validUserId);

      assertFalse(result);
    }

    @Test
    @DisplayName("Propagate RepositoryException on database error during reservation")
    void testReserveItem_DatabaseException() {
      when(jdbcTemplate.update(
              anyString(),
              eq(Status.RESERVED.toString()),
              eq(validUserId),
              eq(validItemId),
              eq(Status.AVAILABLE.toString())))
              .thenThrow(new RuntimeException("Database error"));

      assertThrows(RepositoryException.class, () ->
              reservedItemRepository.reserveItem(validItemId, validUserId));
    }
  }

  @Nested
  @DisplayName("Cancel Reservation Tests")
  class CancelReservationTests {

    @Test
    @DisplayName("Cancel reservation successfully when item is reserved")
    void testCancelReservation_Success() throws RepositoryException {
      when(jdbcTemplate.update(
              anyString(),
              eq(Status.AVAILABLE.toString()),
              eq(validItemId),
              eq(Status.RESERVED.toString())))
              .thenReturn(1);

      boolean result = reservedItemRepository.cancelReservation(validItemId);

      assertTrue(result);
      verify(jdbcTemplate).update(
              anyString(),
              eq(Status.AVAILABLE.toString()),
              eq(validItemId),
              eq(Status.RESERVED.toString()));
    }

    @Test
    @DisplayName("Throw IllegalArgumentException when cancelling reservation with null item ID")
    void testCancelReservation_NullItemId() {
      assertThrows(IllegalArgumentException.class, () ->
              reservedItemRepository.cancelReservation(null));
    }

    @Test
    @DisplayName("Return false when the item is not reserved")
    void testCancelReservation_ItemNotReserved() throws RepositoryException {
      when(jdbcTemplate.update(
              anyString(),
              eq(Status.AVAILABLE.toString()),
              eq(validItemId),
              eq(Status.RESERVED.toString())))
              .thenReturn(0);

      boolean result = reservedItemRepository.cancelReservation(validItemId);

      assertFalse(result);
    }

    @Test
    @DisplayName("Propagate RepositoryException on database error during cancellation")
    void testCancelReservation_DatabaseException() {
      when(jdbcTemplate.update(
              anyString(),
              eq(Status.AVAILABLE.toString()),
              eq(validItemId),
              eq(Status.RESERVED.toString())))
              .thenThrow(new RuntimeException("Database error"));

      assertThrows(RepositoryException.class, () ->
              reservedItemRepository.cancelReservation(validItemId));
    }
  }
}
