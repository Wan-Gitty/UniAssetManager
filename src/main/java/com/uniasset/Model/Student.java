package com.uniasset.Model;

public class Student extends Users {
    private String studentNumber;
    private String faculty;

    public Student(String id, String name, String email, String pw, String num, String faculty) {
        super(id, name, email, pw, "STUDENT");
        this.studentNumber = num;
        this.faculty = faculty;
    }

    public String getStudentNumber() {
        return studentNumber;
    }

    public String getFaculty() {
        return faculty;
    }

    @Override
    public String getDashboardType() {
        return "STUDENT_DASHBOARD";
    }

    @Override
    public String toFileString() {
        return "STUDENT|" + super.toFileString() + "|" + studentNumber + "|" + faculty;
    }
}
