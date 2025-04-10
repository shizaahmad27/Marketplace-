package no.ntnu.aganBackend.service.message;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.*;

import no.ntnu.aganBackend.model.entity.message.Message;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.persistence.dto.message.ConversationDTO;
import no.ntnu.aganBackend.persistence.dto.message.ConversationMetadataDTO;
import no.ntnu.aganBackend.persistence.dto.message.MessageDTO;
import no.ntnu.aganBackend.persistence.repository.message.MessageRepository;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.messaging.simp.SimpMessagingTemplate;

@ExtendWith(MockitoExtension.class)
public class MessageServiceTest {

  @InjectMocks
  private MessageService service;

  @Mock
  private MessageRepository messageRepository;

  @Mock
  private UserRepository userRepository;

  @Mock
  private SimpMessagingTemplate messagingTemplate;

  // ----- Helper method to create a valid Message -----
  private Message createValidMessage() {
    Message message = new Message();
    message.setId(null);
    User sender = new User();
    sender.setId(1L);
    sender.setFirstname("Alice");
    sender.setLastname("Smith");
    sender.setEmail("alice@example.com");
    message.setSender(sender);
    User receiver = new User();
    receiver.setId(2L);
    receiver.setFirstname("Bob");
    receiver.setLastname("Jones");
    receiver.setEmail("bob@example.com");
    message.setReceiver(receiver);
    message.setMessage("Hello, Bob!");
    message.setTimestamp(Timestamp.valueOf(LocalDateTime.now()));
    message.setSeen(false);
    message.setItemId(10L);
    return message;
  }

  // ----- Tests for sendMessage(Message) -----
  @Test
  public void testSendMessage_Success() {
    Message msg = createValidMessage();
    when(messageRepository.addMessage(msg)).thenReturn(100L);
    boolean result = service.sendMessage(msg);
    assertTrue(result);
  }

  @Test
  public void testSendMessage_InvalidMessage() {
    Message msg = createValidMessage();
    when(messageRepository.addMessage(msg))
            .thenThrow(new IllegalArgumentException("Invalid message"));
    boolean result = service.sendMessage(msg);
    assertFalse(result);
  }

  @Test
  public void testSendMessage_DatabaseError() {
    Message msg = createValidMessage();
    when(messageRepository.addMessage(msg))
            .thenThrow(new DataAccessException("DB error"){});
    boolean result = service.sendMessage(msg);
    assertFalse(result);
  }

  // ----- Tests for getConversationsMetadataForUser(Long) -----
  @Test
  public void testGetConversationsMetadataForUser() {
    List<ConversationMetadataDTO> dummyList = new ArrayList<>();
    dummyList.add(new ConversationMetadataDTO());
    when(messageRepository.getUniqueConversationsForUser(1L)).thenReturn(dummyList);
    List<ConversationMetadataDTO> result = service.getConversationsMetadataForUser(1L);
    assertEquals(dummyList, result);
  }

  // ----- Tests for getPaginatedMessages(...) -----
  @Test
  public void testGetPaginatedMessages() {
    Long currentUserId = 1L;
    Long otherUserId = 2L;
    Long itemId = 10L;
    int page = 2;
    int limit = 5;
    int offset = (page - 1) * limit;
    int totalCount = 12;

    // Create a list of one message
    Message msg = createValidMessage();
    msg.setId(200L);
    List<Message> messages = List.of(msg);

    when(messageRepository.countMessagesByUserIdsAndItemId(currentUserId, otherUserId, itemId))
            .thenReturn(totalCount);
    when(messageRepository.findMessagesByUserIdsAndItemIdPaginated(currentUserId, otherUserId, itemId, offset, limit))
            .thenReturn(messages);

    Map<String, Object> result = service.getPaginatedMessages(currentUserId, otherUserId, itemId, page, limit);
    assertNotNull(result);
    assertEquals(page, result.get("page"));
    assertEquals(limit, result.get("limit"));
    assertEquals(totalCount, result.get("totalCount"));
    // Total pages = ceil(12/5) = 3
    assertEquals(3, result.get("totalPages"));
    List<MessageDTO> dtos = (List<MessageDTO>) result.get("messages");
    assertEquals(1, dtos.size());
    MessageDTO dto = dtos.get(0);
    assertEquals(200L, dto.getId());
    // Also test that sender and receiver names are computed correctly.
    assertEquals("Alice Smith", dto.getSenderName());
    assertEquals("Bob Jones", dto.getReceiverName());
  }

