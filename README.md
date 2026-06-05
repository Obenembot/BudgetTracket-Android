# Budget Tracker (HASD200-1 SA1)

A Java + SQLite Android budget tracking app implementing full CRUD on
expense records, built per the HASD200-1 SA1 rubric.

## Features (mapped to rubric)

| Rubric criterion | Where it's implemented |
|---|---|
| **Database Schema (10)** – SQLite `expenses` table with `id`, `amount`, `category`, `date`, `description` | `DatabaseHelper.onCreate` |
| **Main Activity Layout (10)** – list of all expenses with amount, category, date, delete button | `activity_main.xml`, `item_expense.xml`, `MainActivity` |
| **Add Expense + FAB (10)** – FAB opens `AddExpenseActivity` with EditText fields + `DatePickerDialog` + Save | `activity_main.xml` (FAB), `AddExpenseActivity` |
| **SQLite CRUD (20)** – `insertExpense`, `getAllExpenses`, `updateExpense(int id)`, `deleteExpense(int id)` using parameterised statements | `DatabaseHelper.java` |
| **Update Feature (10)** – Edit button per item pre-populates fields and calls `updateExpense()` | `ExpensesAdapter`, `AddExpenseActivity` (edit mode) |
| **Adapter (10)** – `ExpensesAdapter` with edit/delete click listeners | `ExpensesAdapter.java` |

## Run

1. Open the project folder in **Android Studio Hedgehog (2023.1.1)** or later.
2. Let Gradle sync (`compileSdk 34`, `minSdk 24`, Java 17).
3. Run on an emulator or device (API 24+).

## Project structure

```
BudgetTracker/
├─ build.gradle
├─ settings.gradle
├─ gradle.properties
├─ gradle/wrapper/gradle-wrapper.properties
└─ app/
   ├─ build.gradle
   └─ src/main/
      ├─ AndroidManifest.xml
      ├─ java/com/bcc/budgettracker/
      │  ├─ MainActivity.java
      │  ├─ AddExpenseActivity.java
      │  ├─ DatabaseHelper.java
      │  ├─ Expense.java
      │  └─ ExpensesAdapter.java
      └─ res/
         ├─ layout/   (activity_main, activity_add_expense, item_expense)
         ├─ values/   (strings, colors, themes)
         ├─ values-night/themes.xml
         ├─ drawable/ic_launcher_foreground.xml
         ├─ mipmap-anydpi-v26/ic_launcher(.xml|_round.xml)
         └─ xml/      (backup_rules, data_extraction_rules)
```

## Notes on security & best practice

All CRUD calls use parameterised arguments (`ContentValues` for writes,
`selectionArgs` for the `WHERE` clause), which is Android's binding-based
equivalent of JDBC `PreparedStatement` and prevents SQL injection.

The Activity Life Cycle is respected: `MainActivity.onResume()` re-queries
the database, so returning from `AddExpenseActivity` always reflects the
latest data.
