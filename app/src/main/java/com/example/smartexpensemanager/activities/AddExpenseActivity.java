package com.example.smartexpensemanager.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smartexpensemanager.R;
import com.example.smartexpensemanager.models.Expense;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.UUID;

import io.realm.Realm;

/**
 * AddExpenseActivity — Ajouter ou modifier une dépense.
 *
 * Mode Ajout : si aucun "expense_id" n'est passé via Intent.
 * Mode Édition : si un "expense_id" est passé → pré-remplissage des champs.
 *
 * Concepts TP démontrés :
 *   - EditText, Spinner, Button
 *   - Validation des inputs
 *   - Intent extras (réception de données)
 *   - Realm (Create + Update)
 *   - DatePickerDialog
 *   - LinearLayout dans le XML
 */
public class AddExpenseActivity extends AppCompatActivity {

    private EditText etAmount, etDescription;
    private Spinner spinnerCategory;
    private Button btnSave, btnPickDate;
    private TextView tvTitle, tvSelectedDate;

    private Realm realm;
    private String editExpenseId = null; // null = mode ajout
    private String selectedDate = "";

    private static final String[] CATEGORIES = {
            "Alimentation", "Transport", "Loisirs", "Logement", "Santé", "Autre"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        realm = Realm.getDefaultInstance();

        // Liens vers les vues
        tvTitle         = findViewById(R.id.tvFormTitle);
        etAmount        = findViewById(R.id.etAmount);
        etDescription   = findViewById(R.id.etDescription);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnSave         = findViewById(R.id.btnSave);
        btnPickDate     = findViewById(R.id.btnPickDate);
        tvSelectedDate  = findViewById(R.id.tvSelectedDate);

        // Spinner des catégories
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, CATEGORIES);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(catAdapter);

        // Date par défaut = aujourd'hui
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        selectedDate = sdf.format(Calendar.getInstance().getTime());
        tvSelectedDate.setText(selectedDate);

        // DatePicker
        btnPickDate.setOnClickListener(v -> showDatePicker());

        // --- Mode édition ? ---
        editExpenseId = getIntent().getStringExtra("expense_id");
        if (editExpenseId != null) {
            tvTitle.setText("Modifier la dépense");
            btnSave.setText("Mettre à jour");
            loadExpenseData(editExpenseId);
        }

        // Bouton sauvegarder
        btnSave.setOnClickListener(v -> saveExpense());
    }

    // =====================================================
    //  DATE PICKER
    // =====================================================

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) -> {
            selectedDate = String.format(Locale.getDefault(),
                    "%04d-%02d-%02d", year, month + 1, day);
            tvSelectedDate.setText(selectedDate);
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    // =====================================================
    //  CHARGEMENT (mode édition)
    // =====================================================

    private void loadExpenseData(String id) {
        Expense expense = realm.where(Expense.class)
                .equalTo("id", id)
                .findFirst();

        if (expense != null) {
            etAmount.setText(String.valueOf(expense.getAmount()));
            etDescription.setText(expense.getDescription());
            selectedDate = expense.getDate();
            tvSelectedDate.setText(selectedDate);

            // Sélectionner la bonne catégorie dans le Spinner
            for (int i = 0; i < CATEGORIES.length; i++) {
                if (CATEGORIES[i].equals(expense.getCategory())) {
                    spinnerCategory.setSelection(i);
                    break;
                }
            }
        }
    }

    // =====================================================
    //  VALIDATION + SAUVEGARDE
    // =====================================================

    private void saveExpense() {
        String amountStr   = etAmount.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String category    = spinnerCategory.getSelectedItem().toString();

        // --- Validation des inputs ---
        if (amountStr.isEmpty()) {
            etAmount.setError("Le montant est requis");
            etAmount.requestFocus();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            etAmount.setError("Montant invalide");
            etAmount.requestFocus();
            return;
        }

        if (amount <= 0) {
            etAmount.setError("Le montant doit être positif");
            etAmount.requestFocus();
            return;
        }

        if (description.isEmpty()) {
            etDescription.setError("La description est requise");
            etDescription.requestFocus();
            return;
        }

        if (selectedDate.isEmpty()) {
            Toast.makeText(this, "Veuillez choisir une date", Toast.LENGTH_SHORT).show();
            return;
        }

        // --- Écriture Realm ---
        try {
            realm.executeTransaction(r -> {
                if (editExpenseId != null) {
                    Expense expense = r.where(Expense.class)
                            .equalTo("id", editExpenseId)
                            .findFirst();
                    if (expense == null) return;
                    expense.setAmount(amount);
                    expense.setCategory(category);
                    expense.setDescription(description);
                    expense.setDate(selectedDate);
                } else {
                    Expense expense = new Expense();
                    expense.setId(UUID.randomUUID().toString());
                    expense.setTimestamp(System.currentTimeMillis());
                    expense.setAmount(amount);
                    expense.setCategory(category);
                    expense.setDescription(description);
                    expense.setDate(selectedDate);
                    r.copyToRealm(expense);
                }
            });
            Toast.makeText(this, "Dépense ajoutée", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "ERREUR: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
            return; // ne pas appeler finish()
        }

        String message = (editExpenseId != null) ? "Dépense mise à jour" : "Dépense ajoutée";
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        finish(); // Retour à MainActivity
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
