/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cms.models;

import java.time.LocalDateTime;

public class MessageTemplate {
    private int templateId;
    private int doctorId;
    private String templateName;
    private String templateText;
    private String category;
    private LocalDateTime createdAt;
    
    public MessageTemplate(int templateId, int doctorId, String templateName, 
                          String templateText, String category, LocalDateTime createdAt) {
        this.templateId = templateId;
        this.doctorId = doctorId;
        this.templateName = templateName;
        this.templateText = templateText;
        this.category = category;
        this.createdAt = createdAt;
    }
    
    // Getters and setters
    public int getTemplateId() { return templateId; }
    public void setTemplateId(int templateId) { this.templateId = templateId; }
    
    public int getDoctorId() { return doctorId; }
    public void setDoctorId(int doctorId) { this.doctorId = doctorId; }
    
    public String getTemplateName() { return templateName; }
    public void setTemplateName(String templateName) { this.templateName = templateName; }
    
    public String getTemplateText() { return templateText; }
    public void setTemplateText(String templateText) { this.templateText = templateText; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}