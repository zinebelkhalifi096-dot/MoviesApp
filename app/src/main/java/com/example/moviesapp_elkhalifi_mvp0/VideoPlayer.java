package com.example.moviesapp_elkhalifi_mvp0;

import android.content.res.Configuration;
import android.os.Bundle;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.appcompat.app.AppCompatActivity;

// Activité qui lit une vidéo dans un WebView
public class VideoPlayer extends AppCompatActivity {

    private WebView webView;  // Navigateur intégré pour lire la vidéo
    private String  videoUrl; // URL de la vidéo à lire

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_player);

        // Récupère l'URL envoyée depuis l'activité précédente
        videoUrl = getIntent().getStringExtra("videoUrl");

        // Liaison avec le WebView du XML
        webView = findViewById(R.id.webView);

        // Configuration du WebView pour la lecture vidéo
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);               // Active JavaScript (requis pour YouTube)
        settings.setMediaPlaybackRequiresUserGesture(false); // Lecture automatique sans interaction
        settings.setDomStorageEnabled(true);               // Active le stockage local du navigateur

        webView.setWebChromeClient(new WebChromeClient()); // Gère le plein écran et les médias
        webView.setWebViewClient(new WebViewClient());     // Garde la navigation dans l'app
        webView.loadUrl(videoUrl);                         // Charge et lance la vidéo
    }

    // Recharge la vidéo si l'orientation de l'écran change
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (webView != null) webView.loadUrl(videoUrl);
    }

    // Met la vidéo en pause quand l'app passe en arrière-plan
    @Override
    protected void onPause() {
        super.onPause();
        if (webView != null) webView.onPause();
    }

    // Reprend la vidéo quand l'app revient au premier plan
    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) webView.onResume();
    }
}