package com.bcc.budgettracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements ExpensesAdapter.OnItemActionListener {

    private DatabaseHelper db;
    private ExpensesAdapter adapter;
    private final List<Expense> data = new ArrayList<>();
    private TextView tvTotal, tvEmpty;
    private RecyclerView recycler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);

        tvTotal = findViewById(R.id.tvTotal);
        tvEmpty = findViewById(R.id.tvEmpty);
        recycler = findViewById(R.id.recycler);
        FloatingActionButton fab = findViewById(R.id.fabAdd);

        adapter = new ExpensesAdapter(data, this);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        fab.setOnClickListener(v -> {
            Intent i = new Intent(this, AddExpenseActivity.class);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        data.clear();
        data.addAll(db.getAllExpenses());
        adapter.notifyDataSetChanged();
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("en", "ZA"));
        tvTotal.setText(getString(R.string.total_label, nf.format(db.getTotal())));
        tvEmpty.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);
        recycler.setVisibility(data.isEmpty() ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onEdit(Expense expense) {
        Intent i = new Intent(this, AddExpenseActivity.class);
        i.putExtra(AddExpenseActivity.EXTRA_ID, expense.getId());
        startActivity(i);
    }

    @Override
    public void onDelete(final Expense expense) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_title)
                .setMessage(R.string.delete_message)
                .setPositiveButton(R.string.delete, (d, w) -> {
                    db.deleteExpense(expense.getId());
                    refresh();
                    Snackbar.make(recycler, R.string.deleted, Snackbar.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
