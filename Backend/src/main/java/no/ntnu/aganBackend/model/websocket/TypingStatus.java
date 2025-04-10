package no.ntnu.aganBackend.model.websocket;

    import io.swagger.v3.oas.annotations.media.Schema;
    import lombok.AllArgsConstructor;
    import lombok.Getter;
    import lombok.NoArgsConstructor;
    import lombok.Setter;

    /**
     * Represents the typing status of a user in a chat.
     */
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Represents the typing status of a user in a chat")
    public class TypingStatus {
      @Schema(description = "ID of the user who is typing")
      private Long senderId;

      @Schema(description = "ID of the user who will receive the typing notification")
      private Long receiverId;

      @Schema(description = "Optional ID of the item this chat refers to")
      private Long itemId;

      @Schema(description = "Whether the user is currently typing")
      private boolean typing;
    }