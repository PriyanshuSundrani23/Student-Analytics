package service;

import dao.StudentDao;
import model.Student;

import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

public class StudentService {
    
    private static final Logger LOGGER = Logger.getLogger(StudentService.class.getName());
    private final StudentDao studentDao;

    public StudentService(StudentDao studentDao) {
        if (studentDao == null) {
            LOGGER.severe("StudentDao dependency gracefully failed to inject.");
            throw new IllegalArgumentException("StudentDao cannot be null");
        }
        this.studentDao = studentDao;
    }

    public boolean addStudent(String name, String course) {
        if (!validateInput(name, course)) {
            return false;
        }

        try {
            Student student = new Student();
            student.setName(name.trim());
            student.setCourse(course.trim());
            
            boolean success = studentDao.addStudent(student);
            if (success) {
                LOGGER.info("Student insertion logical phase dispatched successfully.");
            }
            return success;
        } catch (Exception e) {
            LOGGER.severe("Unexpected constraint condition handling addition logic: " + e.getMessage());
            return false;
        }
    }

    public List<Student> getAllStudents() {
        try {
            LOGGER.info("Retrieving all current state registry parameters...");
            List<Student> students = studentDao.getAllStudents();
            LOGGER.info("Action Succeeded. Found " + students.size() + " logical entries.");
            return students;
        } catch (Exception e) {
            LOGGER.severe("Critical runtime error preventing population request constraints: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public boolean updateStudent(int id, String name, String course) {
        if (id <= 0) {
            LOGGER.warning("Invalid ID bound validation. Cannot dispatch update operation bounds.");
            return false;
        }
        if (!validateInput(name, course)) {
            return false;
        }

        try {
            Student student = new Student();
            student.setId(id);
            student.setName(name.trim());
            student.setCourse(course.trim());
            
            boolean success = studentDao.updateStudent(student);
            if (success) {
                LOGGER.info("Successfully requested update pipeline mapping mapping target ID: " + id);
            }
            return success;
        } catch (Exception e) {
            LOGGER.severe("Unhandled extraction sequence updating target entity: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteStudent(int id) {
        if (id <= 0) {
            LOGGER.warning("Invalid ID bound validation condition check. Cannot dispatch delete bounds.");
            return false;
        }

        try {
            boolean success = studentDao.deleteStudent(id);
            if (success) {
                LOGGER.info("Successfully wiped logic parameter bounds mapped target ID: " + id);
            }
            return success;
        } catch (Exception e) {
            LOGGER.severe("Unhandled parsing workflow bound deletion scope: " + e.getMessage());
            return false;
        }
    }

    private boolean validateInput(String name, String course) {
        if (name == null || name.trim().isEmpty()) {
            LOGGER.warning("Validation Failed: Empty or null explicit name inputs blocked safely.");
            return false;
        }
        if (course == null || course.trim().isEmpty()) {
            LOGGER.warning("Validation Failed: Empty or null explicit course mapping parameters blocked.");
            return false;
        }
        return true;
    }
}
