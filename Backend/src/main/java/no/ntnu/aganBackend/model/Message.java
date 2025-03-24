package no.ntnu.aganBackend.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
@Schema
public class Message {
  @Id
  Long messageId;

  public Message() {
  }

  public Message(Long messageId) {
    this.messageId = messageId;
  }


}
