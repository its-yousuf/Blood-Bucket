package com.example.bloodbucket.models;

import com.google.android.gms.maps.model.LatLng;

import java.io.Serializable;

public class BloodBankLocationModel implements Serializable {
    private String address;
    private double latitude;
    private double longitude;

    public BloodBankLocationModel() {
    }

    public BloodBankLocationModel(String address, double latitude, double longitude) {
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getAddress() {
        return address;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }
}
