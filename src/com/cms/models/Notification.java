/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cms.models;

/**
 *
 * @author New
 */
import java.time.LocalDateTime;

public class Notification {
    private int notificationID;
    private int patientID;
    private Integer doctorID;
    private String title;
    private String message;
    private String notificationType;
    private boolean isRead;
    private LocalDateTime createdAt;
    
    public Notification() {}
    
    public Notification(int notificationID, int patientID, Integer doctorID, String title, 
                       String message, String notificationType, boolean isRead, LocalDateTime createdAt) {
        this.notificationID = notificationID;
        this.patientID = patientID;
        this.doctorID = doctorID;
        this.title = title;
        this.message = message;
        this.notificationType = notificationType;
        this.isRead = isRead;
        this.createdAt = createdAt;
    }
    
    // Getters and Setters
    public int getNotificationID() { return notificationID; }
    public void setNotificationID(int notificationID) { this.notificationID = notificationID; }
    
    public int getPatientID() { return patientID; }
    public void setPatientID(int patientID) { this.patientID = patientID; }
    
    public Integer getDoctorID() { return doctorID; }
    public void setDoctorID(Integer doctorID) { this.doctorID = doctorID; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public String getNotificationType() { return notificationType; }
    public void setNotificationType(String notificationType) { this.notificationType = notificationType; }
    
    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}