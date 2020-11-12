package com.example.bloodbucket.models;

import com.google.firebase.firestore.DocumentId;

import java.io.Serializable;

public class UserModel implements Serializable {

    @DocumentId
    private String userID;
    String profileImageURL, fullName, email, number, address, bloodType;

    public UserModel() { }

    public UserModel(String profileImageURL, String fullName, String email, String number, String address, String bloodType) {
        this.profileImageURL = profileImageURL;
        this.fullName = fullName;
        this.email = email;
        this.number = number;
        this.address = address;
        this.bloodType = bloodType;
    }

    public String getUserID() {
        return userID;
    }

    public String getProfileImageURL() {
        return profileImageURL;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getNumber() {
        return number;
    }

    public String getAddress() {
        return address;
    }

    public String getBloodType() {
        return bloodType;
    }
}
