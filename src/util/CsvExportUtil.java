package util;

import model.Student;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.logging.Logger;

public class CsvExportUtil {
    private static final Logger LOGGER = Logger.getLogger(CsvExportUtil.class.getName());

    public static boolean exportToCsv(List<Student> students, File file) {
        if (students == null || file == null) return false;

        try (FileWriter writer = new FileWriter(file)) {
            writer.append("ID,Name,Course\n");
            for (Student student : students) {
                writer.append(String.valueOf(student.getId()))
                      .append(",")
                      .append(escapeSpecialCharacters(student.getName()))
                      .append(",")
                      .append(escapeSpecialCharacters(student.getCourse()))
                      .append("\n");
            }
            LOGGER.info("Successfully exported " + students.size() + " logical entities locally bounded to CSV format.");
            return true;
        } catch (IOException e) {
            LOGGER.severe("Input/Output logic failure mapping local bounding paths during export phase: " + e.getMessage());
            return false;
        }
    }

    private static String escapeSpecialCharacters(String data) {
        if (data == null) return "";
        String escapedData = data.replaceAll("\\R", " ");
        if (data.contains(",") || data.contains("\"") || data.contains("'")) {
            data = data.replace("\"", "\"\"");
            escapedData = "\"" + data + "\"";
        }
        return escapedData;
    }
}
