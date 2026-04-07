package api;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class SupabaseClient {

    private static final String BASE_URL = "https://jvcyxcxoldsdmcswvqwa.supabase.co";
    private static final String API_KEY = "sb_publishable_kFd6SJc9CFeXJWEztFXTvQ_I32cm2Ha";
    
    private static final int CONNECT_TIMEOUT_MS = 10000; // 10 seconds
    private static final int READ_TIMEOUT_MS = 30000;    // 30 seconds

    private SupabaseClient() {
        // Prevent instantiation of utility class
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    public static String get(String endpoint) {
        return executeRequest(endpoint, "GET", null);
    }

    public static String post(String endpoint, String jsonBody) {
        if (jsonBody == null || jsonBody.trim().isEmpty()) {
            throw new IllegalArgumentException("Request body cannot be null or empty for POST");
        }
        return executeRequest(endpoint, "POST", jsonBody);
    }

    public static String delete(String endpoint) {
        return executeRequest(endpoint, "DELETE", null);
    }

    public static String patch(String endpoint, String jsonBody) {
        if (jsonBody == null || jsonBody.trim().isEmpty()) {
            throw new IllegalArgumentException("Request body cannot be null or empty for PATCH");
        }
        return executeRequest(endpoint, "PATCH", jsonBody);
    }

    private static String executeRequest(String endpoint, String method, String jsonBody) {
        HttpURLConnection connection = null;
        try {
            URL url = new URL(BASE_URL + endpoint);
            connection = (HttpURLConnection) url.openConnection();
            
            // Connection validation & settings
            connection.setRequestMethod(method);
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);

            // Required HTTP Headers
            connection.setRequestProperty("apikey", API_KEY);
            connection.setRequestProperty("Authorization", "Bearer " + API_KEY);
            connection.setRequestProperty("Content-Type", "application/json");

            // Process Output Body for Methods that Mutate State
            if (jsonBody != null && (method.equals("POST") || method.equals("PATCH") || method.equals("PUT"))) {
                connection.setDoOutput(true);
                try (OutputStream os = connection.getOutputStream()) {
                    byte[] input = jsonBody.getBytes(StandardCharsets.UTF_8);
                    os.write(input, 0, input.length);
                }
            }

            int responseCode = connection.getResponseCode();
            return handleResponse(connection, responseCode, method, endpoint);
            
        } catch (IOException e) {
            System.err.printf("Network error while attempting to execute %s on %s: %s%n", 
                    method, endpoint, e.getMessage());
            throw new RuntimeException("API Request failed due to network IO issue", e);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private static String handleResponse(HttpURLConnection connection, int responseCode, String method, String endpoint) throws IOException {
        String responseBody = readStream(
                (responseCode >= 200 && responseCode < 300) 
                        ? connection.getInputStream() 
                        : connection.getErrorStream()
        );

        if (responseCode >= 200 && responseCode < 300) {
            // Success responses: 200 OK, 201 Created, 204 No Content
            return responseBody;
        }

        // Production-level exhaustive error handling for exact specified codes
        String errorContext = String.format("HTTP %d error during %s request to %s. Response Details: %s", 
                responseCode, method, endpoint, responseBody);

        switch (responseCode) {
            case 400:
                System.err.println("Bad Request (400): The server could not understand the request due to invalid syntax. " + errorContext);
                break;
            case 401:
                System.err.println("Unauthorized (401): Authentication failed. Check your API key. " + errorContext);
                break;
            case 404:
                System.err.println("Not Found (404): The server can not find the requested resource. " + errorContext);
                break;
            case 500:
                System.err.println("Internal Server Error (500): The server has encountered a situation it does not know how to handle. " + errorContext);
                break;
            default:
                System.err.println("Unhandled Error Code (" + responseCode + "): " + errorContext);
                break;
        }
        
        throw new RuntimeException(errorContext);
    }

    private static String readStream(InputStream is) throws IOException {
        if (is == null) {
            return "";
        }
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line.trim());
            }
            return response.toString();
        }
    }
}
