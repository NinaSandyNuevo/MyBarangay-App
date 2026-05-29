package com.example.mybarangay;

import java.io.Serializable;
import java.util.List;

import com.google.firebase.firestore.PropertyName;

public class SkilledWorker implements Serializable {

    private String id;
    private String userId;
    private String name, gender, contact, address, education, skill, license, age;
    private List<String> workAvailability;

    public SkilledWorker() {
    }

    public SkilledWorker(String id, String userId, String name, String age, String gender, String contact,
                         String address, String education, String skill,
                         String license, List<String> workAvailability) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.contact = contact;
        this.address = address;
        this.education = education;
        this.skill = skill;
        this.license = license;
        this.workAvailability = workAvailability;
    }


    public String getId() {
        return id;
    }

    @PropertyName("userId")
    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getAge() {
        return age;
    }

    public String getGender() {
        return gender;
    }

    public String getContact() {
        return contact;
    }

    public String getAddress() {
        return address;
    }

    public String getEducation() {
        return education;
    }

    public String getSkill() {
        return skill;
    }

    public String getLicense() {
        return license;
    }

    @PropertyName("workAvailability")
    public List<String> getWorkAvailability() {
        return workAvailability;
    }


    public void setId(String id) {
        this.id = id;
    }

    @PropertyName("userId")
    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAge(String age) {
        this.age = age;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setEducation(String education) {
        this.education = education;
    }

    public void setSkill(String skill) {
        this.skill = skill;
    }

    public void setLicense(String license) {
        this.license = license;
    }

    @PropertyName("workAvailability")
    public void setWorkAvailability(List<String> workAvailability) {
        this.workAvailability = workAvailability;
    }
}