package service;

import dao.AttendanceDao;
import dao.MarkDao;
import dao.StudentDao;
import model.Attendance;
import model.Mark;
import model.Student;

import java.util.*;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class AnalyticsService {
    
    private static final Logger LOGGER = Logger.getLogger(AnalyticsService.class.getName());

    private final StudentDao studentDao;
    private final MarkDao markDao;
    private final AttendanceDao attendanceDao;

    public AnalyticsService(StudentDao studentDao, MarkDao markDao, AttendanceDao attendanceDao) {
        if (studentDao == null || markDao == null || attendanceDao == null) {
            LOGGER.severe("Required DAOs for analytics engine failed to inject gracefully.");
            throw new IllegalArgumentException("Dependencies cannot be null");
        }
        this.studentDao = studentDao;
        this.markDao = markDao;
        this.attendanceDao = attendanceDao;
    }

    /**
     * Calculates the system-wide average across all available marks.
     */
    public double calculateAverageMarks() {
        List<Mark> allMarks = markDao.getAllMarks();
        if (allMarks == null || allMarks.isEmpty()) {
            return 0.0;
        }
        
        OptionalDouble average = allMarks.stream()
                .mapToInt(Mark::getMarks)
                .average();
                
        return average.orElse(0.0);
    }

    /**
     * Extracts a tailored list of top performers mapping highest total accumulative marking scores.
     */
    public List<Student> getTopPerformers(int limit) {
        List<Student> students = studentDao.getAllStudents();
        List<Mark> marks = markDao.getAllMarks();

        if (students.isEmpty()) {
            return Collections.emptyList();
        }

        // Group marks natively across Java streaming constraints mapped by Student IDs
        Map<Integer, Integer> totalMarksMap = marks.stream()
                .collect(Collectors.groupingBy(Mark::getStudent_id, 
                         Collectors.summingInt(Mark::getMarks)));

        return students.stream()
                .sorted((s1, s2) -> Integer.compare(
                        totalMarksMap.getOrDefault(s2.getId(), 0), 
                        totalMarksMap.getOrDefault(s1.getId(), 0)))
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * Defines at-risk limits extracting matching target model objects cleanly.
     * Criteria: Marks < 40 OR Attendance < 75%
     */
    public List<Student> getAtRiskStudents() {
        List<Student> students = studentDao.getAllStudents();
        List<Mark> marks = markDao.getAllMarks();
        List<Attendance> attendances = attendanceDao.getAllAttendance();

        if (students.isEmpty()) {
            return Collections.emptyList();
        }

        // Map latest explicit attendance records (or average them) mapped against the discrete student IDs
        Map<Integer, Integer> attendanceMap = attendances.stream()
                .collect(Collectors.toMap(Attendance::getStudent_id, Attendance::getPercentage, (existing, replacement) -> existing));

        // Group explicitly mapping failing traces locally
        Map<Integer, List<Mark>> marksByStudent = marks.stream()
                .collect(Collectors.groupingBy(Mark::getStudent_id));

        return students.stream()
                .filter(student -> {
                    int studentId = student.getId();
                    
                    // Filter Check 1: Attendance constraint (< 75%)
                    // Note: Defaults to 100 preventing false flags if attendance is purely unlogged.
                    boolean lowAttendance = attendanceMap.getOrDefault(studentId, 100) < 75;
                    
                    // Filter Check 2: Marking logic extraction (< 40 in ANY class/subject instance)
                    boolean failingMarks = marksByStudent.getOrDefault(studentId, Collections.emptyList())
                            .stream()
                            .anyMatch(mark -> mark.getMarks() < 40);
                            
                    return lowAttendance || failingMarks;
                })
                .collect(Collectors.toList());
    }
}
