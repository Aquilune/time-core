package com.timecore.modules.profile.model;

import java.util.List;

public class ProfileDTO {
    private String id;
    private String displayName;
    private String headline;
    private String gender;
    private String age;
    private String phone;
    private String email;
    private String organization;
    private String location;
    private String role;
    private String education;
    private String degree;
    private String bio;
    private String vision;
    private String currentFocus;
    private String longTermGoal;
    private String confidenceNote;
    private List<ProfileItemDTO> items;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getHeadline() { return headline; }
    public void setHeadline(String headline) { this.headline = headline; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getAge() { return age; }
    public void setAge(String age) { this.age = age; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getOrganization() { return organization; }
    public void setOrganization(String organization) { this.organization = organization; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getEducation() { return education; }
    public void setEducation(String education) { this.education = education; }
    public String getDegree() { return degree; }
    public void setDegree(String degree) { this.degree = degree; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getVision() { return vision; }
    public void setVision(String vision) { this.vision = vision; }
    public String getCurrentFocus() { return currentFocus; }
    public void setCurrentFocus(String currentFocus) { this.currentFocus = currentFocus; }
    public String getLongTermGoal() { return longTermGoal; }
    public void setLongTermGoal(String longTermGoal) { this.longTermGoal = longTermGoal; }
    public String getConfidenceNote() { return confidenceNote; }
    public void setConfidenceNote(String confidenceNote) { this.confidenceNote = confidenceNote; }
    public List<ProfileItemDTO> getItems() { return items; }
    public void setItems(List<ProfileItemDTO> items) { this.items = items; }
}
