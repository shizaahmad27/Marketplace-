package no.ntnu.aganBackend.model.websocket;

  import io.swagger.v3.oas.annotations.media.Schema;
  import lombok.AllArgsConstructor;
  import lombok.Getter;
  import lombok.NoArgsConstructor;
  import lombok.Setter;

  /**
   * Represents a receipt for a read message.
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @AllArgsConstructor
  @Schema(description = "Represents a receipt for a read message")
  public class ReadReceipt {
    @Schema(description = "ID of the message that was read")
    private Long messageId;

    @Schema(description = "ID of the user who read the message")
    private Long readerId;
  }