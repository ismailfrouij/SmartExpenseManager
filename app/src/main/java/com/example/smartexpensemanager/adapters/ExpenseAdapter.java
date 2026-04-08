package com.example.smartexpensemanager.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.smartexpensemanager.R;
import com.example.smartexpensemanager.models.Expense;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ExpenseAdapter — Adapter personnalisé pour afficher les dépenses dans un ListView.
 *
 * Concepts démontrés :
 *   - BaseAdapter personnalisé (au lieu de ArrayAdapter)
 *   - Pattern ViewHolder (optimisation du scroll)
 *   - Couleur dynamique par catégorie
 */
public class ExpenseAdapter extends BaseAdapter {

    private final Context context;
    private List<Expense> expenses;
    private final LayoutInflater inflater;

    // Couleurs par catégorie (code couleur hex)
    private static final Map<String, String> CATEGORY_COLORS = new HashMap<>();
    static {
        CATEGORY_COLORS.put("Alimentation",  "#4CAF50"); // vert
        CATEGORY_COLORS.put("Transport",     "#2196F3"); // bleu
        CATEGORY_COLORS.put("Loisirs",       "#FF9800"); // orange
        CATEGORY_COLORS.put("Logement",      "#9C27B0"); // violet
        CATEGORY_COLORS.put("Santé",         "#F44336"); // rouge
        CATEGORY_COLORS.put("Autre",         "#607D8B"); // gris
    }

    public ExpenseAdapter(Context context, List<Expense> expenses) {
        this.context = context;
        this.expenses = expenses;
        this.inflater = LayoutInflater.from(context);
    }

    /** Met à jour les données et rafraîchit la liste */
    public void updateData(List<Expense> newExpenses) {
        this.expenses = newExpenses;
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return expenses.size();
    }

    @Override
    public Expense getItem(int position) {
        return expenses.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_expense, parent, false);
            holder = new ViewHolder();
            holder.tvCategory    = convertView.findViewById(R.id.tvItemCategory);
            holder.tvAmount      = convertView.findViewById(R.id.tvItemAmount);
            holder.tvDescription = convertView.findViewById(R.id.tvItemDescription);
            holder.tvDate        = convertView.findViewById(R.id.tvItemDate);
            holder.viewColor     = convertView.findViewById(R.id.viewCategoryColor);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Expense expense = getItem(position);

        holder.tvCategory.setText(expense.getCategory());
        holder.tvAmount.setText(String.format("%.2f €", expense.getAmount()));
        holder.tvDescription.setText(expense.getDescription());
        holder.tvDate.setText(expense.getDate());

        // Couleur dynamique par catégorie
        String colorHex = CATEGORY_COLORS.get(expense.getCategory());
        if (colorHex == null) colorHex = "#607D8B";
        holder.viewColor.setBackgroundColor(android.graphics.Color.parseColor(colorHex));

        return convertView;
    }

    /** ViewHolder — évite les appels répétés à findViewById */
    private static class ViewHolder {
        TextView tvCategory;
        TextView tvAmount;
        TextView tvDescription;
        TextView tvDate;
        View viewColor;
    }
}
