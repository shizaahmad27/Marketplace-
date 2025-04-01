package no.ntnu.aganBackend.service;

import no.ntnu.aganBackend.model.Message;
import no.ntnu.aganBackend.persistence.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.List;

@Service
public class MessageService {

  @Autowired
  private MessageRepository messageRepository;

  /**
   * Sends a new message.
   * If no timestamp is provided, use the current system time.
   * @param message the message to send
   * @return true if the message was sent successfully, false otherwise
   */
  public boolean sendMessage(Message message) {
    if (message.getTimestamp() == null) {
      message.setTimestamp(new Timestamp(System.currentTimeMillis()));
    }
    return messageRepository.addMessage(message);
  }

  /**
   * Retrieves a list of messages sent by the given sender.
   *
   * @param fromEmail the email address of the sender
   * @return a list of messages sent by the user
   */
  public List<Message> getMessagesSentBy(String fromEmail) {
    return messageRepository.getMessagesSentBy(fromEmail);
  }

  /**
   * Retrieves a list of messages received by the given recipient.
   *
   * @param receiverEmail the email address of the recipient
   * @return a list of messages received by the user
   */
  public List<Message> getMessagesReceivedBy(String receiverEmail) {
    return messageRepository.getMessagesReceivedBy(receiverEmail);
  }

  /**
   * Retrieves a list of messages between two users, ordered by timestamp.
   *
   * @param fromEmail the email address of one user (sender)
   * @param toEmail   the email address of the other user (recipient)
   * @return a list of messages between the two users, ordered by timestamp
   */
  public List<Message> getMessagesBetween(String fromEmail, String toEmail) {
    return messageRepository.getMessagesBetween(fromEmail, toEmail);
  }

  /**
   * Marks all messages from sender to receiver as seen.
   *
   * @param fromEmail the email of the sender
   * @param toEmail the email of the receiver
   * @return true if operation was successful, false otherwise
   */
  @Transactional
  public boolean markMessagesAsSeen(String fromEmail, String toEmail) {
    try {
      messageRepository.markMessagesAsSeen(fromEmail, toEmail);
      return true;
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * Gets the count of unread messages for a user.
   *
   * @param email the email of the user
   * @return count of unread messages
   */
  public int getUnreadMessageCount(String email) {
    return messageRepository.countUnseenMessagesForUser(email);
  }
}