/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cms.services;

/**
 *
 * @author New
 */


import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class ApiService {
    
    // DISABLE SSL CHECKING (For Localhost Development Only)
    static {
        try {
            javax.net.ssl.TrustManager[] trustAllCerts = new javax.net.ssl.TrustManager[]{
                new javax.net.ssl.X509TrustManager() {
                    public java.security.cert.X509Certificate[] getAcceptedIssuers() { return null; }
                    public void checkClientTrusted(java.security.cert.X509Certificate[] certs, String authType) {}
                    public void checkServerTrusted(java.security.cert.X509Certificate[] certs, String authType) {}
                }
            };
            javax.net.ssl.SSLContext sc = javax.net.ssl.SSLContext.getInstance("SSL");
            sc.init(null, trustAllCerts, new java.security.SecureRandom());
            javax.net.ssl.HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
            javax.net.ssl.HttpsURLConnection.setDefaultHostnameVerifier((hostname, session) -> true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // ⚠ CHECK PORT: Ensure this matches your Visual Studio URL (7198)
    private static final String BASE_URL = "https://localhost:7198/api"; 
    
    // Global Storage for Session Data
    public static String CURRENT_TOKEN = "";
    public static String CURRENT_ROLE = "";
    public static String CURRENT_USER = "";
    public static int CURRENT_LINKED_ID = 0; 

    private static final Gson gson = new Gson();

    // ==========================================
    // 1. LOGIN METHOD
    // ==========================================
    public static boolean login(String email, String password) {
        try {
            URL url = new URL(BASE_URL + "/Auth/Login");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Accept", "application/json");
            conn.setDoOutput(true);

            JsonObject jsonRequest = new JsonObject();
            jsonRequest.addProperty("email", email);
            jsonRequest.addProperty("password", password);
            String jsonInputString = gson.toJson(jsonRequest);

            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonInputString.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "utf-8"));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) response.append(line.trim());

                JsonObject jsonResponse = gson.fromJson(response.toString(), JsonObject.class);
                
                CURRENT_TOKEN = jsonResponse.get("token").getAsString();
                CURRENT_ROLE = jsonResponse.get("role").getAsString();
                CURRENT_USER = jsonResponse.get("username").getAsString();
                
                if (jsonResponse.has("linkedID") && !jsonResponse.get("linkedID").isJsonNull()) {
                    CURRENT_LINKED_ID = jsonResponse.get("linkedID").getAsInt();
                }

                System.out.println("Login Successful! Token: " + CURRENT_TOKEN);
                return true;
            } else {
                System.out.println("Login Failed. Code: " + responseCode);
                return false;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ==========================================
    // 2. BOOK APPOINTMENT METHOD (THIS WAS MISSING!)
    // ==========================================
    // Update arguments to accept timeSlot and department
    public static boolean bookAppointment(int doctorId, String date, String reason, String timeSlot, String department) {
        try {
            URL url = new URL(BASE_URL + "/Appointments");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + CURRENT_TOKEN);
            conn.setDoOutput(true);

            // Create JSON with ALL fields
            JsonObject jsonRequest = new JsonObject();
            jsonRequest.addProperty("doctorID", doctorId);
            jsonRequest.addProperty("appointmentDate", date);
            jsonRequest.addProperty("reason", reason);
            
            // ADD THESE:
            jsonRequest.addProperty("timeSlot", timeSlot);
            jsonRequest.addProperty("department", department);
            
            String jsonInputString = gson.toJson(jsonRequest);

            // ... (Rest of the code stays exactly the same) ...
             try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonInputString.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            int responseCode = conn.getResponseCode();
            if (responseCode == 200 || responseCode == 201) {
                return true;
            } else {
                return false;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}