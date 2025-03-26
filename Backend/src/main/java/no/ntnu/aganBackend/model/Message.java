package no.ntnu.aganBackend.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.sql.Timestamp;

@Entity
@Schema
public class Message {
  @Id
  Long messageId;

  String senderEmail;
  String receiverEmail;
  String message;
  Timestamp timestamp;

  public Message() {
  }

  public Message(Long messageId, String senderEmail, String receiverEmail, String message, Timestamp timestamp) {
    this.messageId = messageId;
    this.message = message;
    this.senderEmail = senderEmail;
    this.receiverEmail = receiverEmail;
    this.timestamp = timestamp;
  }


}
