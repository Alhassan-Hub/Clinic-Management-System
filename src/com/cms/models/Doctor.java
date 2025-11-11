/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cms.models;

/**
 *
 * @author New
 */
public class Doctor {
    private int doctorID;
    private String fullName;
    private String specialty;
    private String phone;
    private String email;
    private String availability;
    
    public Doctor() {}
    
    public Doctor(int doctorID, String fullName, String specialty, String phone, String email, String availability) {
        this.doctorID = doctorID;
        this.fullName = fullName;
        this.specialty = specialty;
        this.phone = phone;
        this.email = email;
        this.availability = availability;
    }
    
    // Getters and Setters
    public int getDoctorID() { return doctorID; }
    public void setDoctorID(int doctorID) { this.doctorID = doctorID; }
    
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    
    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getAvailability() { return availability; }
    public void setAvailability(String availability) { this.availability = availability; }
    
    @Override
    public String toString() {
        return fullName + " - " + specialty;
    }
}