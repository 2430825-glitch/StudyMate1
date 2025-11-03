package com.example.studymate1v2;

public class User {
    public String name;
    public String lastName;
    public String email;
    public String role;
    public String groupCode;

    // Constructor vacío necesario para Firebase
    public User() {}

    public User(String name, String lastName, String email, String role, String groupCode) {
        this.name = name;
        this.lastName = lastName;
        this.email = email;
        this.role = role;
        this.groupCode = groupCode;
    }
}
