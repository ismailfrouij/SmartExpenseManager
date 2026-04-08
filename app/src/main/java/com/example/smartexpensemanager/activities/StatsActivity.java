package com.example.smartexpensemanager.activities;

import android.os.Bundle;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smartexpensemanager.R;
import com.example.smartexpensemanager.models.Expense;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.realm.Realm;
import io.realm.RealmResults;

/**
 * StatsActivity — Statistiques des dépenses.
 *
 * Affiche :
 *   - Le total général
 *   - Le nombre de dépenses
 *   - La répartition par catégorie (montant + pourcentage)
 *
 * Concepts TP démontrés :
 *   - Troisième activité (minimum 3 requis)
 *   - Realm (lecture agrégée)
 *   - ListView avec SimpleAdapter
 *   - Calculs de logique métier
 */
public class StatsActivity extends AppCompatActivity {

    private Realm realm;
    private TextView tvStatsTotal, tvStatsCount;
    private ListView listViewStats;

    private static final String[] CATEGORIES = {
            "Alimentation", "Transport", "Loisirs", "Logement", "Santé", "Autre"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        realm = Realm.getDefaultInstance();

        tvStatsTotal  = findViewById(R.id.tvStatsTotal);
        tvStatsCount  = findViewById(R.id.tvStatsCount);
        listViewStats = findViewById(R.id.listViewStats);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Statistiques");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        loadStats();
    }

    private void loadStats() {
        RealmResults<Expense> allExpenses = realm.where(Expense.class).findAll();

        // Total général
        double total = 0;
        for (Expense e : allExpenses) {
            total += e.getAmount();
        }
        tvStatsTotal.setText(String.format("Total : %.2f €", total));
        tvStatsCount.setText("Nombre de dépenses : " + allExpenses.size());

        // Répartition par catégorie
        List<Map<String, String>> statsList = new ArrayList<>();

        for (String cat : CATEGORIES) {
            RealmResults<Expense> catResults = realm.where(Expense.class)
                    .equalTo("category", cat)
                    .findAll();

            double catTotal = 0;
            for (Expense e : catResults) {
                catTotal += e.getAmount();
            }

            if (catResults.size() > 0) {
                double percent = (total > 0) ? (catTotal / total * 100) : 0;

                Map<String, String> map = new HashMap<>();
                map.put("category", cat);
                map.put("detail", String.format("%d dépense(s) — %.2f € (%.1f%%)",
                        catResults.size(), catTotal, percent));
                statsList.add(map);
            }
        }

        // SimpleAdapter pour la liste de stats
        SimpleAdapter statsAdapter = new SimpleAdapter(
                this,
                statsList,
                android.R.layout.simple_list_item_2,
                new String[]{"category", "detail"},
                new int[]{android.R.id.text1, android.R.id.text2}
        );
        listViewStats.setAdapter(statsAdapter);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (realm != null && !realm.isClosed()) {
            realm.close();
        }
    }
}