  // ----- Tests for getMessagesBetween(String, String) -----
  @Test
  public void testGetMessagesBetween_Success() {
    String senderEmail = "alice@example.com";
    String receiverEmail = "bob@example.com";
    User sender = new User();
    sender.setId(1L);
    User receiver = new User();
    receiver.setId(2L);
    when(userRepository.findUserByEmail(senderEmail)).thenReturn(sender);
    when(userRepository.findUserByEmail(receiverEmail)).thenReturn(receiver);

    Message msg = createValidMessage();
    msg.setId(300L);
    List<Message> messages = List.of(msg);
    when(messageRepository.findMessagesBetweenUsers(1L, 2L)).thenReturn(messages);

    List<Message> result = service.getMessagesBetween(senderEmail, receiverEmail);
    assertEquals(1, result.size());
    assertEquals(300L, result.get(0).getId());
  }

  @Test
  public void testGetMessagesBetween_NullUser() {
    when(userRepository.findUserByEmail("alice@example.com")).thenReturn(null);
    List<Message> result = service.getMessagesBetween("alice@example.com", "bob@example.com");
    assertTrue(result.isEmpty());
  }



  @Test
  public void testMarkMessageAsRead_Exception() {
    Long messageId = 600L;
    Long readerId = 2L;
    when(messageRepository.findById(messageId)).thenThrow(new RuntimeException("Unexpected error"));
    boolean result = service.markMessageAsRead(messageId, readerId);
    assertFalse(result);
  }


  // ----- Tests for getMessagesBetweenAsDTO(String, String) -----
  @Test
  public void testGetMessagesBetweenAsDTO() {
    String currentUserEmail = "alice@example.com";
    String otherUserEmail = "bob@example.com";
    User currentUser = new User();
    currentUser.setId(1L);
    currentUser.setFirstname("Alice");
    currentUser.setLastname("Smith");
    User otherUser = new User();
    otherUser.setId(2L);
    otherUser.setFirstname("Bob");
    otherUser.setLastname("Jones");
    when(userRepository.findUserByEmail(currentUserEmail)).thenReturn(currentUser);
    when(userRepository.findUserByEmail(otherUserEmail)).thenReturn(otherUser);

    Message msg = createValidMessage();
    msg.setId(800L);
    // Let the current user be the sender.
    msg.setSender(currentUser);
    msg.setReceiver(otherUser);
    List<Message> messages = List.of(msg);
    when(messageRepository.findMessagesBetweenUsers(currentUser.getId(), otherUser.getId())).thenReturn(messages);

    List<MessageDTO> dtos = service.getMessagesBetweenAsDTO(currentUserEmail, otherUserEmail);
    assertEquals(1, dtos.size());
    MessageDTO dto = dtos.get(0);
    assertEquals(800L, dto.getId());
    // Since current user is sender.
    assertEquals("Alice Smith", dto.getSenderName());
    assertEquals("Bob Jones", dto.getReceiverName());
  }

  // ----- Tests for markMessagesAsSeen(String, String) -----
  @Test
  public void testMarkMessagesAsSeen_Success() {
    String senderEmail = "alice@example.com";
    String receiverEmail = "bob@example.com";
    User sender = new User();
    sender.setId(1L);
    sender.setEmail(senderEmail);
    User receiver = new User();
    receiver.setId(2L);
    receiver.setEmail(receiverEmail);
    when(userRepository.findUserByEmail(senderEmail)).thenReturn(sender);
    when(userRepository.findUserByEmail(receiverEmail)).thenReturn(receiver);

    Message msg = createValidMessage();
    msg.setId(900L);
    msg.setSeen(false);
    List<Message> unreadMessages = List.of(msg);
    when(messageRepository.findUnreadMessagesFromSenderToReceiver(sender.getId(), receiver.getId()))
            .thenReturn(unreadMessages);
    // Simulate a successful save.
    when(messageRepository.save(any(Message.class))).thenReturn(true);

    service.markMessagesAsSeen(senderEmail, receiverEmail);
    // After marking, message should be seen.
    verify(messageRepository).save(argThat(m -> m.getId().equals(900L) && m.isSeen()));
    verify(messagingTemplate).convertAndSendToUser(eq(senderEmail), eq("/queue/read-receipts"),
            argThat(map -> ((Map<?, ?>) map).get("messageId").equals(900L)));
  }

  @Test
  public void testMarkMessagesAsSeen_SenderReceiverNotFound() {
    when(userRepository.findUserByEmail("alice@example.com")).thenReturn(null);
    service.markMessagesAsSeen("alice@example.com", "bob@example.com");
    verify(messageRepository, never()).findUnreadMessagesFromSenderToReceiver(anyLong(), anyLong());
  }

