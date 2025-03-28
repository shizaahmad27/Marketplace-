package no.ntnu.aganBackend.model;

  import jakarta.persistence.FetchType;
  import jakarta.persistence.JoinColumn;
  import jakarta.persistence.ManyToOne;
  import no.ntnu.aganBackend.model.User;
  import io.swagger.v3.oas.annotations.media.Schema;
  import jakarta.persistence.Entity;
  import jakarta.persistence.Id;
  import java.sql.Timestamp;

  /**
   * Entity representing a message.
   */
  @Entity
  @Schema(description = "Entity representing a message")
  public class Message {

    /**
     * The unique identifier of the message.
     */
    @Id
    @Schema(description = "The unique identifier of the message")
    Long messageId;

    /**
     * The sender of the message.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id", nullable = false)
    @Schema(description = "The sender of the message")
    private User sender;

    /**
     * The receiver of the message.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_id", nullable = false)
    @Schema(description = "The receiver of the message")
    User receiver;

    /**
     * The content of the message.
     */
    @Schema(description = "The message content")
    String message;

    /**
     * The timestamp when the message was sent.
     */
    @Schema(description = "The timestamp of the message")
    Timestamp timestamp;

    /**
     * Gets the sender of the message.
     *
     * @return the sender of the message
     */
    public User getSender() {
      return sender;
    }

    /**
     * Gets the timestamp of the message.
     *
     * @return the timestamp of the message
     */
    public Timestamp getTimestamp() {
      return timestamp;
    }

    /**
     * Sets the timestamp of the message.
     *
     * @param timestamp the new timestamp of the message
     */
    public void setTimestamp(Timestamp timestamp) {
      this.timestamp = timestamp;
    }

    /**
     * Gets the receiver of the message.
     *
     * @return the receiver of the message
     */
    public User getReceiver() {
      return receiver;
    }

    /**
     * Gets the content of the message.
     *
     * @return the content of the message
     */
    public String getMessage() {
      return message;
    }

    /**
     * Sets the content of the message.
     *
     * @param message the new content of the message
     */
    public void setMessage(String message) {
      this.message = message;
    }

    /**
     * Sets the receiver of the message.
     *
     * @param receiver the new receiver of the message
     */
    public void setReceiver(User receiver) {
      this.receiver = receiver;
    }

    /**
     * Sets the sender of the message.
     *
     * @param sender the new sender of the message
     */
    public void setSender(User sender) {
      this.sender = sender;
    }

    /**
     * Default constructor.
     */
    public Message() {
    }

    /**
     * Gets the unique identifier of the message.
     *
     * @return the unique identifier of the message
     */
    public Long getMessageId() {
      return messageId;
    }

    /**
     * Sets the unique identifier of the message.
     *
     * @param messageId the new unique identifier of the message
     */
    public void setMessageId(Long messageId) {
      this.messageId = messageId;
    }

    /**
     * Constructs a new Message with the specified details.
     *
     * @param messageId the unique identifier of the message
     * @param sender the sender of the message
     * @param receiver the receiver of the message
     * @param message the content of the message
     * @param timestamp the timestamp of the message
     */
    public Message(Long messageId, User sender, User receiver, String message, Timestamp timestamp) {
      this.messageId = messageId;
      this.message = message;
      this.sender = sender;
      this.receiver = receiver;
      this.timestamp = timestamp;
    }
  }