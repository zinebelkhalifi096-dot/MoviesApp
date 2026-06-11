package com.example.moviesapp_elkhalifi_mvp0;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    // =====================================================================
    // ÉTAPE 1 : DÉCLARATION DES VARIABLES
    // =====================================================================

    private static final String TAG          = "MainActivity";   // Tag pour les logs de débogage
    private static final String TMDB_API_KEY = "80fa522bf899c23f656e712c4a62ea0b"; // Clé API TMDB
    private static final String BASE_URL     =
            "https://api.themoviedb.org/3/movie/popular"; // URL de base de l'API pour les films populaires

    private RecyclerView    recyclerView;    // Liste scrollable qui affiche les films
    private MyMovieAdapter  myMovieAdapter;  // Adaptateur qui relie les données à la RecyclerView
    private EditText        searchEditText;  // Champ de texte pour la recherche de films

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // Charge le layout XML de l'activité

        // =====================================================================
        // ÉTAPE 2 : RÉCUPÉRATION DES IDs (liaison avec les vues XML)
        // =====================================================================

        searchEditText = findViewById(R.id.editTextSearch); // Lie la variable au champ de recherche du XML
        recyclerView   = findViewById(R.id.recyclerView);   // Lie la variable à la RecyclerView du XML

        recyclerView.setHasFixedSize(true); // Optimisation : la taille de la liste ne change pas
        recyclerView.setLayoutManager(new LinearLayoutManager(this)); // Affichage en liste verticale

        loadMovies(); // Appel de la fonction qui charge les films depuis l'API

        // =====================================================================
        // ÉTAPE 3 : ASSOCIATION DES LISTENERS (écoute des événements)
        // =====================================================================

        searchEditText.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
                // Déclenché avant que le texte change — rien à faire ici
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Déclenché après que le texte a changé — rien à faire ici
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Déclenché à chaque frappe de l'utilisateur
                if (myMovieAdapter != null)
                    myMovieAdapter.getFilter().filter(s); // Filtre la liste selon le texte saisi
            }
        });
    }

    // =====================================================================
    // ÉTAPE 4 : TRAITEMENT (chargement et parsing des données API)
    // =====================================================================

    private void loadMovies() {
        // Construction de l'URL complète avec la clé API et la langue française
        String url = BASE_URL + "?api_key=" + TMDB_API_KEY + "&language=fr-FR";

        // Création de la file de requêtes réseau avec Volley
        RequestQueue queue = Volley.newRequestQueue(this);

        // Création de la requête HTTP GET vers l'API TMDB
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,

                // Callback succès : exécuté quand la réponse JSON est reçue
                response -> {
                    try {
                        // Extraction du tableau "results" contenant la liste des films
                        JSONArray results = response.getJSONArray("results");

                        // Création d'un tableau pour stocker les objets films
                        MyMovieData[] movies = new MyMovieData[results.length()];

                        // Parcours de chaque film dans le tableau JSON
                        for (int i = 0; i < results.length(); i++) {
                            JSONObject obj  = results.getJSONObject(i); // Un film en JSON
                            int    id       = obj.getInt("id");                          // ID unique du film
                            String title    = obj.getString("title");                    // Titre du film
                            String date     = obj.optString("release_date", "");         // Date de sortie (vide si absente)
                            String poster   = obj.optString("poster_path", "");          // Chemin de l'affiche (vide si absent)

                            // Création de l'objet film et ajout au tableau
                            movies[i] = new MyMovieData(id, title, date, poster);
                        }

                        // Création de l'adaptateur avec les films récupérés
                        myMovieAdapter = new MyMovieAdapter(movies, this);

                        // Liaison de l'adaptateur à la RecyclerView pour affichage
                        recyclerView.setAdapter(myMovieAdapter);

                    } catch (JSONException e) {
                        // En cas d'erreur de parsing JSON, on affiche l'erreur dans les logs
                        Log.e(TAG, "JSON error: " + e.getMessage());
                    }
                },

                // Callback erreur : exécuté si la requête réseau échoue
                error -> Log.e(TAG, "Volley error: " + error.getMessage()));

        // Ajout de la requête dans la file d'attente pour exécution
        queue.add(request);
    }
}