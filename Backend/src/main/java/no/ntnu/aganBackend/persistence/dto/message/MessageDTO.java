package no.ntnu.aganBackend.persistence.dto.message;

    import lombok.Data;

    /**
     * <h3>MessageDTO</h3>
     * <p>Data Transfer Object that represents a message with complete information from server to client.</p>
     *
     * Responsibility: Encapsulates complete message data for transfer, including all metadata needed for display.
     *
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


        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public Long getSenderId() {
            return senderId;
        }

        public void setSenderId(Long senderId) {
            this.senderId = senderId;
        }

        public Long getReceiverId() {
            return receiverId;
        }

        public void setReceiverId(Long receiverId) {
            this.receiverId = receiverId;
        }

        public String getSenderName() {
            return senderName;
        }

        public void setSenderName(String senderName) {
            this.senderName = senderName;
        }

        public String getReceiverName() {
            return receiverName;
        }

        public void setReceiverName(String receiverName) {
            this.receiverName = receiverName;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }

        public String getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(String timestamp) {
            this.timestamp = timestamp;
        }

        public boolean isRead() {
            return read;
        }

        public void setRead(boolean read) {
            this.read = read;
        }

        public Long getItemId() {
            return itemId;
        }

        public void setItemId(Long itemId) {
            this.itemId = itemId;
        }
    }

