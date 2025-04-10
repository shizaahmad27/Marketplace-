package no.ntnu.aganBackend.model.websocket;

  import io.swagger.v3.oas.annotations.media.Schema;
  import lombok.AllArgsConstructor;
  import lombok.Builder;
  import lombok.Getter;
  import lombok.NoArgsConstructor;
  import lombok.Setter;

  import java.util.Date;

  /**
   * Represents a chat message sent between users.
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @AllArgsConstructor
  @Builder
  @Schema(description = "Represents a chat message sent between users")
  public class ChatMessage {
    @Schema(description = "Unique identifier for the message")
    private Long id;

    @Schema(description = "ID of the message sender")
    private Long senderId;

    @Schema(description = "ID of the message recipient")
    private Long receiverId;

    @Schema(description = "The message content")
    private String content;

    @Schema(description = "When the message was sent")
    private Date timestamp;

    @Schema(description = "Whether the message has been read")
    private boolean read;

    @Schema(description = "Optional ID of the item this message refers to")
    private Long itemId;
  }