package no.ntnu.aganBackend.service.item.operations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import no.ntnu.aganBackend.model.entity.content.Notification;
import no.ntnu.aganBackend.model.entity.item.Item;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.model.enums.Status;
import no.ntnu.aganBackend.persistence.exceptions.NotFoundException;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import no.ntnu.aganBackend.persistence.repository.content.NotificationRepository;
import no.ntnu.aganBackend.persistence.repository.item.ItemRepository;
import no.ntnu.aganBackend.persistence.repository.item.ReservedItemRepository;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class ReservedItemServiceTest {

  @Mock
  private ItemRepository itemRepository;

  @Mock
  private ReservedItemRepository reservedItemRepository;

  @Mock
  private UserRepository userRepository;

  @Mock
  private NotificationRepository notificationRepository;

  @Mock
  private ObjectMapper objectMapper;

  @InjectMocks
  private ReservedItemService reservedItemService;

  private Item testItem;
  private User testUser;
  private User testSeller;

  private final Long validItemId = 1L;
  private final Long validUserId = 2L;
  private final Long validSellerId = 3L;
  private final String notificationJson = "{\"name\":\"Test Item\",\"itemId\":1,\"buyerId\":2}";

  @BeforeEach
  void setUp() {
    // Set up test objects
    testUser = new User();
    testUser.setId(validUserId);
    testUser.setUsername("testuser");

    testSeller = new User();
    testSeller.setId(validSellerId);
    testSeller.setUsername("seller");

    testItem = new Item();
    testItem.setId(validItemId);
    testItem.setName("Test Item");
    testItem.setStatus(Status.AVAILABLE);
    testItem.setSeller(testSeller);
  }

  @Test
  void testReserveItem_Success() throws Exception {
    // Arrange
    when(itemRepository.getItemById(validItemId)).thenReturn(testItem);
    when(userRepository.findUserById(validUserId)).thenReturn(testUser);
    when(userRepository.findUserById(validSellerId)).thenReturn(testSeller);
    when(objectMapper.writeValueAsString(any())).thenReturn(notificationJson);
    when(reservedItemRepository.reserveItem(validItemId, validUserId)).thenReturn(true);

    // Act
    boolean result = reservedItemService.reserveItem(validItemId, validUserId);

    // Assert
    assertTrue(result);

    // Verify repository calls
    verify(itemRepository).getItemById(validItemId);
    verify(userRepository).findUserById(validUserId);
    verify(userRepository).findUserById(validSellerId);
    verify(reservedItemRepository).reserveItem(validItemId, validUserId);

    // Verify notification creation
    ArgumentCaptor<Notification> notificationCaptor = ArgumentCaptor.forClass(Notification.class);
    verify(notificationRepository).save(notificationCaptor.capture());

    Notification savedNotification = notificationCaptor.getValue();
    assertEquals("reserved", savedNotification.getType());
    assertEquals(testSeller, savedNotification.getUser());
    assertEquals(true, savedNotification.isClickable());
    assertEquals(true, savedNotification.isUnread());
    assertEquals(notificationJson, savedNotification.getData());
  }

  @Test
  void testReserveItem_NullItemId() throws NotFoundException {
    // Act
    boolean result = reservedItemService.reserveItem(null, validUserId);

    // Assert
    assertFalse(result);

    // Verify no repository calls were made
    verifyNoInteractions(itemRepository, userRepository, reservedItemRepository,
        notificationRepository);
  }

  @Test
  void testReserveItem_NullUserId() throws NotFoundException {
    // Act
    boolean result = reservedItemService.reserveItem(validItemId, null);

    // Assert
    assertFalse(result);

    // Verify no repository calls were made
    verifyNoInteractions(itemRepository, userRepository, reservedItemRepository,
        notificationRepository);
  }

  @Test
  void testReserveItem_ItemNotFound() throws NotFoundException {
    // Arrange
    when(itemRepository.getItemById(validItemId)).thenThrow(
        new NotFoundException("Item not found"));

    // Act & Assert
    assertThrows(NotFoundException.class,
        () -> reservedItemService.reserveItem(validItemId, validUserId));

    // Verify repository calls
    verify(itemRepository).getItemById(validItemId);
    verifyNoInteractions(userRepository, reservedItemRepository, notificationRepository);
  }

  @Test
  void testReserveItem_UserNotFound() throws NotFoundException {
    // Arrange
    when(itemRepository.getItemById(validItemId)).thenReturn(testItem);
    when(userRepository.findUserById(validUserId)).thenReturn(null);

    // Act & Assert
    assertThrows(NotFoundException.class,
        () -> reservedItemService.reserveItem(validItemId, validUserId));

    // Verify repository calls
    verify(itemRepository).getItemById(validItemId);
    verify(userRepository).findUserById(validUserId);
    verifyNoInteractions(reservedItemRepository, notificationRepository);
  }

  @Test
  void testReserveItem_JsonProcessingException() throws Exception {
    // Arrange
    when(itemRepository.getItemById(validItemId)).thenReturn(testItem);
    when(userRepository.findUserById(validUserId)).thenReturn(testUser);
    when(userRepository.findUserById(validSellerId)).thenReturn(testSeller);
    when(objectMapper.writeValueAsString(any())).thenThrow(
        new JsonProcessingException("JSON error") {
        });

    // Act
    boolean result = reservedItemService.reserveItem(validItemId, validUserId);

    // Assert
    assertFalse(result);

    // Verify repository calls
    verify(itemRepository).getItemById(validItemId);
    verify(userRepository).findUserById(validUserId);
    verify(userRepository).findUserById(validSellerId);
    verifyNoInteractions(reservedItemRepository);
  }

  @Test
  void testReserveItem_ReservationFailed() throws Exception {
    // Arrange
    when(itemRepository.getItemById(validItemId)).thenReturn(testItem);
    when(userRepository.findUserById(validUserId)).thenReturn(testUser);
    when(userRepository.findUserById(validSellerId)).thenReturn(testSeller);
    when(objectMapper.writeValueAsString(any())).thenReturn(notificationJson);
    when(reservedItemRepository.reserveItem(validItemId, validUserId)).thenReturn(false);

    // Act
    boolean result = reservedItemService.reserveItem(validItemId, validUserId);

    // Assert
    assertFalse(result);

    // Verify repository calls
    verify(itemRepository).getItemById(validItemId);
    verify(userRepository).findUserById(validUserId);
    verify(userRepository).findUserById(validSellerId);
    verify(notificationRepository).save(any(Notification.class));
    verify(reservedItemRepository).reserveItem(validItemId, validUserId);
  }

  @Test
  void testReserveItem_RepositoryException() throws Exception {
    // Arrange
    when(itemRepository.getItemById(validItemId)).thenReturn(testItem);
    when(userRepository.findUserById(validUserId)).thenReturn(testUser);
    when(userRepository.findUserById(validSellerId)).thenReturn(testSeller);
    when(objectMapper.writeValueAsString(any())).thenReturn(notificationJson);
    when(reservedItemRepository.reserveItem(validItemId, validUserId))
        .thenThrow(new RepositoryException("Database error"));

    // Act
    boolean result = reservedItemService.reserveItem(validItemId, validUserId);

    // Assert
    assertFalse(result);

    // Verify repository calls
    verify(itemRepository).getItemById(validItemId);
    verify(userRepository).findUserById(validUserId);
    verify(userRepository).findUserById(validSellerId);
    verify(notificationRepository).save(any(Notification.class));
    verify(reservedItemRepository).reserveItem(validItemId, validUserId);
  }

  @Test
  void testCancelReservation_Success() throws RepositoryException {
    // Arrange
    when(reservedItemRepository.cancelReservation(validItemId)).thenReturn(true);

    // Act
    boolean result = reservedItemService.cancelReservation(validItemId);

    // Assert
    assertTrue(result);
    verify(reservedItemRepository).cancelReservation(validItemId);
  }

  @Test
  void testCancelReservation_NullItemId() {
    // Act
    boolean result = reservedItemService.cancelReservation(null);

    // Assert
    assertFalse(result);
    verifyNoInteractions(reservedItemRepository);
  }

  @Test
  void testCancelReservation_Failed() throws RepositoryException {
    // Arrange
    when(reservedItemRepository.cancelReservation(validItemId)).thenReturn(false);

    // Act
    boolean result = reservedItemService.cancelReservation(validItemId);

    // Assert
    assertFalse(result);
    verify(reservedItemRepository).cancelReservation(validItemId);
  }

  @Test
  void testCancelReservation_RepositoryException() throws RepositoryException {
    // Arrange
    when(reservedItemRepository.cancelReservation(validItemId))
        .thenThrow(new RepositoryException("Database error"));

    // Act
    boolean result = reservedItemService.cancelReservation(validItemId);

    // Assert
    assertFalse(result);
    verify(reservedItemRepository).cancelReservation(validItemId);
  }

  @Test
  void testCancelReservation_UnexpectedException() throws RepositoryException {
    // Arrange
    when(reservedItemRepository.cancelReservation(validItemId))
        .thenThrow(new RuntimeException("Unexpected error"));

    // Act
    boolean result = reservedItemService.cancelReservation(validItemId);

    // Assert
    assertFalse(result);
    verify(reservedItemRepository).cancelReservation(validItemId);
  }
}