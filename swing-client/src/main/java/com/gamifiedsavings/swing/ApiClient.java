package com.gamifiedsavings.swing;

import org.json.JSONObject;
import org.json.JSONArray;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class ApiClient {
    private static final String BASE_URL = "http://localhost:8080/api";
    private String authToken;

    public void setAuthToken(String token) {
        this.authToken = token;
    }

    public String getAuthToken() {
        return authToken;
    }

    public void clearAuthToken() {
        this.authToken = null;
    }

    private HttpURLConnection createConnection(String endpoint, String method) throws IOException {
        URL url = new URL(BASE_URL + endpoint);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod(method);
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("Accept", "application/json");

        if (authToken != null && !authToken.isEmpty()) {
            connection.setRequestProperty("Authorization", "Bearer " + authToken);
        }

        connection.setDoOutput(true);
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(10000);
        return connection;
    }

    private String readResponse(BufferedReader reader) throws IOException {
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            response.append(line);
        }
        return response.toString();
    }

    public JSONObject login(String username, String password) throws IOException {
        JSONObject requestBody = new JSONObject();
        requestBody.put("username", username);
        requestBody.put("password", password);

        HttpURLConnection connection = createConnection("/auth/signin", "POST");

        try (OutputStream os = connection.getOutputStream()) {
            byte[] input = requestBody.toString().getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }

        int responseCode = connection.getResponseCode();
        if (responseCode == HttpURLConnection.HTTP_OK) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
                String response = readResponse(reader);
                JSONObject jsonResponse = new JSONObject(response);
                if (jsonResponse.has("token")) {
                    setAuthToken(jsonResponse.getString("token"));
                }
                return jsonResponse;
            }
        } else {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getErrorStream()))) {
                String errorResponse = readResponse(reader);
                JSONObject errorJson = new JSONObject(errorResponse);
                throw new IOException(errorJson.optString("error", "Login failed"));
            }
        }
    }

    public JSONObject register(String username, String email, String password, String firstName, String lastName) throws IOException {
        JSONObject requestBody = new JSONObject();
        requestBody.put("username", username);
        requestBody.put("email", email);
        requestBody.put("password", password);
        requestBody.put("firstName", firstName);
        requestBody.put("lastName", lastName);

        HttpURLConnection connection = createConnection("/auth/signup", "POST");

        try (OutputStream os = connection.getOutputStream()) {
            byte[] input = requestBody.toString().getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }

        int responseCode = connection.getResponseCode();
        if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
                String response = readResponse(reader);
                return new JSONObject(response);
            }
        } else {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getErrorStream()))) {
                String errorResponse = readResponse(reader);
                JSONObject errorJson = new JSONObject(errorResponse);
                throw new IOException(errorJson.optString("error", "Registration failed"));
            }
        }
    }

    public JSONObject getUserProfile() throws IOException {
        HttpURLConnection connection = createConnection("/user/profile", "GET");
        connection.setRequestMethod("GET");

        int responseCode = connection.getResponseCode();
        if (responseCode == HttpURLConnection.HTTP_OK) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
                String response = readResponse(reader);
                return new JSONObject(response);
            }
        } else {
            throw new IOException("Failed to get user profile");
        }
    }

    public JSONArray getGoals() throws IOException {
        HttpURLConnection connection = createConnection("/goals", "GET");
        connection.setRequestMethod("GET");

        int responseCode = connection.getResponseCode();
        if (responseCode == HttpURLConnection.HTTP_OK) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
                String response = readResponse(reader);
                return new JSONArray(response);
            }
        } else {
            throw new IOException("Failed to get goals");
        }
    }

    public JSONObject getDashboard() throws IOException {
        HttpURLConnection connection = createConnection("/user/dashboard", "GET");
        connection.setRequestMethod("GET");
        int responseCode = connection.getResponseCode();
        if (responseCode == HttpURLConnection.HTTP_OK) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
                String response = readResponse(reader);
                return new JSONObject(response);
            }
        } else {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getErrorStream()))) {
                String errorResponse = readResponse(reader);
                JSONObject errorJson = new JSONObject(errorResponse);
                throw new IOException(errorJson.optString("error", "Failed to load dashboard"));
            }
        }
    }

    public JSONObject createGoal(String name, String description, double amount, String targetDate, String priority) throws IOException {
        JSONObject requestBody = new JSONObject();
        // Match backend DTO field names
        requestBody.put("goalName", name);
        requestBody.put("description", description);
        requestBody.put("targetAmount", amount);
        requestBody.put("targetDate", targetDate);
        requestBody.put("priority", priority);

        HttpURLConnection connection = createConnection("/goals", "POST");

        try (OutputStream os = connection.getOutputStream()) {
            byte[] input = requestBody.toString().getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }

        int responseCode = connection.getResponseCode();
        if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
                String response = readResponse(reader);
                return new JSONObject(response);
            }
        } else {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getErrorStream()))) {
                String errorResponse = readResponse(reader);
                JSONObject errorJson = new JSONObject(errorResponse);
                throw new IOException(errorJson.optString("error", "Failed to create goal"));
            }
        }
    }
}
