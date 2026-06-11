package com.example.moviesapp_elkhalifi_mvp0;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

// Page de détail d'un film : affiche les infos, le trailer et la carte
public class MovieDetailActivity extends AppCompatActivity implements OnMapReadyCallback {

    // Constantes
    private static final String TAG                          = "MovieDetailActivity";
    private static final int    LOCATION_PERMISSION_REQUEST_CODE = 1001;       // Code de la demande GPS
    private static final String TMDB_API_KEY                 = "80fa522bf899c23f656e712c4a62ea0b";
    private static final LatLng CINEMA_LOCATION              = new LatLng(33.5896, -7.6035); // Position du cinéma

    // Vues de l'écran
    private TextView  descriptionTextView, nameTextView; // Titre et description du film
    private ImageView img;                               // Affiche du film
    private Button    playButton;                        // Bouton pour lancer le trailer

    // Données
    private String       trailerKey;   // Clé YouTube du trailer
    private RequestQueue requestQueue; // File des requêtes réseau

    // Carte et GPS
    private GoogleMap                  mMap;
    private FusedLocationProviderClient fusedLocationClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_detail);

        // Liaison avec les vues XML
        descriptionTextView = findViewById(R.id.Details);
        img                 = findViewById(R.id.imageview);
        nameTextView        = findViewById(R.id.textName);
        playButton          = findViewById(R.id.playButton);

        // Initialisation réseau et GPS
        requestQueue        = Volley.newRequestQueue(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Récupère l'ID du film reçu depuis MainActivity
        int movieId = getIntent().getIntExtra("movieId", -1);
        if (movieId != -1) fetchMovieDetails(movieId);          // ID valide → charge les détails
        else descriptionTextView.setText("Impossible de charger le film.");

        // Clic sur Play → lance le trailer
        playButton.setOnClickListener(v -> playTrailer());

        // Initialise le fragment carte
        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) mapFragment.getMapAsync(this); // Appelle onMapReady() quand prête
    }

    // ─── TMDB ─────────────────────────────────────────────────────────────────

    // Envoie 2 requêtes API : infos du film + vidéos
    private void fetchMovieDetails(int movieId) {

        // Construction des URLs
        String detailsUrl = "https://api.themoviedb.org/3/movie/" + movieId
                + "?api_key=" + TMDB_API_KEY + "&language=fr-FR";
        String videosUrl  = "https://api.themoviedb.org/3/movie/" + movieId
                + "/videos?api_key=" + TMDB_API_KEY;

        // Requête 1 : titre, description et affiche
        JsonObjectRequest detailsRequest = new JsonObjectRequest(Request.Method.GET, detailsUrl, null,
                response -> {
                    try {
                        nameTextView.setText(response.getString("title"));        // Affiche le titre
                        descriptionTextView.setText(
                                response.optString("overview", "Aucune description disponible.")); // Affiche la description

                        // Charge l'affiche avec Glide
                        String poster = response.optString("poster_path", "");
                        if (!poster.isEmpty())
                            Glide.with(this)
                                    .load("https://image.tmdb.org/t/p/w500" + poster)
                                    .placeholder(android.R.drawable.ic_menu_gallery) // Image par défaut
                                    .into(img);
                    } catch (JSONException e) { Log.e(TAG, e.getMessage()); }
                },
                error -> {
                    Log.e(TAG, "Erreur: " + error.getMessage());
                    descriptionTextView.setText("Échec du chargement."); // Erreur réseau
                });

        // Requête 2 : cherche le trailer YouTube dans la liste des vidéos
        JsonObjectRequest videosRequest = new JsonObjectRequest(Request.Method.GET, videosUrl, null,
                response -> {
                    try {
                        JSONArray results = response.optJSONArray("results");
                        if (results != null) {
                            for (int i = 0; i < results.length(); i++) {
                                JSONObject video = results.getJSONObject(i);
                                // Garde uniquement le Trailer hébergé sur YouTube
                                if ("Trailer".equals(video.optString("type"))
                                        && "YouTube".equals(video.optString("site"))) {
                                    trailerKey = video.getString("key"); // Sauvegarde la clé
                                    break;                               // Stop au premier trouvé
                                }
                            }
                        }
                    } catch (JSONException e) { Log.e(TAG, e.getMessage()); }
                },
                error -> Log.e(TAG, "Erreur vidéos: " + error.getMessage()));

        // Envoi des deux requêtes
        requestQueue.add(detailsRequest);
        requestQueue.add(videosRequest);
    }

    // ─── TRAILER ──────────────────────────────────────────────────────────────

    // Ouvre le trailer YouTube (app en priorité, sinon navigateur)
    private void playTrailer() {
        if (trailerKey == null || trailerKey.isEmpty()) {
            Toast.makeText(this, "Trailer non disponible", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent appIntent = new Intent(Intent.ACTION_VIEW,
                Uri.parse("vnd.youtube:" + trailerKey));                             // Ouvre l'app YouTube
        Intent webIntent = new Intent(Intent.ACTION_VIEW,
                Uri.parse("https://www.youtube.com/watch?v=" + trailerKey));         // Ouvre le navigateur

        try {
            startActivity(appIntent);                        // YouTube installé → ouvre directement
        } catch (android.content.ActivityNotFoundException ex) {
            startActivity(webIntent);                        // Sinon → navigateur web
        }
    }

    // ─── MAPS ─────────────────────────────────────────────────────────────────

    // Carte prête : place le marqueur et vérifie la permission GPS
    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        // Place un marqueur sur le cinéma
        mMap.addMarker(new MarkerOptions()
                .position(CINEMA_LOCATION)
                .title("Cinéma")
                .snippet("Cinéma le plus proche"));

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true); // Affiche le point bleu de position
            moveToCurrentLocation();         // Centre sur l'utilisateur
        } else {
            // Permission absente → demande à l'utilisateur
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(CINEMA_LOCATION, 14)); // Centre sur le cinéma
        }
    }

    // Centre la carte sur la position GPS actuelle de l'utilisateur
    private void moveToCurrentLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) return; // Sécurité : vérifie la permission

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        // GPS disponible → centre sur l'utilisateur
                        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(
                                new LatLng(location.getLatitude(), location.getLongitude()), 15));
                    } else {
                        // GPS indisponible → reste sur le cinéma
                        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(CINEMA_LOCATION, 14));
                        Toast.makeText(this, "Activez le GPS pour votre position",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Erreur localisation: " + e.getMessage());
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(CINEMA_LOCATION, 14)); // Fallback cinéma
                });
    }

    // Résultat de la demande de permission GPS
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE && mMap != null) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission accordée → active la localisation sur la carte
                if (ActivityCompat.checkSelfPermission(this,
                        Manifest.permission.ACCESS_FINE_LOCATION)
                        == PackageManager.PERMISSION_GRANTED) {
                    mMap.setMyLocationEnabled(true);
                }
                moveToCurrentLocation();
            } else {
                Toast.makeText(this, "Permission refusée", Toast.LENGTH_SHORT).show(); // Permission refusée
            }
        }
    }
}