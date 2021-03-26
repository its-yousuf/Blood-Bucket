package com.example.bloodbucket.models;

import java.io.Serializable;

public class RequestModel implements Serializable {
    private String userID, requestID;
    private ReceiveBloodRequestModel receiveBloodRequestModel;

    public RequestModel() {
    }

    public RequestModel(String userID, String requestID, ReceiveBloodRequestModel receiveBloodRequestModel) {
        this.userID = userID;
        this.requestID = requestID;
        this.receiveBloodRequestModel = receiveBloodRequestModel;
    }

    public String getUserID() {
        return userID;
    }

    public String getRequestID() {
        return requestID;
    }

    public ReceiveBloodRequestModel getReceiveBloodRequestModel() {
        return receiveBloodRequestModel;
    }
}
