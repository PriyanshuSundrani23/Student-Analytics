package dao;

import api.SupabaseClient;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import model.Attendance;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class AttendanceDao {

    private static final Logger LOGGER = Logger.getLogger(AttendanceDao.class.getName());
    private static final String ATTENDANCE_ENDPOINT = "/rest/v1/attendance";
    private final Gson gson;

    public AttendanceDao() {
        this.gson = new Gson();
    }

    public List<Attendance> getAllAttendance() {
        try {
            String response = SupabaseClient.get(ATTENDANCE_ENDPOINT + "?select=*");

            if (response == null || response.trim().isEmpty()) {
                return new ArrayList<>();
            }

            Type listType = new TypeToken<List<Attendance>>(){}.getType();
            List<Attendance> attendances = gson.fromJson(response, listType);

            if (attendances == null) {
                return new ArrayList<>();
            }

            attendances.removeIf(a -> a == null);
            return attendances;

        } catch (JsonSyntaxException e) {
            LOGGER.severe("JSON Syntax mapping error isolating Attendance logs: " + e.getMessage());
            return new ArrayList<>();
        } catch (RuntimeException e) {
            LOGGER.severe("Network retrieval fault extracting Attendance schema parameter limits: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
