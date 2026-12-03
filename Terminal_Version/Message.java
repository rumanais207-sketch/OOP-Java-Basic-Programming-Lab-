public class Message {
    private String senderId;
    private String receiverId;
    private String messageText;
    private String timestamp;

    public Message(String senderId, String receiverId, String messageText, String timestamp) {
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.messageText = messageText;
        this.timestamp = timestamp;
    }

    public String getSenderId() {
        return senderId;
    }

    public String getReceiverId() {
        return receiverId;
    }

    public String getMessageText() {
        return messageText;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void displayMessage() {
        System.out.println("[" + timestamp + "] From " + senderId + ": " + messageText);
    }
}