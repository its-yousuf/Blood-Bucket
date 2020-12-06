package com.example.bloodbucket.models;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DonateBloodRequestModel {
    public UserModel userModel;
    public String cnic, age, gender, weight, temperature, hemoglobin, hct, countPLT, wbc, bloodBankName, requestStatus, requestDateTime;

    public DonateBloodRequestModel() {
    }

    public DonateBloodRequestModel(UserModel userModel, String cnic, String age, String gender, String weight, String temperature, String hemoglobin, String hct, String countPLT, String wbc, String bloodBankName, String requestStatus) {
        this.userModel = userModel;
        this.cnic = cnic;
        this.age = age;
        this.gender = gender;
        this.weight = weight;
        this.temperature = temperature;
        this.hemoglobin = hemoglobin;
        this.hct = hct;
        this.countPLT = countPLT;
        this.wbc = wbc;
        this.bloodBankName = bloodBankName;
        this.requestStatus = requestStatus;
        this.requestDateTime =
                new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date())
                        + ", " +
                        new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());

    }

}
