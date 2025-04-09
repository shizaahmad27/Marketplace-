package no.ntnu.aganBackend.persistence.dto.message;

    import lombok.Data;

    /**
     * <h3>MessageRequest</h3>
     * <p>Data Transfer Object that carries message creation information from client to server.</p>
     *
     * Responsibility: Encapsulates the minimal data required to send a new message between users.
     *
     */
    @Data
    public class MessageRequest {
        /**
         * The ID of the user who will receive the message.
         */
        private Long receiverId;  // Changed from recipientId

        /**
         * The content of the message.
         */
        private String message;

        /**
         * The ID of the item associated with this message, if any.
         * This allows messages to reference specific items in the system.
         */
        private Long itemId;
    }