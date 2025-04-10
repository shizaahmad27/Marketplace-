package no.ntnu.aganBackend.service.content;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.*;
import no.ntnu.aganBackend.model.entity.content.Notification;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.persistence.dto.notification.NotificationDTO;
import no.ntnu.aganBackend.persistence.repository.content.NotificationRepository;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
public class NotificationServiceTest {

  @InjectMocks
  private NotificationService notificationService;

  @Mock
  private NotificationRepository notificationRepository;

  @Mock
  private UserRepository userRepository;

  @Mock
  private ObjectMapper objectMapper;

  // --- Security Context mocks ---
  @Mock
  private Authentication authentication;

  @Mock
  private SecurityContext securityContext;

  private final String currentUsername = "testuser@example.com";

  @BeforeEach
  public void setupSecurityContext() {
    when(authentication.getName()).thenReturn(currentUsername);
    when(securityContext.getAuthentication()).thenReturn(authentication);
    SecurityContextHolder.setContext(securityContext);
  }

  @AfterEach
  public void clearSecurityContext() {
    SecurityContextHolder.clearContext();
  }

  private User createUser(Long id, String email) {
    User user = new User();
    user.setId(id);
    user.setEmail(email);
    return user;
  }

  private Notification createNotification(Long id, String data, Long userId) {
    Notification notification = new Notification();
    notification.setId(id);
    notification.setType("info");
    notification.setTime(LocalDateTime.of(2023, 4, 15, 12, 0));
    notification.setClickable(true);
    notification.setUnread(true);
    notification.setData(data);
    notification.setUser(createUser(userId, currentUsername));
    return notification;
  }

  @Nested
  @DisplayName("getNotificationsForCurrentUser Tests")
  class GetNotificationsForCurrentUserTests {

    @Nested
    @DisplayName("Positive scenarios")
    class Positive {

      @Test
      @DisplayName("Success: Valid JSON data")
      public void testGetNotificationsForCurrentUser_Success_ValidJsonData() throws Exception {
        // Current user is returned from getCurrentUser() via SecurityContextHolder.
        User currentUser = createUser(1L, currentUsername);
        when(userRepository.findUserByEmail(currentUsername)).thenReturn(currentUser);

        // Create a notification with valid JSON data.
        String jsonData = "{\"key\":\"value\"}";
        Notification notif = createNotification(100L, jsonData, 1L);
        List<Notification> notifs = List.of(notif);
        when(notificationRepository.findByUserIdOrderByTimeDesc(1L)).thenReturn(notifs);

        // Stub objectMapper.readValue to parse the JSON.
        Map<String, Object> parsedData = new HashMap<>();
        parsedData.put("key", "value");
        when(objectMapper.readValue(eq(jsonData), eq(Map.class))).thenReturn(parsedData);

        List<NotificationDTO> dtos = notificationService.getNotificationsForCurrentUser();
        assertEquals(1, dtos.size());
        NotificationDTO dto = dtos.get(0);
        assertEquals(100L, dto.getId());
        assertEquals("info", dto.getType());
        assertEquals(notif.getTime(), dto.getTime());
        assertTrue(dto.isClickable());
        assertTrue(dto.isUnread());
        assertNotNull(dto.getData());
        assertTrue(dto.getData() instanceof Map);
        assertEquals("value", ((Map<?, ?>) dto.getData()).get("key"));
      }

      @Test
      @DisplayName("Success: Valid non-JSON data")
      public void testGetNotificationsForCurrentUser_ValidNonJsonData() throws Exception {
        User currentUser = createUser(1L, currentUsername);
        when(userRepository.findUserByEmail(currentUsername)).thenReturn(currentUser);
        // Create a notification with non-JSON data.
        String nonJson = "plain text";
        Notification notif = createNotification(101L, nonJson, 1L);
        List<Notification> notifs = List.of(notif);
        when(notificationRepository.findByUserIdOrderByTimeDesc(1L)).thenReturn(notifs);
        // In this case, isJsonData() returns false, so wrapNonJsonData should be used.
        List<NotificationDTO> dtos = notificationService.getNotificationsForCurrentUser();
        assertEquals(1, dtos.size());
        NotificationDTO dto = dtos.get(0);
        assertNotNull(dto.getData());
        assertTrue(dto.getData() instanceof Map);
        Map<?, ?> dataMap = (Map<?, ?>) dto.getData();
        // The wrapped data should have the original string under "content".
        assertEquals(nonJson, dataMap.get("content"));
      }
    }

    @Nested
    @DisplayName("Negative scenarios")
    class Negative {

