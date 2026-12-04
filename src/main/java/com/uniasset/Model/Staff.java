package com.uniasset.Model;

public class Staff extends Users {
    private String staffNumber;
    private String department;

    public Staff(String id, String name, String email, String pw, String num, String dept) {
        super(id, name, email, pw, "STAFF");
        this.staffNumber = num;
        this.department = dept;
    }

    public String getStaffNumber() {
        return staffNumber;
    }

    public String getDepartment() {
        return department;
    }

    @Override
    public String getDashboardType() {
        return "STAFF_DASHBOARD";
    }

    @Override
    public String toFileString() {
        return "STAFF|" + super.toFileString() + "|" + staffNumber + "|" + department;
    }
}
