/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cms.services;

import com.cms.models.Message;
import com.cms.models.MessageTemplate;
import com.cms.db.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MessageService {
    
    // Get messages for an appointment
    public static List<Message> getMessagesForAppointment(int appointmentId) {
        List<Message> messages = new ArrayList<>();
        String sql = """
            SELECT m.*, 
                   CASE 
                       WHEN m.SenderType = 'Doctor' THEN d.FullName
                       ELSE p.Username
                   END as SenderName
            FROM Messages m
            LEFT JOIN Doctors d ON m.SenderID = d.DoctorID AND m.SenderType = 'Doctor'
            LEFT JOIN Patients p ON m.SenderID = p.PatientID AND m.SenderType = 'Patient'
            WHERE m.AppointmentID = ?
            ORDER BY m.CreatedAt ASC
            """;
            
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, appointmentId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Message message = new Message(
                    rs.getInt("MessageID"),
                    rs.getInt("AppointmentID"),
                    rs.getInt("SenderID"),
                    rs.getString("SenderType"),
                    rs.getString("SenderName"),
                    rs.getString("MessageText"),
                    rs.getString("MessageType"),
                    rs.getString("FilePath"),
                    rs.getBoolean("IsRead"),
                    rs.getTimestamp("CreatedAt").toLocalDateTime()
                );
                messages.add(message);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return messages;
    }
    
    // Send a new message
    public static boolean sendMessage(int appointmentId, int senderId, String senderType, 
                                    String messageText, String messageType, String filePath) {
        String sql = "INSERT INTO Messages (AppointmentID, SenderID, SenderType, MessageText, MessageType, FilePath) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, appointmentId);
            stmt.setInt(2, senderId);
            stmt.setString(3, senderType);
            stmt.setString(4, messageText);
            stmt.setString(5, messageType);
            stmt.setString(6, filePath);
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Get message templates for a doctor
    public static List<MessageTemplate> getTemplatesForDoctor(int doctorId) {
        List<MessageTemplate> templates = new ArrayList<>();
        String sql = "SELECT * FROM MessageTemplates WHERE DoctorID = ? ORDER BY Category, TemplateName";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, doctorId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                MessageTemplate template = new MessageTemplate(
                    rs.getInt("TemplateID"),
                    rs.getInt("DoctorID"),
                    rs.getString("TemplateName"),
                    rs.getString("TemplateText"),
                    rs.getString("Category"),
                    rs.getTimestamp("CreatedAt").toLocalDateTime()
                );
                templates.add(template);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return templates;
    }
    
    // Mark messages as read
    public static void markMessagesAsRead(int appointmentId, String readerType) {
        String sql = "UPDATE Messages SET IsRead = 1 WHERE AppointmentID = ? AND SenderType != ? AND IsRead = 0";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, appointmentId);
            stmt.setString(2, readerType);
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}