      @Test
      @DisplayName("Parse JSON Exception scenario")
      public void testGetNotificationsForCurrentUser_ParseJsonException() throws Exception {
        User currentUser = createUser(1L, currentUsername);
        when(userRepository.findUserByEmail(currentUsername)).thenReturn(currentUser);
        // Provide invalid JSON that will cause an exception in parseJsonData.
        String invalidJson = "{invalid json}";
        Notification notif = createNotification(102L, invalidJson, 1L);
        List<Notification> notifs = List.of(notif);
        when(notificationRepository.findByUserIdOrderByTimeDesc(1L)).thenReturn(notifs);
        // Make objectMapper.readValue throw an exception.
        when(objectMapper.readValue(eq(invalidJson), eq(Map.class))).thenThrow(new RuntimeException("Parse error"));

        List<NotificationDTO> dtos = notificationService.getNotificationsForCurrentUser();
        assertEquals(1, dtos.size());
        NotificationDTO dto = dtos.get(0);
        // Fallback data should be returned
        assertNotNull(dto.getData());
        assertTrue(dto.getData() instanceof Map);
        Map<?, ?> fallback = (Map<?, ?>) dto.getData();
        assertEquals("Could not parse notification data", fallback.get("error"));
      }

      @Test
      @DisplayName("IllegalArgumentException scenario")
      public void testGetNotificationsForCurrentUser_IllegalArgumentException() {
        User currentUser = createUser(1L, currentUsername);
        when(userRepository.findUserByEmail(currentUsername)).thenReturn(currentUser);
        when(notificationRepository.findByUserIdOrderByTimeDesc(1L))
                .thenThrow(new IllegalArgumentException("Invalid parameter"));
        List<NotificationDTO> dtos = notificationService.getNotificationsForCurrentUser();
        assertTrue(dtos.isEmpty());
      }

      @Test
      @DisplayName("DataAccessException scenario")
      public void testGetNotificationsForCurrentUser_DataAccessException() {
        User currentUser = createUser(1L, currentUsername);
        when(userRepository.findUserByEmail(currentUsername)).thenReturn(currentUser);
        when(notificationRepository.findByUserIdOrderByTimeDesc(1L))
                .thenThrow(new DataAccessException("DB error") {});
        List<NotificationDTO> dtos = notificationService.getNotificationsForCurrentUser();
        assertTrue(dtos.isEmpty());
      }
    }
  }

  @Nested
  @DisplayName("markAsRead Tests")
  class MarkAsReadTests {

    @Nested
    @DisplayName("Positive scenarios")
    class Positive {

      @Test
      @DisplayName("Success scenario")
      public void testMarkAsRead_Success() {
        // Setup current user.
        User currentUser = createUser(1L, currentUsername);
        when(userRepository.findUserByEmail(currentUsername)).thenReturn(currentUser);

        // Create a notification that belongs to current user.
        Notification notif = createNotification(200L, "{}", 1L);
        notif.setUnread(true);
        when(notificationRepository.findById(200L)).thenReturn(Optional.of(notif));
        // Assume save returns the updated notification.
        when(notificationRepository.save(any(Notification.class))).thenReturn(notif);

        notificationService.markAsRead(200L);
        assertFalse(notif.isUnread());
        verify(notificationRepository).save(notif);
      }
    }

    @Nested
    @DisplayName("Negative scenarios")
    class Negative {

      @Test
      @DisplayName("Not found scenario")
      public void testMarkAsRead_NotFound() {
        User currentUser = createUser(1L, currentUsername);
        when(userRepository.findUserByEmail(currentUsername)).thenReturn(currentUser);
        when(notificationRepository.findById(201L)).thenReturn(Optional.empty());
        notificationService.markAsRead(201L);
        verify(notificationRepository, never()).save(any(Notification.class));
      }

      @Test
      @DisplayName("IllegalArgumentException scenario")
      public void testMarkAsRead_FindThrowsIllegalArgumentException() {
        User currentUser = createUser(1L, currentUsername);
        when(userRepository.findUserByEmail(currentUsername)).thenReturn(currentUser);
        when(notificationRepository.findById(202L)).thenThrow(new IllegalArgumentException("Bad id"));
        notificationService.markAsRead(202L);
        verify(notificationRepository, never()).save(any(Notification.class));
      }

      @Test
      @DisplayName("DataAccessException scenario")
      public void testMarkAsRead_FindThrowsDataAccessException() {
        User currentUser = createUser(1L, currentUsername);
        when(userRepository.findUserByEmail(currentUsername)).thenReturn(currentUser);
        when(notificationRepository.findById(203L)).thenThrow(new DataAccessException("DB error") {});
        notificationService.markAsRead(203L);
        verify(notificationRepository, never()).save(any(Notification.class));
      }
    }
  }
}
