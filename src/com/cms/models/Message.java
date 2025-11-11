/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cms.models;

import java.time.LocalDateTime;

public class Message {
    private int messageId;
    private int appointmentId;
    private int senderId;
    private String senderType;
    private String senderName;
    private String messageText;
    private String messageType;
    private String filePath;
    private boolean isRead;
    private LocalDateTime createdAt;
    
    public Message(int messageId, int appointmentId, int senderId, String senderType, 
                  String senderName, String messageText, String messageType, 
                  String filePath, boolean isRead, LocalDateTime createdAt) {
        this.messageId = messageId;
        this.appointmentId = appointmentId;
        this.senderId = senderId;
        this.senderType = senderType;
        this.senderName = senderName;
        this.messageText = messageText;
        this.messageType = messageType;
        this.filePath = filePath;
        this.isRead = isRead;
        this.createdAt = createdAt;
    }
    
    // Getters and setters
    public int getMessageId() { return messageId; }
    public void setMessageId(int messageId) { this.messageId = messageId; }
    
    public int getAppointmentId() { return appointmentId; }
    public void setAppointmentId(int appointmentId) { this.appointmentId = appointmentId; }
    
    public int getSenderId() { return senderId; }
    public void setSenderId(int senderId) { this.senderId = senderId; }
    
    public String getSenderType() { return senderType; }
    public void setSenderType(String senderType) { this.senderType = senderType; }
    
    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }
    
    public String getMessageText() { return messageText; }
    public void setMessageText(String messageText) { this.messageText = messageText; }
    
    public String getMessageType() { return messageType; }
    public void setMessageType(String messageType) { this.messageType = messageType; }
    
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    
    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}