package com.example.bloodbucket.view_models;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.bloodbucket.interfaces.UserModelInterface;
import com.example.bloodbucket.models.UserModel;
import com.example.bloodbucket.repository.FirebaseRepo;

public class LoginFragmentVM extends AndroidViewModel implements UserModelInterface {

    private MutableLiveData<UserModel> userModel;
    private FirebaseRepo firebaseRepo;

    public LoginFragmentVM(@NonNull Application application) {
        super(application);
        firebaseRepo = FirebaseRepo.getInstance();
    }

    public LiveData<UserModel> checkIfUserExists(String number) {
        firebaseRepo.checkIfUserExists(number);
        return userModel;
    }

    @Override
    public void checkIfUserExistsCallback(UserModel userModel) {
        this.userModel.setValue(userModel);
    }
}
