package Manager;

import Model.Staff;
import Model.Student;
import Model.User;
import Storage.FileManager;
import Util.IDGenerator;
import java.util.ArrayList;
import java.util.List;

public class UserManager {
  private ArrayList<User> users;
    private final String FILE_PATH = "data/users.txt";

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

    public void saveUsers() {
        ArrayList<String> lines = new ArrayList<>();
        for (User u : users) {
            lines.add(u.toFileString());
        }
        FileManager.writeLines(FILE_PATH, lines);
    }

    public Student registerStudent(String name, String email, String pw, String studentNumber, String faculty) {
        if (isEmailRegistered(email)) {
            return null;
        }
        String nextId = IDGenerator.generateNextId("USR", getExistingIds());
        Student student = new Student(nextId, name, email, pw, studentNumber, faculty);
        users.add(student);
        saveUsers();
        return student;
    }

    public Staff registerStaff(String name, String email, String pw, String staffNumber, String department) {
        if (isEmailRegistered(email)) {
            return null;
        }
        String nextId = IDGenerator.generateNextId("USR", getExistingIds());
        Staff staff = new Staff(nextId, name, email, pw, staffNumber, department);
        users.add(staff);
        saveUsers();
        return staff;
    }

    public User authenticate(String email, String pw) {
        if (email == null || pw == null) {
            return null;
        }
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email.trim()) && u.getPassword().equals(pw)) {
                return u;
            }
        }
        return null;
    }

    public User findUserById(String id) {
        if (id == null) {
            return null;
        }
        for (User u : users) {
            if (u.getUserId().equalsIgnoreCase(id.trim())) {
                return u;
            }
        }
        return null;
    }

    public ArrayList<User> getAllUsers() {
        return users;
    }

   private boolean isEmailRegistered(String email) {
        if (email == null) {
            return true;
        }
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email.trim())) {
                return true;
            }
        }
        return false;
    }

    private ArrayList<String> getExistingIds() {
        ArrayList<String> ids = new ArrayList<>();
        for (User u : users) {
            ids.add(u.getUserId());
        }
        return ids;
    }
}
