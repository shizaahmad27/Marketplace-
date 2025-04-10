package no.ntnu.aganBackend.persistence.repository.item;

import no.ntnu.aganBackend.model.enums.Status;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import org.junit.jupiter.api.BeforeEach;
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
    // Setup if needed
  }

  @Test
  void testReserveItem_Success() throws RepositoryException {
    // Arrange
    when(jdbcTemplate.update(
        anyString(),
        eq(Status.RESERVED.toString()),
        eq(validUserId),
        eq(validItemId),
        eq(Status.AVAILABLE.toString())))
        .thenReturn(1);

    // Act
    boolean result = reservedItemRepository.reserveItem(validItemId, validUserId);

    // Assert
    assertTrue(result);
    verify(jdbcTemplate).update(
        anyString(),
        eq(Status.RESERVED.toString()),
        eq(validUserId),
        eq(validItemId),
        eq(Status.AVAILABLE.toString()));
  }

  @Test
  void testReserveItem_NullItemId() {
    // Act & Assert
    assertThrows(IllegalArgumentException.class, () -> reservedItemRepository.reserveItem(null, validUserId));
  }

  @Test
  void testReserveItem_NullUserId() {
    // Act & Assert
    assertThrows(IllegalArgumentException.class, () -> reservedItemRepository.reserveItem(validItemId, null));
  }

  @Test
  void testReserveItem_NullBothIds() {
    // Act & Assert
    assertThrows(IllegalArgumentException.class, () -> reservedItemRepository.reserveItem(null, null));
  }

  @Test
  void testReserveItem_ItemNotAvailable() throws RepositoryException {
    // Arrange
    when(jdbcTemplate.update(
        anyString(),
        eq(Status.RESERVED.toString()),
        eq(validUserId),
        eq(validItemId),
        eq(Status.AVAILABLE.toString())))
        .thenReturn(0);

    // Act
    boolean result = reservedItemRepository.reserveItem(validItemId, validUserId);

    // Assert
    assertFalse(result);
  }

  @Test
  void testReserveItem_DatabaseException() {
    // Arrange
    when(jdbcTemplate.update(
        anyString(),
        eq(Status.RESERVED.toString()),
        eq(validUserId),
        eq(validItemId),
        eq(Status.AVAILABLE.toString())))
        .thenThrow(new RuntimeException("Database error"));

    // Act & Assert
    assertThrows(RepositoryException.class, () -> reservedItemRepository.reserveItem(validItemId, validUserId));
  }

  @Test
  void testCancelReservation_Success() throws RepositoryException {
    // Arrange
    when(jdbcTemplate.update(
        anyString(),
        eq(Status.AVAILABLE.toString()),
        eq(validItemId),
        eq(Status.RESERVED.toString())))
        .thenReturn(1);

    // Act
    boolean result = reservedItemRepository.cancelReservation(validItemId);

    // Assert
    assertTrue(result);
    verify(jdbcTemplate).update(
        anyString(),
        eq(Status.AVAILABLE.toString()),
        eq(validItemId),
        eq(Status.RESERVED.toString()));
  }

  @Test
  void testCancelReservation_NullItemId() {
    // Act & Assert
    assertThrows(IllegalArgumentException.class, () -> reservedItemRepository.cancelReservation(null));
  }

  @Test
  void testCancelReservation_ItemNotReserved() throws RepositoryException {
    // Arrange
    when(jdbcTemplate.update(
        anyString(),
        eq(Status.AVAILABLE.toString()),
        eq(validItemId),
        eq(Status.RESERVED.toString())))
        .thenReturn(0);

    // Act
    boolean result = reservedItemRepository.cancelReservation(validItemId);

    // Assert
    assertFalse(result);
  }

  @Test
  void testCancelReservation_DatabaseException() {
    // Arrange
    when(jdbcTemplate.update(
        anyString(),
        eq(Status.AVAILABLE.toString()),
        eq(validItemId),
        eq(Status.RESERVED.toString())))
        .thenThrow(new RuntimeException("Database error"));

    // Act & Assert
    assertThrows(RepositoryException.class, () -> reservedItemRepository.cancelReservation(validItemId));
  }
}