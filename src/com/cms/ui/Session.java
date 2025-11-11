/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cms.ui;

/**
 *
 * @author New
 */
public class Session {
    private static int userId;
    private static String role;
    private static int linkedId; // PatientID or DoctorID

    public static int getUserId() {
        return userId;
    }

    public static void setUserId(int id) {
        userId = id;
    }

    public static String getRole() {
        return role;
    }

    public static void setRole(String r) {
        role = r;
    }

    public static int getLinkedId() {
        return linkedId;
    }

    public static void setLinkedId(int id) {
        linkedId = id;
    }

    public static void clear() {
        userId = 0;
        role = null;
        linkedId = 0;
    }
}

