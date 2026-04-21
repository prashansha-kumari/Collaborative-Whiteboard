package model;

/**
 * Message Model
 */
public class Message {

    private int messageId;
    private int sessionId;
    private int userId;
    private String message;

    public Message() {}

    public Message(int sessionId, int userId, String message) {
        this.sessionId = sessionId;
        this.userId = userId;
        this.message = message;
    }

    // Getters & Setters

    public int getMessageId() { return messageId; }
    public void setMessageId(int messageId) { this.messageId = messageId; }

    public int getSessionId() { return sessionId; }
    public void setSessionId(int sessionId) { this.sessionId = sessionId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}