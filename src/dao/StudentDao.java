package dao;

import api.SupabaseClient;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import model.Student;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class StudentDao {

    private static final Logger LOGGER = Logger.getLogger(StudentDao.class.getName());
    private static final String STUDENTS_ENDPOINT = "/rest/v1/students";
    private final Gson gson;

    public StudentDao() {
        this.gson = new Gson();
    }

    public boolean addStudent(Student student) {
        if (student == null) {
            LOGGER.warning("Attempted to add a null student. Operation aborted.");
            return false;
        }

        try {
            String jsonBody = String.format("{\"name\": \"%s\", \"course\": \"%s\"}", 
                                           escapeJson(student.getName()), 
                                           escapeJson(student.getCourse()));
            
            SupabaseClient.post(STUDENTS_ENDPOINT, jsonBody);
            return true;
        } catch (RuntimeException e) {
            LOGGER.severe("Failed to add student to database: " + e.getMessage());
            return false;
        }
    }

    public List<Student> getAllStudents() {
        try {
            String response = SupabaseClient.get(STUDENTS_ENDPOINT + "?select=*");

            if (response == null || response.trim().isEmpty()) {
                LOGGER.warning("Empty response received from database.");
                return new ArrayList<>();
            }

            Type listType = new TypeToken<List<Student>>(){}.getType();
            List<Student> students = gson.fromJson(response, listType);

            if (students == null) {
                return new ArrayList<>();
            }

            students.removeIf(s -> s == null);
            for (Student s : students) {
                if (s.getName() == null) s.setName("Unknown");
                if (s.getCourse() == null) s.setCourse("Unknown");
            }

            return students;

        } catch (JsonSyntaxException e) {
            LOGGER.severe("Malformed JSON response prevented parsing: " + e.getMessage());
            return new ArrayList<>();
        } catch (RuntimeException e) {
            LOGGER.severe("Failed to retrieve students from database: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public boolean updateStudent(Student student) {
        if (student == null || student.getId() <= 0) {
            LOGGER.warning("Valid student model with valid ID required for update operation.");
            return false;
        }

        try {
            String endpoint = STUDENTS_ENDPOINT + "?id=eq." + student.getId();
            String jsonBody = String.format("{\"name\": \"%s\", \"course\": \"%s\"}", 
                                           escapeJson(student.getName()), 
                                           escapeJson(student.getCourse()));
            
            SupabaseClient.patch(endpoint, jsonBody);
            return true;
        } catch (RuntimeException e) {
            LOGGER.severe("Failed to update student ID [" + student.getId() + "] mapping: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteStudent(int id) {
        if (id <= 0) {
            LOGGER.warning("Valid non-zero ID mapped required for deletion restriction check.");
            return false;
        }

        try {
            String endpoint = STUDENTS_ENDPOINT + "?id=eq." + id;
            SupabaseClient.delete(endpoint);
            return true;
        } catch (RuntimeException e) {
            LOGGER.severe("Failed to seamlessly dump deleting ID bounds [" + id + "]: " + e.getMessage());
            return false;
        }
    }

    private String escapeJson(String input) {
        return (input == null) ? "" : input.replace("\"", "\\\"");
    }
}
