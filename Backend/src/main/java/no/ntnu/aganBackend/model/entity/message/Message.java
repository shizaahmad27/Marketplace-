package no.ntnu.aganBackend.model.entity.message;

 import jakarta.persistence.*;
 import io.swagger.v3.oas.annotations.media.Schema;
 import lombok.Getter;
 import lombok.Setter;
 import lombok.NoArgsConstructor;
 import lombok.AllArgsConstructor;
 import lombok.Builder;
 import no.ntnu.aganBackend.model.entity.user.User;

 import java.sql.Timestamp;

 /**
  * Entity representing a message.
  */
 @Getter
 @Setter
 @NoArgsConstructor
 @Entity
 @Table(name = "messages")
 @Schema(description = "Entity representing a message")
 @Builder
 public class Message {

     @Id
     @GeneratedValue(strategy = GenerationType.IDENTITY)
     @Schema(description = "The unique identifier of the message")
     private Long id;

     @ManyToOne(fetch = FetchType.EAGER)
     @JoinColumn(name = "sender_id", nullable = false)
     @Schema(description = "The sender of the message")
     private User sender;

     @ManyToOne(fetch = FetchType.EAGER)
     @JoinColumn(name = "receiver_id", nullable = false)
     @Schema(description = "The receiver of the message")
     private User receiver;

     @Column(columnDefinition = "TEXT")
     @Schema(description = "The message content")
     private String message;

     @Schema(description = "The timestamp of the message")
     private Timestamp timestamp;

     @Schema(description = "Whether the message has been read")
     private boolean seen = false;

     @Column(name = "item_id")
     @Schema(description = "The ID of the item this message is about (if applicable)")
     private Long itemId;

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

     /**
      * Constructs a new Message with all fields.
      */
     @Builder
     public Message(Long id, User sender, User receiver, String message, Timestamp timestamp, boolean seen, Long itemId) {
         this.id = id;
         this.sender = sender;
         this.receiver = receiver;
         this.message = message;
         this.timestamp = timestamp;
         this.seen = seen;
         this.itemId = itemId;
     }
 }