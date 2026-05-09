package com.ens.tracking;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import java.io.File;

public class MapDisplayActivity extends AppCompatActivity {

    private MapView mapView;
    private RequestQueue networkQueue;
    private final String DATA_URL = "http://192.168.1.100/tracking/api/fetch.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Configuration importante pour OSMDroid
        Configuration.getInstance().setUserAgentValue(getPackageName());
        Configuration.getInstance().setOsmdroidBasePath(new File(getCacheDir(), "osmdroid"));
        Configuration.getInstance().setOsmdroidTileCache(new File(getCacheDir(), "osmdroid/tiles"));

        setContentView(R.layout.activity_map_display);

        networkQueue = Volley.newRequestQueue(this);

        mapView = findViewById(R.id.open_street_map);
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(15.0);
        mapView.getController().setCenter(new GeoPoint(48.8566, 2.3522)); // Centre sur Paris par défaut

        loadAndDisplayLocations();
    }

    private void loadAndDisplayLocations() {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, DATA_URL, null,
                response -> {
                    try {
                        JSONArray locations = response.getJSONArray("data");

                        if (locations.length() == 0) {
                            Toast.makeText(this, "Aucune position trouvee", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        mapView.getOverlays().clear();

                        GeoPoint firstPosition = null;

                        for (int i = 0; i < locations.length(); i++) {
                            JSONObject point = locations.getJSONObject(i);
                            double lat = point.getDouble("lat");
                            double lng = point.getDouble("lng");

                            GeoPoint position = new GeoPoint(lat, lng);

                            Marker marker = new Marker(mapView);
                            marker.setPosition(position);
                            marker.setTitle("Position #" + (i + 1));
                            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);

                            mapView.getOverlays().add(marker);

                            if (i == 0) {
                                firstPosition = position;
                            }
                        }

                        if (firstPosition != null) {
                            mapView.getController().setCenter(firstPosition);
                            mapView.getController().setZoom(14.0);
                        }

                        Toast.makeText(this, locations.length() + " positions chargees", Toast.LENGTH_SHORT).show();
                        mapView.invalidate();

                    } catch (JSONException e) {
                        Toast.makeText(this, "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Toast.makeText(this, "Erreur: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }
        );

        networkQueue.add(request);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mapView != null) {
            mapView.onResume();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mapView != null) {
            mapView.onPause();
        }
    }
}