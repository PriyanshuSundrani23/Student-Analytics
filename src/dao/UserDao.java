package dao;

import api.SupabaseClient;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import model.User;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class UserDao {

    private static final Logger LOGGER = Logger.getLogger(UserDao.class.getName());
    private static final String USERS_ENDPOINT = "/rest/v1/users";
    private final Gson gson;

    public UserDao() {
        this.gson = new Gson();
    }

    public User getUserByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            LOGGER.warning("Valid username mapping required for database extraction.");
            return null;
        }

        try {
            // Using PostgREST eq query constraint filtering down exactly to 1 payload
            String endpoint = USERS_ENDPOINT + "?username=eq." + escapeJson(username) + "&select=*";
            String response = SupabaseClient.get(endpoint);

            if (response == null || response.trim().isEmpty()) {
                return null;
            }

            Type listType = new TypeToken<List<User>>(){}.getType();
            List<User> users = gson.fromJson(response, listType);

            // Constraint check extracting solely the matching user since SQL ensures uniqueness locally
            if (users != null && !users.isEmpty() && users.get(0) != null) {
                return users.get(0);
            }
            return null;

        } catch (JsonSyntaxException e) {
            LOGGER.severe("Malformed user payload schema mapping JSON restricted parse bounds: " + e.getMessage());
            return null;
        } catch (RuntimeException e) {
            LOGGER.severe("Network bounds trap aborted user fetch operations: " + e.getMessage());
            return null;
        }
    }

    private String escapeJson(String input) {
        return (input == null) ? "" : input.replace("\"", "\\\"");
    }
}
