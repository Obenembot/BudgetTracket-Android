package com.bcc.budgettracker;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;
import java.util.Locale;

public class AddExpenseActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "extra_id";

    private TextInputEditText etAmount, etDate, etDescription;
    private AutoCompleteTextView etCategory;
    private Button btnSave;

    private DatabaseHelper db;
    private int editId = -1;
    private final Calendar calendar = Calendar.getInstance();

    private static final String[] CATEGORIES = {
            "Food", "Transport", "Housing", "Utilities", "Entertainment",
            "Health", "Shopping", "Education", "Savings", "Other"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = new DatabaseHelper(this);

        etAmount = findViewById(R.id.etAmount);
        etCategory = findViewById(R.id.etCategory);
        etDate = findViewById(R.id.etDate);
        etDescription = findViewById(R.id.etDescription);
        btnSave = findViewById(R.id.btnSave);

        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, CATEGORIES);
        etCategory.setAdapter(catAdapter);

        etDate.setOnClickListener(v -> showDatePicker());
        etDate.setFocusable(false);

        editId = getIntent().getIntExtra(EXTRA_ID, -1);
        if (editId != -1) {
            setTitle(R.string.edit_expense);
            loadExisting(editId);
        } else {
            setTitle(R.string.add_expense);
            updateDateField();
        }

        btnSave.setOnClickListener(v -> save());
    }

    private void loadExisting(int id) {
        Expense e = db.getExpense(id);
        if (e == null) return;
        etAmount.setText(String.valueOf(e.getAmount()));
        etCategory.setText(e.getCategory(), false);
        etDate.setText(e.getDate());
        etDescription.setText(e.getDescription());
    }

    private void showDatePicker() {
        DatePickerDialog dpd = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    updateDateField();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        dpd.show();
    }

    private void updateDateField() {
        String formatted = String.format(Locale.getDefault(), "%04d-%02d-%02d",
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.DAY_OF_MONTH));
        etDate.setText(formatted);
    }

    private void save() {
        String amountStr = textOf(etAmount);
        String category = etCategory.getText() == null ? "" : etCategory.getText().toString().trim();
        String date = textOf(etDate);
        String description = textOf(etDescription);

        if (TextUtils.isEmpty(amountStr)) {
            etAmount.setError(getString(R.string.required));
            return;
        }
        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException ex) {
            etAmount.setError(getString(R.string.invalid_number));
            return;
        }
        if (amount <= 0) {
            etAmount.setError(getString(R.string.invalid_number));
            return;
        }
        if (TextUtils.isEmpty(category)) {
            etCategory.setError(getString(R.string.required));
            return;
        }
        if (TextUtils.isEmpty(date)) {
            Toast.makeText(this, R.string.required, Toast.LENGTH_SHORT).show();
            return;
        }

        Expense e = new Expense();
        e.setAmount(amount);
        e.setCategory(category);
        e.setDate(date);
        e.setDescription(description);

        if (editId == -1) {
            db.insertExpense(e);
            Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show();
        } else {
            db.updateExpense(editId, e);
            Toast.makeText(this, R.string.updated, Toast.LENGTH_SHORT).show();
        }
        finish();
    }

    private String textOf(EditText e) {
        return e.getText() == null ? "" : e.getText().toString().trim();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