  @Test
  public void testMarkMessagesAsSeen_ExceptionOnRetrieve() {
    String senderEmail = "alice@example.com";
    String receiverEmail = "bob@example.com";
    User sender = new User();
    sender.setId(1L);
    sender.setEmail(senderEmail);
    User receiver = new User();
    receiver.setId(2L);
    receiver.setEmail(receiverEmail);
    when(userRepository.findUserByEmail(senderEmail)).thenReturn(sender);
    when(userRepository.findUserByEmail(receiverEmail)).thenReturn(receiver);
    when(messageRepository.findUnreadMessagesFromSenderToReceiver(sender.getId(), receiver.getId()))
            .thenThrow(new DataAccessException("Retrieve error") {});
    service.markMessagesAsSeen(senderEmail, receiverEmail);
    verify(messageRepository, never()).save(any(Message.class));
  }

  // ----- Tests for markMessageAsRead(Long, Long) -----
  @Test
  public void testMarkMessageAsRead_Success() {
    Long messageId = 1000L;
    Long readerId = 2L;
    Message msg = createValidMessage();
    msg.setId(messageId);
    // Set sender for receipt.
    User sender = new User();
    sender.setId(1L);
    sender.setEmail("alice@example.com");
    msg.setSender(sender);
    User receiver = new User();
    receiver.setId(readerId);
    msg.setReceiver(receiver);
    when(messageRepository.findById(messageId)).thenReturn(Optional.of(msg));
    when(messageRepository.save(msg)).thenReturn(true);

    boolean result = service.markMessageAsRead(messageId, readerId);
    assertTrue(result);
    verify(messagingTemplate).convertAndSendToUser(eq(sender.getEmail()), eq("/queue/read-receipts"),
            argThat(map -> ((Map<?, ?>) map).get("messageId").equals(messageId)));
  }

  @Test
  public void testMarkMessageAsRead_DataAccessException() {
    Long messageId = 1000L;
    Long readerId = 2L;
    Message msg = createValidMessage();
    msg.setId(messageId);
    User sender = new User();
    sender.setId(1L);
    sender.setEmail("alice@example.com");
    msg.setSender(sender);
    User receiver = new User();
    receiver.setId(readerId);
    msg.setReceiver(receiver);
    when(messageRepository.findById(messageId)).thenReturn(Optional.of(msg));
    when(messageRepository.save(msg)).thenThrow(new DataAccessException("Update error") {});
    boolean result = service.markMessageAsRead(messageId, readerId);
    assertFalse(result);
  }

  @Test
  public void testMarkMessageAsRead_UnexpectedException() {
    Long messageId = 1000L;
    Long readerId = 2L;
    when(messageRepository.findById(messageId)).thenThrow(new RuntimeException("Unexpected error"));
    boolean result = service.markMessageAsRead(messageId, readerId);
    assertFalse(result);
  }

  // ----- Tests for getConversationsForUser(Long) -----
  @Test
  public void testGetConversationsForUser_Success() {
    Long userId = 1L;
    // Create a fake conversation partner record: [otherUserId, firstName, lastName]
    Object[] partnerData = new Object[]{2L, "Bob", "Jones"};
    List<Object[]> distinctPartners = List.of(new Object[][]{partnerData});
    when(messageRepository.findDistinctConversationPartners(userId)).thenReturn(distinctPartners);

    // Create dummy messages between userId=1 and otherUserId=2.
    Message msg = createValidMessage();
    msg.setId(1100L);
    // Set a known timestamp.
    msg.setTimestamp(Timestamp.valueOf(LocalDateTime.now().minusHours(1)));
    // For grouping, let itemId be non-null.
    msg.setItemId(10L);
    // Set receiver to user with ID = 1 so that unread count calculation works.
    msg.getReceiver().setId(1L);

    when(messageRepository.findMessagesBetweenUsers(userId, 2L)).thenReturn(List.of(msg));

    List<ConversationDTO> convos = service.getConversationsForUser(userId);
    assertNotNull(convos);
    assertFalse(convos.isEmpty());
    ConversationDTO convo = convos.get(0);
    assertEquals(2L, convo.getUserId());
    assertEquals("Bob Jones", convo.getUserName());
    // Since the unread count is computed from messages where receiver equals current user and not seen,
    // and we set the receiver id to 1, unreadCount should be 1.
    assertEquals(1, convo.getUnreadCount());
  }

  @Test
  public void testGetConversationsForUser_DataAccessException() {
    Long userId = 1L;
    when(messageRepository.findDistinctConversationPartners(userId))
            .thenThrow(new DataAccessException("Convo error") {});
    DataAccessException ex = assertThrows(DataAccessException.class, () -> service.getConversationsForUser(userId));
    assertTrue(ex.getMessage().contains("Convo error"));
  }
}
