package model;

public class Mark {
    private int id;
    private int student_id;
    private String subject;
    private int marks;

    public Mark() {}

    public Mark(int id, int student_id, String subject, int marks) {
        this.id = id;
        this.student_id = student_id;
        this.subject = subject;
        this.marks = marks;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getStudent_id() { return student_id; }
    public void setStudent_id(int student_id) { this.student_id = student_id; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public int getMarks() { return marks; }
    public void setMarks(int marks) { this.marks = marks; }

    @Override
    public String toString() {
        return "Mark{id=" + id + ", student_id=" + student_id + ", subject='" + subject + "', marks=" + marks + "}";
    }
}
