package com.example.bloodbucket.models;

import java.io.Serializable;

public class DonorStatusModel implements Serializable {

    private String donationStatus;
    private UserModel donorUserModel;

    public DonorStatusModel() {
    }

    public DonorStatusModel(String donationStatus, UserModel donorUserModel) {
        this.donationStatus = donationStatus;
        this.donorUserModel = donorUserModel;
    }

    public String getDonationStatus() {
        return donationStatus;
    }

    public UserModel getDonorUserModel() {
        return donorUserModel;
    }
}
