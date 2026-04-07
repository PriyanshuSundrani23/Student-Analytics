package model;

public class Attendance {
    private int id;
    private int student_id;
    private int percentage;

    public Attendance() {}

    public Attendance(int id, int student_id, int percentage) {
        this.id = id;
        this.student_id = student_id;
        this.percentage = percentage;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getStudent_id() { return student_id; }
    public void setStudent_id(int student_id) { this.student_id = student_id; }

    public int getPercentage() { return percentage; }
    public void setPercentage(int percentage) { this.percentage = percentage; }

    @Override
    public String toString() {
        return "Attendance{id=" + id + ", student_id=" + student_id + ", percentage=" + percentage + "%}";
    }
}
