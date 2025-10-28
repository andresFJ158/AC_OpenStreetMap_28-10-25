package com.example.openstreetmap;

import android.location.Geocoder;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class FormFragment extends Fragment {
    
    private TextInputEditText addressEditText;
    private MaterialButton searchButton;
    private SharedViewModel sharedViewModel;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, 
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_form, container, false);
        
        addressEditText = view.findViewById(R.id.et_address);
        searchButton = view.findViewById(R.id.btn_search);
        
        sharedViewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);
        
        searchButton.setOnClickListener(v -> {
            String address = addressEditText.getText().toString().trim();
            
            if (!address.isEmpty()) {
                performGeocoding(address);
            } else {
                Toast.makeText(getContext(), "Por favor ingresa una dirección", 
                    Toast.LENGTH_SHORT).show();
            }
        });
        
        return view;
    }
    
    private void performGeocoding(String address) {
        try {
            Geocoder geocoder = new Geocoder(getContext(), Locale.getDefault());
            List<android.location.Address> addresses = geocoder.getFromLocationName(address, 1);
            
            if (addresses != null && !addresses.isEmpty()) {
                android.location.Address firstAddress = addresses.get(0);
                double latitude = firstAddress.getLatitude();
                double longitude = firstAddress.getLongitude();
                
                sharedViewModel.setCoordinates(latitude, longitude, address);
                
                Toast.makeText(getContext(), 
                    "Coordenadas encontradas: " + latitude + ", " + longitude, 
                    Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), 
                    "No se pudo encontrar la dirección", 
                    Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(getContext(), 
                "Error al buscar la dirección: " + e.getMessage(), 
                Toast.LENGTH_SHORT).show();
        }
    }
}

