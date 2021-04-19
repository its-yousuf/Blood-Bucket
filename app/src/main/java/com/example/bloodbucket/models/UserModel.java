package com.example.bloodbucket.models;

import com.google.firebase.firestore.DocumentId;

import java.io.Serializable;

public class UserModel implements Serializable {

    @DocumentId
    private String documentId;
    private String profileImageURL, fullName, email, number, address, bloodType, dateOfBirth, lastDonationDate;
    private Long bloodDonated, bloodReceived;

    public UserModel() { }

    public UserModel(String profileImageURL, String fullName, String email, String number, String address, String bloodType, String dateOfBirth, Long bloodDonated, Long bloodReceived, String lastDonationDate) {
        this.profileImageURL = profileImageURL;
        this.fullName = fullName;
        this.email = email;
        this.number = number;
        this.address = address;
        this.bloodType = bloodType;
        this.dateOfBirth = dateOfBirth;
        this.bloodDonated = bloodDonated;
        this.bloodReceived = bloodReceived;
        this.lastDonationDate = lastDonationDate;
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

    public String getDocumentId() {
        return documentId;
    }

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }

    public String getLastDonationDate() {
        return lastDonationDate;
    }

    public void setLastDonationDate(String lastDonationDate) {
        this.lastDonationDate = lastDonationDate;
    }
}
