package com.example.bloodbucket.models;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReceiveBloodRequestModel implements Serializable {

    public UserModel receiverUserModel;
    public String bloodType, time, description, requestStatus, requestDateTime;
    public int number_of_Bottles;
    public BloodBankLocationModel bloodBankLocationModel;
    public List<DonorStatusModel> donorStatusModelList;

    public ReceiveBloodRequestModel() {
    }

    public ReceiveBloodRequestModel(UserModel receiverUserModel, String bloodType, String time, int number_of_Bottles, BloodBankLocationModel bloodBankLocationModel, String description) {
        this.receiverUserModel = receiverUserModel;
        this.bloodType = bloodType;
        this.time = time;
        this.number_of_Bottles = number_of_Bottles;
        this.bloodBankLocationModel = bloodBankLocationModel;
        this.description = description;
        this.donorStatusModelList = new ArrayList<>();
        this.requestStatus = "Pending";
        this.requestDateTime =
                new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date())
                        + ", " +
                        new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());

    }

    public void setRequestStatus(String requestStatus) {
        this.requestStatus = requestStatus;
    }

    public void setDonorStatusModelList(List<DonorStatusModel> donorStatusModelList) {
        this.donorStatusModelList = donorStatusModelList;
    }
}
