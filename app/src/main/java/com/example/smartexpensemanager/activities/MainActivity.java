package com.example.smartexpensemanager.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smartexpensemanager.R;
import com.example.smartexpensemanager.adapters.ExpenseAdapter;
import com.example.smartexpensemanager.models.Expense;

import java.util.ArrayList;
import java.util.List;

import io.realm.Realm;
import io.realm.RealmResults;
import io.realm.Sort;

/**
 * MainActivity — Écran principal.
 *
 * Rôle :
 *   - Affiche la liste des dépenses (ListView + Adapter personnalisé)
 *   - Affiche le total des dépenses
 *   - Permet le filtrage par catégorie (Spinner)
 *   - Clic court → Modifier  |  Clic long → Supprimer
 *   - Menu → Ajouter, Statistiques, Définir budget
 *   - Alerte si le budget mensuel est dépassé
 *
 * Concepts TP démontrés :
 *   - ListView + BaseAdapter personnalisé
 *   - Menu XML + onOptionsItemSelected
 *   - Intent (navigation vers AddExpenseActivity, StatsActivity)
 *   - Realm (Read, Delete)
 *   - Toast, AlertDialog
 *   - Spinner (filtrage)
 */
public class MainActivity extends AppCompatActivity {

    private Realm realm;
    private ListView listView;
    private ExpenseAdapter adapter;
    private TextView tvTotal, tvBudgetInfo;
    private Spinner spinnerFilter;

    private double monthlyBudget = 0;

    // Catégories pour le filtre
    private static final String[] FILTER_OPTIONS = {
            "Toutes", "Alimentation", "Transport", "Loisirs", "Logement", "Santé", "Autre"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialisation de Realm
        realm = Realm.getDefaultInstance();

        // Liens vers les vues
        listView      = findViewById(R.id.listViewExpenses);
        tvTotal       = findViewById(R.id.tvTotal);
        tvBudgetInfo  = findViewById(R.id.tvBudgetInfo);
        spinnerFilter = findViewById(R.id.spinnerFilter);

        // Adapter personnalisé
        adapter = new ExpenseAdapter(this, new ArrayList<>());
        listView.setAdapter(adapter);

        // --- Spinner de filtre par catégorie ---
        ArrayAdapter<String> filterAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, FILTER_OPTIONS);
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilter.setAdapter(filterAdapter);

        spinnerFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                loadExpenses();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // --- Clic court → Modifier la dépense ---
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Expense expense = adapter.getItem(position);
            Intent intent = new Intent(MainActivity.this, AddExpenseActivity.class);
            intent.putExtra("expense_id", expense.getId()); // passage de l'ID
            startActivity(intent);
        });

        // --- Clic long → Supprimer la dépense ---
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            Expense expense = adapter.getItem(position);
            new AlertDialog.Builder(this)
                    .setTitle("Supprimer")
                    .setMessage("Supprimer cette dépense de " +
                            String.format("%.2f €", expense.getAmount()) + " ?")
                    .setPositiveButton("Oui", (dialog, which) -> {
                        deleteExpense(expense.getId());
                    })
                    .setNegativeButton("Non", null)
                    .show();
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadExpenses(); // Rafraîchir à chaque retour sur l'écran
    }

    // =====================================================
    //  CRUD — Lecture et suppression
    // =====================================================

    /** Charge les dépenses depuis Realm, applique le filtre, met à jour la liste */
    private void loadExpenses() {
        String selectedCategory = spinnerFilter.getSelectedItem().toString();

        RealmResults<Expense> results;
        if (selectedCategory.equals("Toutes")) {
            results = realm.where(Expense.class)
                    .sort("timestamp", Sort.DESCENDING)
                    .findAll();
        } else {
            results = realm.where(Expense.class)
                    .equalTo("category", selectedCategory)
                    .sort("timestamp", Sort.DESCENDING)
                    .findAll();
        }

        // Copier dans une ArrayList (nécessaire pour l'adapter)
        List<Expense> list = realm.copyFromRealm(results);
        adapter.updateData(list);

        // Calcul du total
        double total = 0;
        for (Expense e : list) {
            total += e.getAmount();
        }
        tvTotal.setText(String.format("Total : %.2f €", total));

        // Vérification du budget
        checkBudget(total);
    }

    /** Supprime une dépense par son ID (Realm transaction) */
    private void deleteExpense(String expenseId) {
        realm.executeTransaction(r -> {
            Expense toDelete = r.where(Expense.class)
                    .equalTo("id", expenseId)
                    .findFirst();
            if (toDelete != null) {
                toDelete.deleteFromRealm();
            }
        });
        Toast.makeText(this, "Dépense supprimée", Toast.LENGTH_SHORT).show();
        loadExpenses();
    }

    // =====================================================
    //  BUDGET
    // =====================================================

    /** Vérifie si le total dépasse le budget et affiche l'info */
    private void checkBudget(double total) {
        if (monthlyBudget <= 0) {
            tvBudgetInfo.setText("Budget : non défini");
            tvBudgetInfo.setTextColor(getResources().getColor(android.R.color.darker_gray));
        } else if (total > monthlyBudget) {
            double depassement = total - monthlyBudget;
            tvBudgetInfo.setText(String.format("⚠ Budget dépassé de %.2f € (budget : %.2f €)",
                    depassement, monthlyBudget));
            tvBudgetInfo.setTextColor(getResources().getColor(android.R.color.holo_red_dark));

            // Alerte visuelle
            Toast.makeText(this, "⚠ Attention : budget dépassé !", Toast.LENGTH_LONG).show();
        } else {
            double restant = monthlyBudget - total;
            tvBudgetInfo.setText(String.format("Budget restant : %.2f € / %.2f €",
                    restant, monthlyBudget));
            tvBudgetInfo.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        }
    }

    /** Boîte de dialogue pour définir le budget mensuel */
    private void showBudgetDialog() {
        android.widget.EditText input = new android.widget.EditText(this);
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER |
                android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint("Montant du budget (€)");

        if (monthlyBudget > 0) {
            input.setText(String.valueOf(monthlyBudget));
        }

        new AlertDialog.Builder(this)
                .setTitle("Définir le budget mensuel")
                .setView(input)
                .setPositiveButton("OK", (dialog, which) -> {
                    String text = input.getText().toString().trim();
                    if (!text.isEmpty()) {
                        try {
                            monthlyBudget = Double.parseDouble(text);
                            loadExpenses(); // recalculer
                            Toast.makeText(this,
                                    "Budget défini : " + monthlyBudget + " €",
                                    Toast.LENGTH_SHORT).show();
                        } catch (NumberFormatException e) {
                            Toast.makeText(this, "Montant invalide", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    // =====================================================
    //  MENU
    // =====================================================

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_add) {
            startActivity(new Intent(this, AddExpenseActivity.class));
            return true;
        } else if (id == R.id.action_stats) {
            startActivity(new Intent(this, StatsActivity.class));
            return true;
        } else if (id == R.id.action_budget) {
            showBudgetDialog();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // =====================================================
    //  LIFECYCLE
    // =====================================================

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (realm != null && !realm.isClosed()) {
            realm.close();
        }
    }
}
