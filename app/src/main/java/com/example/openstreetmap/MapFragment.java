package com.example.openstreetmap;

import android.app.AlertDialog;
import android.location.Geocoder;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.GestureDetectorCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.api.IGeoPoint;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MapFragment extends Fragment {
    
    private MapView mapView;
    private IMapController mapController;
    private SharedViewModel sharedViewModel;
    private Marker currentMarker;
    private List<Marker> savedMarkers;
    private GestureDetectorCompat gestureDetector;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, 
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_map, container, false);
        
        mapView = view.findViewById(R.id.mapView);
        savedMarkers = new ArrayList<>();
        
        Configuration.getInstance().setUserAgentValue(getContext().getPackageName());
        
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);
        mapView.setBuiltInZoomControls(true);
        mapView.getZoomController().setZoomInEnabled(false);
        mapView.getZoomController().setZoomOutEnabled(false);
        
        mapController = mapView.getController();
        mapController.setZoom(15.0);
        mapController.setCenter(new GeoPoint(40.4168, -3.7038));
        
        gestureDetector = new GestureDetectorCompat(getContext(), new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDoubleTap(MotionEvent e) {
                IGeoPoint point = mapView.getProjection().fromPixels((int)e.getX(), (int)e.getY());
                
                if (point != null) {
                    showMarkerDialog(new GeoPoint(point.getLatitude(), point.getLongitude()));
                    return true;
                }
                return false;
            }
        });
        
        mapView.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                gestureDetector.onTouchEvent(event);
                return false;
            }
        });
        
        sharedViewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);
        
        sharedViewModel.getSelectedLatitude().observe(getViewLifecycleOwner(), new Observer<Double>() {
            @Override
            public void onChanged(Double latitude) {
                if (latitude != null) {
                    Double longitude = sharedViewModel.getSelectedLongitude().getValue();
                    if (longitude != null) {
                        updateMapLocation(latitude, longitude);
                    }
                }
            }
        });
        
        return view;
    }
    
    
    private void showMarkerDialog(GeoPoint point) {
        double latitude = point.getLatitude();
        double longitude = point.getLongitude();
        
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_marker, null);
        
        TextView tvCoordinates = dialogView.findViewById(R.id.tv_coordinates);
        EditText etMarkerName = dialogView.findViewById(R.id.et_marker_name);
        
        tvCoordinates.setText(String.format(Locale.getDefault(), "Lat: %.6f\nLon: %.6f", latitude, longitude));
        
        new AlertDialog.Builder(getContext())
            .setTitle("Nuevo Marcador")
            .setView(dialogView)
            .setPositiveButton("Guardar", (dialog, which) -> {
                String markerName = etMarkerName.getText().toString().trim();
                if (markerName.isEmpty()) {
                    markerName = "Marcador";
                }
                addSavedMarker(latitude, longitude, markerName);
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }
    
    private void addSavedMarker(double latitude, double longitude, String name) {
        GeoPoint point = new GeoPoint(latitude, longitude);
        
        Marker marker = new Marker(mapView);
        marker.setPosition(point);
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        marker.setTitle(name);
        marker.showInfoWindow();
        
        savedMarkers.add(marker);
        mapView.getOverlays().add(marker);
        mapView.invalidate();
        
        Toast.makeText(getContext(), "Marcador guardado: " + name, Toast.LENGTH_SHORT).show();
    }
    
    private void updateMapLocation(double latitude, double longitude) {
        GeoPoint point = new GeoPoint(latitude, longitude);
        
        if (currentMarker != null) {
            mapView.getOverlays().remove(currentMarker);
        }
        
        currentMarker = new Marker(mapView);
        currentMarker.setPosition(point);
        currentMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        
        String address = sharedViewModel.getSelectedAddress().getValue();
        if (address != null) {
            currentMarker.setTitle(address);
        }
        
        mapView.getOverlays().add(currentMarker);
        
        mapController.setCenter(point);
        mapController.setZoom(18.0);
        mapView.invalidate();
    }
    
    @Override
    public void onResume() {
        super.onResume();
        mapView.onResume();
    }
    
    @Override
    public void onPause() {
        super.onPause();
        mapView.onPause();
    }
}

