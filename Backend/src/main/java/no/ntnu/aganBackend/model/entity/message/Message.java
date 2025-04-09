package no.ntnu.aganBackend.model.entity.message;

import jakarta.persistence.*;
import io.swagger.v3.oas.annotations.media.Schema;
import no.ntnu.aganBackend.model.entity.user.User;

import java.sql.Timestamp;

/**
 * Entity representing a message.
 */
@Entity
@Table(name = "messages")
@Schema(description = "Entity representing a message")
public class Message {

    /**
     * The unique identifier of the message.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "The unique identifier of the message")
    private Long id;

    /**
     * The sender of the message.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "sender_id", nullable = false)
    @Schema(description = "The sender of the message")
    private User sender;

    /**
     * The receiver of the message.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "receiver_id", nullable = false)
    @Schema(description = "The receiver of the message")
    private User receiver;

    /**
     * The content of the message.
     */
    @Column(columnDefinition = "TEXT")
    @Schema(description = "The message content")
    private String message;

    /**
     * The timestamp when the message was sent.
     */
    @Schema(description = "The timestamp of the message")
    private Timestamp timestamp;

    /**
     * Whether the message has been read by the receiver.
     */
    @Schema(description = "Whether the message has been read")
    private boolean seen = false;

    @Column(name = "item_id")
    private Long itemId;


    /**
     * Default constructor.
     */
    public Message() {
    }

    /**
     * Constructs a new Message with the specified details.
     *
     * @param id the unique identifier of the message
     * @param sender the sender of the message
     * @param receiver the receiver of the message
     * @param message the content of the message
     * @param timestamp the timestamp of the message
     */
    public Message(Long id, User sender, User receiver, String message, Timestamp timestamp) {
        this.id = id;
        this.sender = sender;
        this.receiver = receiver;
        this.message = message;
        this.timestamp = timestamp;
        this.seen = false;
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long messageId) {
        this.id = messageId;
    }

    public User getSender() {
        return sender;
    }

    public void setSender(User sender) {
        this.sender = sender;
    }

    public User getReceiver() {
        return receiver;
    }

    public void setReceiver(User receiver) {
        this.receiver = receiver;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isSeen() {
        return seen;
    }

    public void setSeen(boolean seen) {
        this.seen = seen;
    }

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }
}