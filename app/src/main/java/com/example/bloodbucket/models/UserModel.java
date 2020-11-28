package com.example.bloodbucket.models;

import com.google.firebase.firestore.DocumentId;

import java.io.Serializable;

public class UserModel implements Serializable {

    @DocumentId
    private String id;
    private String profileImageURL, fullName, email, number, address, bloodType, dateOfBirth;
    private Long bloodDonated, bloodReceived;

    public UserModel() { }

    public UserModel(String profileImageURL, String fullName, String email, String number, String address, String bloodType, String dateOfBirth, Long bloodDonated, Long bloodReceived) {
        this.profileImageURL = profileImageURL;
        this.fullName = fullName;
        this.email = email;
        this.number = number;
        this.address = address;
        this.bloodType = bloodType;
        this.dateOfBirth = dateOfBirth;
        this.bloodDonated = bloodDonated;
        this.bloodReceived = bloodReceived;
    }

    public void setProfileImageURL(String profileImageURL) {
        this.profileImageURL = profileImageURL;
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

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public Long getBloodDonated() {
        return bloodDonated;
    }

    public Long getBloodReceived() {
        return bloodReceived;
    }

    public String getId() {
        return id;
    }
}
