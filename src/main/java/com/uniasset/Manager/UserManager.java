package com.uniasset.Manager;

import com.uniasset.Model.Staff;
import com.uniasset.Model.Student;
import com.uniasset.Model.Users;
import com.uniasset.Storage.FileManager;
import com.uniasset.Util.IDGenerator;
import java.util.ArrayList;
import java.util.List;

public class UserManager {
  private static ArrayList<Users> users;
    private static final String FILE_PATH = "data/users.txt";

    public UserManager() {
        this.users = new ArrayList<>();
        loadUsers();
    }

    public void loadUsers() {
        users.clear();
        List<String> lines = FileManager.readLines(FILE_PATH);
        if (lines == null) {
            return;
        }

        for (String line : lines) {
            if (line == null || line.trim().isEmpty()) {
                continue;
            }
            String[] parts = line.split("\\|");
            if (parts.length < 7) {
                continue;
            }

            String type = parts[0].trim();
            String id = parts[1].trim();
            String name = parts[2].trim();
            String email = parts[3].trim();
            String password = parts[4].trim();
            String number = parts[5].trim();
            String extra = parts[6].trim();

            if ("STUDENT".equalsIgnoreCase(type)) {
                users.add(new Student(id, name, email, password, number, extra));
            } else if ("STAFF".equalsIgnoreCase(type)) {
                users.add(new Staff(id, name, email, password, number, extra));
            }
        }
    }

    public static void saveUsers() {
        ArrayList<String> lines = new ArrayList<>();
        for (Users u : users) {
            lines.add(u.toFileString());
        }
        FileManager.writeLines(FILE_PATH, lines);
    }

    public static Student registerStudent(String name, String email, String pw, String studentNumber, String faculty) {
        if (isEmailRegistered(email)) {
            return null;
        }
        String nextId = IDGenerator.generateNextId("USR", getExistingIds());
        Student student = new Student(nextId, name, email, pw, studentNumber, faculty);
        users.add(student);
        saveUsers();
        return student;
    }

    public static Staff registerStaff(String name, String email, String pw, String staffNumber, String department) {
        if (isEmailRegistered(email)) {
            return null;
        }
        String nextId = IDGenerator.generateNextId("USR", getExistingIds());
        Staff staff = new Staff(nextId, name, email, pw, staffNumber, department);
        users.add(staff);
        saveUsers();
        return staff;
    }

    public static Users authenticate(String email, String pw) {
        if (email == null || pw == null) {
            return null;
        }
        for (Users u : users) {
            if (u.getEmail().equalsIgnoreCase(email.trim()) && u.getPassword().equals(pw)) {
                return u;
            }
        }
        return null;
    }

    public Users findUsersById(String id) {
        if (id == null) {
            return null;
        }
        for (Users u : users) {
            if (u.getUserId().equalsIgnoreCase(id.trim())) {
                return u;
            }
        }
        return null;
    }

    public ArrayList<Users> getAllUserss() {
        return users;
    }

   private static boolean isEmailRegistered(String email) {
        if (email == null) {
            return true;
        }
        for (Users u : users) {
            if (u.getEmail().equalsIgnoreCase(email.trim())) {
                return true;
            }
        }
        return false;
    }

    private static ArrayList<String> getExistingIds() {
        ArrayList<String> ids = new ArrayList<>();
        for (Users u : users) {
            ids.add(u.getUserId());
        }
        return ids;
    }
}
