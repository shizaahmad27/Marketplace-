package no.ntnu.aganBackend.service;

import no.ntnu.aganBackend.model.Message;
import no.ntnu.aganBackend.persistence.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.List;

@Service
public class MessageService {

  @Autowired
  private MessageRepository messageRepository;

  /**
   * Sends a new message.
   *  If no timestamp is provided, use the current system time.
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
}
