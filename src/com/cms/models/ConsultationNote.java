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

public class ConsultationNote {
    private int noteID;
    private int appointmentID;
    private int doctorID;
    private String medicalNotes;
    private String diagnosis;
    private String prescription;
    private LocalDateTime createdAt;
    
    public ConsultationNote() {}
    
    public ConsultationNote(int noteID, int appointmentID, int doctorID, String medicalNotes, 
                           String diagnosis, String prescription, LocalDateTime createdAt) {
        this.noteID = noteID;
        this.appointmentID = appointmentID;
        this.doctorID = doctorID;
        this.medicalNotes = medicalNotes;
        this.diagnosis = diagnosis;
        this.prescription = prescription;
        this.createdAt = createdAt;
    }
    
    // Getters and Setters
    public int getNoteID() { return noteID; }
    public void setNoteID(int noteID) { this.noteID = noteID; }
    
    public int getAppointmentID() { return appointmentID; }
    public void setAppointmentID(int appointmentID) { this.appointmentID = appointmentID; }
    
    public int getDoctorID() { return doctorID; }
    public void setDoctorID(int doctorID) { this.doctorID = doctorID; }
    
    public String getMedicalNotes() { return medicalNotes; }
    public void setMedicalNotes(String medicalNotes) { this.medicalNotes = medicalNotes; }
    
    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }
    
    public String getPrescription() { return prescription; }
    public void setPrescription(String prescription) { this.prescription = prescription; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}