package no.ntnu.aganBackend.persistence.dto.message;

    import lombok.Data;

    /**
     * <h3>MessageDTO</h3>
     * <p>Data Transfer Object that represents a message with complete information from server to client.</p>
     *
     * Responsibility: Encapsulates complete message data for transfer, including all metadata needed for display.
     *
     * @see {@code Message} The entity class this DTO is mapped from
     * @see {@code MessageController} The controller that processes this DTO
     * @see {@code MessageService} The service that handles business logic with this DTO
     */
    @Data
    public class MessageDTO {
        /**
         * The unique identifier of the message.
         */
        private Long id;

        /**
         * The ID of the user who sent the message.
         */
        private Long senderId;

        /**
         * The ID of the user who received the message.
         */
        private Long receiverId;

        /**
         * The display name of the sender.
         */
        private String senderName;

        /**
         * The display name of the receiver.
         */
        private String receiverName;

        /**
         * The actual text content of the message.
         */
        private String content;

        /**
         * When the message was sent, formatted as a string.
         */
        private String timestamp;

        /**
         * Whether the message has been read by the recipient.
         */
        private boolean read;

        /**
         * The ID of any item associated with this message, if applicable.
         * This allows messages to reference specific items in the system.
         */
        private Long itemId;
    }