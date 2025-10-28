package com.example.openstreetmap;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class SharedViewModel extends ViewModel {
    
    private MutableLiveData<Double> selectedLatitude = new MutableLiveData<>();
    private MutableLiveData<Double> selectedLongitude = new MutableLiveData<>();
    private MutableLiveData<String> selectedAddress = new MutableLiveData<>();
    
    public void setCoordinates(double latitude, double longitude, String address) {
        selectedLatitude.setValue(latitude);
        selectedLongitude.setValue(longitude);
        selectedAddress.setValue(address);
    }
    
    public MutableLiveData<Double> getSelectedLatitude() {
        return selectedLatitude;
    }
    
    public MutableLiveData<Double> getSelectedLongitude() {
        return selectedLongitude;
    }
    
    public MutableLiveData<String> getSelectedAddress() {
        return selectedAddress;
    }
}

