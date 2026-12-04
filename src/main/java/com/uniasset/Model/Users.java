package com.uniasset.Model;

public abstract class Users {
  private String userId;
    private String name;
    private String email;
    private String password;
    protected String role;

    public Users(String userId, String name, String email, String password, String role) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    public abstract String getDashboardType();

    public String toFileString() {
        return userId + "|" + name + "|" + email + "|" + password;
    }
}

