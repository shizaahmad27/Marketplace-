package no.ntnu.aganBackend.model.websocket;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents a generic WebSocket message with a type and payload.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Represents a generic WebSocket message with a type and payload")
public class WebSocketMessage {
  @Schema(description = "The type of the WebSocket message")
  private String type;

  @Schema(description = "The payload of the WebSocket message")
  private Object payload;
}