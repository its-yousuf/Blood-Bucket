package com.example.bloodbucket.models;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DonateBloodRequestModel implements Serializable {
//    public UserModel userModel;
    public String name, number, bloodType, time, requestStatus, requestDateTime;
    public BloodBankLocationModel bloodBankLocationModel;

    public DonateBloodRequestModel() {
    }

    public DonateBloodRequestModel(String name, String number, String bloodType, String time, String requestStatus, BloodBankLocationModel bloodBankLocationModel) {
        this.name = name;
        this.number = number;
        this.bloodType = bloodType;
        this.time = time;
        this.requestStatus = requestStatus;
        this.bloodBankLocationModel = bloodBankLocationModel;
        this.requestDateTime =
                new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date())
                        + ", " +
                        new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());
    }

//    public DonateBloodRequestModel(UserModel userModel, String cnic, String age, String gender, String weight, String temperature, String hemoglobin, String hct, String countPLT, String wbc, String bloodBankName, String requestStatus) {
//        this.userModel = userModel;
//        this.cnic = cnic;
//        this.age = age;
//        this.gender = gender;
//        this.weight = weight;
//        this.temperature = temperature;
//        this.hemoglobin = hemoglobin;
//        this.hct = hct;
//        this.countPLT = countPLT;
//        this.wbc = wbc;
//        this.bloodBankName = bloodBankName;
//        this.requestStatus = requestStatus;
//    }

}
