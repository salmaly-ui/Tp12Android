package com.ens.tracking;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class MainActivity extends AppCompatActivity implements LocationListener {

    private static final int LOCATION_PERMISSION_CODE = 101;
    private TextView latView;
    private TextView lngView;
    private LocationManager locationManager;
    private RequestQueue networkQueue;
    private final String SERVER_URL = "http://192.168.1.100/tracking/api/record.php";
    private String cachedDeviceId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        latView = findViewById(R.id.latitude_value);
        lngView = findViewById(R.id.longitude_value);
        Button mapButton = findViewById(R.id.show_map_btn);

        // Initialisation de Volley
        networkQueue = Volley.newRequestQueue(this);
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        mapButton.setOnClickListener(v -> {
            Intent mapIntent = new Intent(MainActivity.this, MapDisplayActivity.class);
            startActivity(mapIntent);
        });

        checkLocationPermission();
    }

    private void checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_CODE);
        } else {
            beginTracking();
        }
    }

    private void beginTracking() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    60000,
                    150,
                    this
            );
        }
    }

    @Override
    public void onLocationChanged(@NonNull Location location) {
        double latitude = location.getLatitude();
        double longitude = location.getLongitude();

        latView.setText(String.format(Locale.getDefault(), "Latitude: %.6f", latitude));
        lngView.setText(String.format(Locale.getDefault(), "Longitude: %.6f", longitude));

        String message = String.format(Locale.getDefault(),
                getString(R.string.location_acquired), latitude, longitude);
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();

        sendToServer(latitude, longitude);
    }

    private void sendToServer(double lat, double lng) {
        StringRequest request = new StringRequest(Request.Method.POST, SERVER_URL,
                response -> {
                    // Succès - ne rien faire
                },
                error -> {
                    String errorMsg = error.getMessage();
                    if (errorMsg != null) {
                        Toast.makeText(MainActivity.this, "Erreur: " + errorMsg, Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(MainActivity.this, "Erreur de connexion", Toast.LENGTH_SHORT).show();
                    }
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

                params.put("lat", String.valueOf(lat));
                params.put("lng", String.valueOf(lng));
                params.put("time", formatter.format(new Date()));
                params.put("device", getDeviceIdentifier());
                return params;
            }
        };

        // Configuration du timeout
        request.setRetryPolicy(new DefaultRetryPolicy(
                5000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

        networkQueue.add(request);
    }

    private String getDeviceIdentifier() {
        if (cachedDeviceId != null) {
            return cachedDeviceId;
        }

        // Méthode 1: ANDROID_ID
        String androidId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        if (androidId != null && !androidId.isEmpty() && !"9774d56d682e549c".equals(androidId)) {
            cachedDeviceId = androidId;
            return cachedDeviceId;
        }

        // Méthode 2: UUID persistant dans SharedPreferences
        String savedId = getSharedPreferences("device_prefs", Context.MODE_PRIVATE)
                .getString("device_unique_id", null);

        if (savedId == null) {
            savedId = UUID.randomUUID().toString();
            getSharedPreferences("device_prefs", Context.MODE_PRIVATE)
                    .edit()
                    .putString("device_unique_id", savedId)
                    .apply();
        }

        cachedDeviceId = savedId;
        return cachedDeviceId;
    }

    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) {
        String statusText;
        switch (status) {
            case 2:
                statusText = "AVAILABLE";
                break;
            case 1:
                statusText = "TEMPORARILY_UNAVAILABLE";
                break;
            default:
                statusText = "OUT_OF_SERVICE";
                break;
        }
        String msg = getString(R.string.gps_status_change) + " " + provider + ": " + statusText;
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onProviderEnabled(@NonNull String provider) {
        String msg = getString(R.string.gps_enabled) + " " + provider;
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onProviderDisabled(@NonNull String provider) {
        String msg = getString(R.string.gps_disabled) + " " + provider;
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            beginTracking();
        } else {
            Toast.makeText(this, getString(R.string.permission_denied), Toast.LENGTH_LONG).show();
        }
    }
}