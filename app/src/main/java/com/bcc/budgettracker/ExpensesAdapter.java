package com.bcc.budgettracker;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class ExpensesAdapter extends RecyclerView.Adapter<ExpensesAdapter.VH> {

    public interface OnItemActionListener {
        void onEdit(Expense expense);
        void onDelete(Expense expense);
    }

    private final List<Expense> items;
    private final OnItemActionListener listener;

    public ExpensesAdapter(List<Expense> items, OnItemActionListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_expense, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Expense e = items.get(position);
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("en", "ZA"));
        h.amount.setText(nf.format(e.getAmount()));
        h.category.setText(e.getCategory());
        h.date.setText(e.getDate());
        h.description.setText(e.getDescription() == null ? "" : e.getDescription());

        h.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(e);
        });
        h.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(e);
        });
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView amount, category, date, description;
        ImageButton btnEdit, btnDelete;
        VH(View v) {
            super(v);
            amount = v.findViewById(R.id.tvAmount);
            category = v.findViewById(R.id.tvCategory);
            date = v.findViewById(R.id.tvDate);
            description = v.findViewById(R.id.tvDescription);
            btnEdit = v.findViewById(R.id.btnEdit);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}
