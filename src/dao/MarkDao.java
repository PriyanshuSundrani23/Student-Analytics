package dao;

import api.SupabaseClient;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import model.Mark;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class MarkDao {

    private static final Logger LOGGER = Logger.getLogger(MarkDao.class.getName());
    private static final String MARKS_ENDPOINT = "/rest/v1/marks";
    private final Gson gson;

    public MarkDao() {
        this.gson = new Gson();
    }

    public List<Mark> getAllMarks() {
        try {
            String response = SupabaseClient.get(MARKS_ENDPOINT + "?select=*");

            if (response == null || response.trim().isEmpty()) {
                return new ArrayList<>();
            }

            Type listType = new TypeToken<List<Mark>>(){}.getType();
            List<Mark> marks = gson.fromJson(response, listType);

            if (marks == null) {
                return new ArrayList<>();
            }

            marks.removeIf(m -> m == null);
            return marks;

        } catch (JsonSyntaxException e) {
            LOGGER.severe("JSON Syntax mapping error isolating Mark objects: " + e.getMessage());
            return new ArrayList<>();
        } catch (RuntimeException e) {
            LOGGER.severe("Network retrieval fault extracting Marks schema: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
