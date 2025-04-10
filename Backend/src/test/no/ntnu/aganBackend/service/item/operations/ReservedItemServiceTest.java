package no.ntnu.aganBackend.service.item.operations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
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

  @Nested
  @DisplayName("reserveItem Tests")
  class ReserveItemTests {

    @Nested
    @DisplayName("Positive Tests")
    class PositiveTests {
      @Test
      @DisplayName("Successfully reserves an item")
      void testReserveItem_Success() throws Exception {
        when(itemRepository.getItemById(validItemId)).thenReturn(testItem);
        when(userRepository.findUserById(validUserId)).thenReturn(testUser);
        when(userRepository.findUserById(validSellerId)).thenReturn(testSeller);
        when(objectMapper.writeValueAsString(any())).thenReturn(notificationJson);
        when(reservedItemRepository.reserveItem(validItemId, validUserId)).thenReturn(true);

        boolean result = reservedItemService.reserveItem(validItemId, validUserId);

        assertTrue(result);
        verify(itemRepository).getItemById(validItemId);
        verify(userRepository).findUserById(validUserId);
        verify(userRepository).findUserById(validSellerId);
        verify(reservedItemRepository).reserveItem(validItemId, validUserId);

        ArgumentCaptor<Notification> notificationCaptor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(notificationCaptor.capture());

        Notification savedNotification = notificationCaptor.getValue();
        assertEquals("reserved", savedNotification.getType());
        assertEquals(testSeller, savedNotification.getUser());
        assertEquals(true, savedNotification.isClickable());
        assertEquals(true, savedNotification.isUnread());
        assertEquals(notificationJson, savedNotification.getData());
      }
    }

    @Nested
    @DisplayName("Negative Tests")
    class NegativeTests {
      @Test
      @DisplayName("Fails when item ID is null")
      void testReserveItem_NullItemId() throws NotFoundException {
        boolean result = reservedItemService.reserveItem(null, validUserId);

        assertFalse(result);
        verifyNoInteractions(itemRepository, userRepository, reservedItemRepository,
            notificationRepository);
      }

      @Test
      @DisplayName("Fails when user ID is null")
      void testReserveItem_NullUserId() throws NotFoundException {
        boolean result = reservedItemService.reserveItem(validItemId, null);

        assertFalse(result);
        verifyNoInteractions(itemRepository, userRepository, reservedItemRepository,
            notificationRepository);
      }

      @Test
      @DisplayName("Throws exception when item not found")
      void testReserveItem_ItemNotFound() throws NotFoundException {
        when(itemRepository.getItemById(validItemId)).thenThrow(
            new NotFoundException("Item not found"));

        assertThrows(NotFoundException.class,
            () -> reservedItemService.reserveItem(validItemId, validUserId));

        verify(itemRepository).getItemById(validItemId);
        verifyNoInteractions(userRepository, reservedItemRepository, notificationRepository);
      }

      @Test
      @DisplayName("Fails when user not found")
      void testReserveItem_UserNotFound() throws RepositoryException {
        when(itemRepository.getItemById(validItemId)).thenReturn(testItem);
        when(userRepository.findUserById(validUserId)).thenReturn(null);

        boolean result = reservedItemService.reserveItem(validItemId, validUserId);

        assertFalse(result);
        verify(reservedItemRepository, never()).reserveItem(anyLong(), anyLong());
        verify(notificationRepository, never()).save(any());
      }

      @Test
      @DisplayName("Fails when JSON processing exception occurs")
      void testReserveItem_JsonProcessingException() throws Exception {
        when(itemRepository.getItemById(validItemId)).thenReturn(testItem);
        when(userRepository.findUserById(validUserId)).thenReturn(testUser);
        when(userRepository.findUserById(validSellerId)).thenReturn(testSeller);
        when(objectMapper.writeValueAsString(any())).thenThrow(
            new JsonProcessingException("JSON error") {
            });

        boolean result = reservedItemService.reserveItem(validItemId, validUserId);

        assertFalse(result);
        verify(itemRepository).getItemById(validItemId);
        verify(userRepository).findUserById(validUserId);
        verify(userRepository).findUserById(validSellerId);
        verifyNoInteractions(reservedItemRepository);
      }

      @Test
      @DisplayName("Fails when reservation operation fails")
      void testReserveItem_ReservationFailed() throws Exception {
        when(itemRepository.getItemById(validItemId)).thenReturn(testItem);
        when(userRepository.findUserById(validUserId)).thenReturn(testUser);
        when(userRepository.findUserById(validSellerId)).thenReturn(testSeller);
        when(objectMapper.writeValueAsString(any())).thenReturn(notificationJson);
        when(reservedItemRepository.reserveItem(validItemId, validUserId)).thenReturn(false);

        boolean result = reservedItemService.reserveItem(validItemId, validUserId);

        assertFalse(result);
        verify(itemRepository).getItemById(validItemId);
        verify(userRepository).findUserById(validUserId);
        verify(userRepository).findUserById(validSellerId);
        verify(notificationRepository).save(any(Notification.class));
        verify(reservedItemRepository).reserveItem(validItemId, validUserId);
      }

      @Test
      @DisplayName("Fails when repository exception occurs")
      void testReserveItem_RepositoryException() throws Exception {
        when(itemRepository.getItemById(validItemId)).thenReturn(testItem);
        when(userRepository.findUserById(validUserId)).thenReturn(testUser);
        when(userRepository.findUserById(validSellerId)).thenReturn(testSeller);
        when(objectMapper.writeValueAsString(any())).thenReturn(notificationJson);
        when(reservedItemRepository.reserveItem(validItemId, validUserId))
            .thenThrow(new RepositoryException("Database error"));

        boolean result = reservedItemService.reserveItem(validItemId, validUserId);

        assertFalse(result);
        verify(itemRepository).getItemById(validItemId);
        verify(userRepository).findUserById(validUserId);
        verify(userRepository).findUserById(validSellerId);
        verify(notificationRepository).save(any(Notification.class));
        verify(reservedItemRepository).reserveItem(validItemId, validUserId);
      }
    }
  }

  @Nested
  @DisplayName("cancelReservation Tests")
  class CancelReservationTests {

    @Nested
    @DisplayName("Positive Tests")
    class PositiveTests {
      @Test
      @DisplayName("Successfully cancels a reservation")
      void testCancelReservation_Success() throws RepositoryException {
        when(reservedItemRepository.cancelReservation(validItemId)).thenReturn(true);

        boolean result = reservedItemService.cancelReservation(validItemId);

        assertTrue(result);
        verify(reservedItemRepository).cancelReservation(validItemId);
      }
    }

    @Nested
    @DisplayName("Negative Tests")
    class NegativeTests {
      @Test
      @DisplayName("Fails when item ID is null")
      void testCancelReservation_NullItemId() {
        boolean result = reservedItemService.cancelReservation(null);

        assertFalse(result);
        verifyNoInteractions(reservedItemRepository);
      }

      @Test
      @DisplayName("Fails when cancellation operation fails")
      void testCancelReservation_Failed() throws RepositoryException {
        when(reservedItemRepository.cancelReservation(validItemId)).thenReturn(false);

        boolean result = reservedItemService.cancelReservation(validItemId);

        assertFalse(result);
        verify(reservedItemRepository).cancelReservation(validItemId);
      }

      @Test
      @DisplayName("Fails when repository exception occurs")
      void testCancelReservation_RepositoryException() throws RepositoryException {
        when(reservedItemRepository.cancelReservation(validItemId))
            .thenThrow(new RepositoryException("Database error"));

        boolean result = reservedItemService.cancelReservation(validItemId);

        assertFalse(result);
        verify(reservedItemRepository).cancelReservation(validItemId);
      }

      @Test
      @DisplayName("Fails when unexpected exception occurs")
      void testCancelReservation_UnexpectedException() throws RepositoryException {
        when(reservedItemRepository.cancelReservation(validItemId))
            .thenThrow(new RuntimeException("Unexpected error"));

        boolean result = reservedItemService.cancelReservation(validItemId);

        assertFalse(result);
        verify(reservedItemRepository).cancelReservation(validItemId);
      }
    }
  }
}