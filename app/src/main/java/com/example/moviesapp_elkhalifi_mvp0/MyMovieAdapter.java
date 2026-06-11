package com.example.moviesapp_elkhalifi_mvp0;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// Adaptateur qui relie la liste des films à la RecyclerView
public class MyMovieAdapter extends RecyclerView.Adapter<MyMovieAdapter.ViewHolder>
        implements Filterable {

    private final MyMovieData[] originalMovieData; // Liste complète (jamais modifiée)
    private List<MyMovieData>   filteredMovieData; // Liste affichée (peut être filtrée)
    private final Context       context;           // Contexte pour Glide et les Intents

    // Constructeur : reçoit les films et le contexte
    public MyMovieAdapter(MyMovieData[] myMovieData, Context context) {
        this.originalMovieData = myMovieData;
        this.filteredMovieData = new ArrayList<>(Arrays.asList(myMovieData)); // Copie pour le filtre
        this.context           = context;
    }

    // Crée le layout visuel d'une carte film
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.activity_movie_item_list, parent, false);
        return new ViewHolder(view);
    }

    // Remplit une carte avec les données du film à la position donnée
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MyMovieData movie = filteredMovieData.get(position);

        holder.textViewName.setText(movie.getMovieName()); // Affiche le titre
        holder.textViewDate.setText(movie.getMovieDate()); // Affiche la date

        // Charge l'affiche du film avec Glide
        Glide.with(context)
                .load("https://image.tmdb.org/t/p/w500" + movie.getMovieImage())
                .placeholder(android.R.drawable.ic_menu_gallery) // Image par défaut
                .into(holder.movieImage);

        // Clic sur un film → ouvre la page de détail
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, MovieDetailActivity.class);
            intent.putExtra("movieId", movie.getMovieId()); // Envoie l'ID du film
            context.startActivity(intent);
        });
    }

    // Retourne le nombre de films affichés
    @Override
    public int getItemCount() { return filteredMovieData.size(); }

    // ─── ViewHolder ───────────────────────────────────────────────────────────

    // Contient les vues d'une carte film
    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView movieImage;
        TextView  textViewName, textViewDate;

        // Liaison avec les vues XML de la carte
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            movieImage   = itemView.findViewById(R.id.imageview);
            textViewName = itemView.findViewById(R.id.textName);
            textViewDate = itemView.findViewById(R.id.textdate);
        }
    }

    // ─── Filter ───────────────────────────────────────────────────────────────

    // Retourne le filtre de recherche
    @Override
    public Filter getFilter() { return movieFilter; }

    private final Filter movieFilter = new Filter() {

        // Filtre la liste selon le texte saisi
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            List<MyMovieData> result = new ArrayList<>();

            if (constraint == null || constraint.length() == 0) {
                result.addAll(Arrays.asList(originalMovieData)); // Texte vide → affiche tout
            } else {
                String pattern = constraint.toString().toLowerCase().trim();
                for (MyMovieData m : originalMovieData) {
                    if (m.getMovieName().toLowerCase().contains(pattern))
                        result.add(m); // Garde les films dont le titre correspond
                }
            }

            FilterResults results = new FilterResults();
            results.values = result;
            return results;
        }

        // Met à jour la liste affichée avec les résultats filtrés
        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            filteredMovieData.clear();
            //noinspection unchecked
            filteredMovieData.addAll((List<MyMovieData>) results.values);
            notifyDataSetChanged(); // Rafraîchit la RecyclerView
        }
    };
}