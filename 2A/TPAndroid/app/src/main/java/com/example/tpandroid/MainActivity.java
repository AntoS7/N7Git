package com.example.tpandroid;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    // Méthode appelée au démarrage de l'activité principale
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Active l'affichage en plein écran avec gestion des marges système
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        // Gère les marges automatiques liées aux barres système (status bar, navigation bar)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.accueil), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialisation et association du bouton Client à l'écouteur d'événements
        Button btn_cli = (Button) findViewById(R.id.BT_S_C);
        btn_cli.setOnClickListener(this);

        // Initialisation et association du bouton Serveur à l'écouteur d'événements
        Button btn_serv = (Button) findViewById(R.id.BT_S_S);
        btn_serv.setOnClickListener(this);
    }

    // Méthode appelée lors du clic sur un des boutons
    @Override
    public void onClick(View v) {
        if (v.getId()==R.id.BT_S_C) {
            // Action si le bouton Client est cliqué : changer le texte et lancer l'activité SmartHouse
            Button btn = (Button) findViewById(R.id.BT_S_C);
            btn.setText("Lancement du client !");
            Intent playIntent = new Intent(this, SmartHouse.class);
            startActivity(playIntent);
        }
        if (v.getId()==R.id.BT_S_S) {
            // Action si le bouton Serveur est cliqué : changer le texte du bouton client et lancer l'activité WaitLinkServer
            Button btn = (Button) findViewById(R.id.BT_S_C);
            btn.setText("Lancement du client");
            Intent playIntent = new Intent(this, WaitLinkServer.class);
            startActivity(playIntent);
        }
    }
}