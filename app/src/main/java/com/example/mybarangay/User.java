package com.example.mybarangay;

public class User {

    private String id;
    private String name;
    private String role;
    private boolean verified;

    public User() {}

    public String getId() { return id; }
    public String getName() { return name; }
    public String getRole() { return role; }
    public boolean isVerified() { return verified; }

    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setRole(String role) { this.role = role; }
    public void setVerified(boolean verified) { this.verified = verified; }
    private String officialID;

    public String getOfficialID() {
        return officialID;
    }

    public void setOfficialID(String officialID) {
        this.officialID = officialID;
    }
}