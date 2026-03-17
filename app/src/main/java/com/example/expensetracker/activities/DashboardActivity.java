package com.example.expensetracker.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.expensetracker.SwipeToDeleteCallback;
import com.example.expensetracker.adapters.ExpenseAdapter;
import com.example.expensetracker.adapters.IncomeAdapter;
import com.example.expensetracker.api.ApiClient;
import com.example.expensetracker.databinding.ActivityDashboardBinding;
import com.example.expensetracker.models.Expense;
import com.example.expensetracker.models.Income;
import com.google.android.material.tabs.TabLayout;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardActivity extends AppCompatActivity {

    ActivityDashboardBinding binding;
    long userId;
    String userName;

    ExpenseAdapter expenseAdapter;
    IncomeAdapter incomeAdapter;

    // ✅ Keep track of current ItemTouchHelper
    ItemTouchHelper currentTouchHelper;

    int currentTab = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SharedPreferences prefs = getSharedPreferences("user", MODE_PRIVATE);
        userId = prefs.getLong("userId", -1);
        userName = prefs.getString("userName", "User");

        if (userId == -1) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        binding.tvWelcome.setText("Welcome, " + userName + "!");

        // Setup tabs
        binding.tabLayout.addTab(
                binding.tabLayout.newTab().setText("💰 Income"));
        binding.tabLayout.addTab(
                binding.tabLayout.newTab().setText("💸 Expenses"));

        // Initialize adapters
        incomeAdapter = new IncomeAdapter(new ArrayList<>());
        expenseAdapter = new ExpenseAdapter(new ArrayList<>());

        // Setup RecyclerView
        binding.recyclerView.setLayoutManager(
                new LinearLayoutManager(this));

        // ✅ Load income first (tab 0)
        showIncomeTab();
        loadTotals();

        // Tab listener
        binding.tabLayout.addOnTabSelectedListener(
                new TabLayout.OnTabSelectedListener() {
                    @Override
                    public void onTabSelected(TabLayout.Tab tab) {
                        currentTab = tab.getPosition();
                        if (currentTab == 0) {
                            showIncomeTab();
                        } else {
                            showExpenseTab();
                        }
                    }
                    @Override
                    public void onTabUnselected(TabLayout.Tab tab) {}
                    @Override
                    public void onTabReselected(TabLayout.Tab tab) {
                        if (currentTab == 0) loadIncome();
                        else loadExpenses();
                    }
                });

        binding.fabAddExpense.setOnClickListener(v ->
                startActivity(new Intent(this,
                        AddExpenseActivity.class)));

        binding.fabAddIncome.setOnClickListener(v ->
                startActivity(new Intent(this,
                        AddIncomeActivity.class)));

        binding.btnLogout.setOnClickListener(v -> {
            prefs.edit().clear().apply();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (currentTab == 0) showIncomeTab();
        else showExpenseTab();
        loadTotals();
    }

    // ✅ Show income tab - detach old swipe, attach income swipe
    private void showIncomeTab() {
        binding.recyclerView.setAdapter(incomeAdapter);
        // ✅ Detach previous swipe first
        detachCurrentSwipe();
        // ✅ Attach income swipe only
        currentTouchHelper = createIncomeSwipe();
        currentTouchHelper.attachToRecyclerView(binding.recyclerView);
        loadIncome();
    }

    // ✅ Show expense tab - detach old swipe, attach expense swipe
    private void showExpenseTab() {
        binding.recyclerView.setAdapter(expenseAdapter);
        // ✅ Detach previous swipe first
        detachCurrentSwipe();
        // ✅ Attach expense swipe only
        currentTouchHelper = createExpenseSwipe();
        currentTouchHelper.attachToRecyclerView(binding.recyclerView);
        loadExpenses();
    }

    // ✅ Detach current swipe helper
    private void detachCurrentSwipe() {
        if (currentTouchHelper != null) {
            currentTouchHelper.attachToRecyclerView(null);
            currentTouchHelper = null;
        }
    }

    // ✅ Load expenses
    private void loadExpenses() {
        ApiClient.getApiService().getExpenses(userId)
                .enqueue(new Callback<List<Expense>>() {
                    @Override
                    public void onResponse(
                            Call<List<Expense>> call,
                            Response<List<Expense>> response) {
                        if (response.isSuccessful() &&
                                response.body() != null) {
                            expenseAdapter.updateData(response.body());
                        }
                    }
                    @Override
                    public void onFailure(
                            Call<List<Expense>> call, Throwable t) {
                        Toast.makeText(DashboardActivity.this,
                                "Error loading expenses!",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // ✅ Load income
    private void loadIncome() {
        ApiClient.getApiService().getIncome(userId)
                .enqueue(new Callback<List<Income>>() {
                    @Override
                    public void onResponse(
                            Call<List<Income>> call,
                            Response<List<Income>> response) {
                        if (response.isSuccessful() &&
                                response.body() != null) {
                            incomeAdapter.updateData(response.body());
                        }
                    }
                    @Override
                    public void onFailure(
                            Call<List<Income>> call, Throwable t) {
                        Toast.makeText(DashboardActivity.this,
                                "Error loading income!",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // ✅ Create expense swipe helper
    private ItemTouchHelper createExpenseSwipe() {
        return new ItemTouchHelper(
                new SwipeToDeleteCallback(this) {
                    @Override
                    public void onSwiped(
                            @NonNull RecyclerView.ViewHolder viewHolder,
                            int direction) {

                        int position =
                                viewHolder.getAdapterPosition();

                        if (position < 0 ||
                                position >= expenseAdapter
                                        .getItemCount()) {
                            expenseAdapter.notifyDataSetChanged();
                            return;
                        }

                        Expense expense =
                                expenseAdapter.getItem(position);

                        if (expense == null ||
                                expense.getId() == null) {
                            expenseAdapter.notifyDataSetChanged();
                            return;
                        }

                        new AlertDialog.Builder(DashboardActivity.this)
                                .setTitle("Delete Expense")
                                .setMessage("Delete "
                                        + expense.getCategory()
                                        + " ₹" + expense.getAmount()
                                        + "?")
                                .setPositiveButton("Delete",
                                        (dialog, which) -> {
                                            // ✅ Remove from list
                                            expenseAdapter.removeItem(
                                                    position);
                                            // ✅ Call expense delete API
                                            ApiClient.getApiService()
                                                    .deleteExpense(
                                                            userId,
                                                            expense.getId())
                                                    .enqueue(
                                                            new Callback<Void>() {
                                                                @Override
                                                                public void onResponse(
                                                                        Call<Void> c,
                                                                        Response<Void> r) {
                                                                    if (r.isSuccessful()) {
                                                                        loadTotals();
                                                                        Toast.makeText(
                                                                                        DashboardActivity.this,
                                                                                        "Expense deleted!",
                                                                                        Toast.LENGTH_SHORT)
                                                                                .show();
                                                                    } else {
                                                                        loadExpenses();
                                                                        Toast.makeText(
                                                                                        DashboardActivity.this,
                                                                                        "Delete failed!",
                                                                                        Toast.LENGTH_SHORT)
                                                                                .show();
                                                                    }
                                                                }
                                                                @Override
                                                                public void onFailure(
                                                                        Call<Void> c,
                                                                        Throwable t) {
                                                                    loadExpenses();
                                                                    Toast.makeText(
                                                                                    DashboardActivity.this,
                                                                                    "Connection failed!",
                                                                                    Toast.LENGTH_SHORT)
                                                                            .show();
                                                                }
                                                            });
                                        })
                                .setNegativeButton("Cancel",
                                        (dialog, which) ->
                                                expenseAdapter
                                                        .notifyItemChanged(
                                                                position))
                                .setOnCancelListener(dialog ->
                                        expenseAdapter
                                                .notifyItemChanged(
                                                        position))
                                .show();
                    }
                });
    }

    // ✅ Create income swipe helper
    private ItemTouchHelper createIncomeSwipe() {
        return new ItemTouchHelper(
                new SwipeToDeleteCallback(this) {
                    @Override
                    public void onSwiped(
                            @NonNull RecyclerView.ViewHolder viewHolder,
                            int direction) {

                        int position =
                                viewHolder.getAdapterPosition();

                        if (position < 0 ||
                                position >= incomeAdapter
                                        .getItemCount()) {
                            incomeAdapter.notifyDataSetChanged();
                            return;
                        }

                        Income income =
                                incomeAdapter.getItem(position);

                        if (income == null ||
                                income.getId() == null) {
                            incomeAdapter.notifyDataSetChanged();
                            return;
                        }

                        new AlertDialog.Builder(DashboardActivity.this)
                                .setTitle("Delete Income")
                                .setMessage("Delete "
                                        + income.getSource()
                                        + " ₹" + income.getAmount()
                                        + "?")
                                .setPositiveButton("Delete",
                                        (dialog, which) -> {
                                            // ✅ Remove from list
                                            incomeAdapter.removeItem(
                                                    position);
                                            // ✅ Call income delete API
                                            ApiClient.getApiService()
                                                    .deleteIncome(
                                                            userId,
                                                            income.getId())
                                                    .enqueue(
                                                            new Callback<Void>() {
                                                                @Override
                                                                public void onResponse(
                                                                        Call<Void> c,
                                                                        Response<Void> r) {
                                                                    if (r.isSuccessful()) {
                                                                        loadTotals();
                                                                        Toast.makeText(
                                                                                        DashboardActivity.this,
                                                                                        "Income deleted!",
                                                                                        Toast.LENGTH_SHORT)
                                                                                .show();
                                                                    } else {
                                                                        loadIncome();
                                                                        Toast.makeText(
                                                                                        DashboardActivity.this,
                                                                                        "Delete failed!",
                                                                                        Toast.LENGTH_SHORT)
                                                                                .show();
                                                                    }
                                                                }
                                                                @Override
                                                                public void onFailure(
                                                                        Call<Void> c,
                                                                        Throwable t) {
                                                                    loadIncome();
                                                                    Toast.makeText(
                                                                                    DashboardActivity.this,
                                                                                    "Connection failed!",
                                                                                    Toast.LENGTH_SHORT)
                                                                            .show();
                                                                }
                                                            });
                                        })
                                .setNegativeButton("Cancel",
                                        (dialog, which) ->
                                                incomeAdapter
                                                        .notifyItemChanged(
                                                                position))
                                .setOnCancelListener(dialog ->
                                        incomeAdapter
                                                .notifyItemChanged(
                                                        position))
                                .show();
                    }
                });
    }

    // ✅ Load totals
    private void loadTotals() {
        final double[] incomeTotal = {0};
        final double[] expenseTotal = {0};

        ApiClient.getApiService().getTotalExpenses(userId)
                .enqueue(new Callback<Double>() {
                    @Override
                    public void onResponse(
                            Call<Double> call,
                            Response<Double> response) {
                        if (response.isSuccessful() &&
                                response.body() != null) {
                            expenseTotal[0] = response.body();
                            binding.tvTotalExpense.setText(
                                    "₹" + expenseTotal[0]);
                            binding.tvBalance.setText(
                                    "₹" + (incomeTotal[0]
                                            - expenseTotal[0]));
                        } else {
                            binding.tvTotalExpense.setText("₹0.0");
                        }
                    }
                    @Override
                    public void onFailure(
                            Call<Double> call, Throwable t) {
                        binding.tvTotalExpense.setText("₹0.0");
                    }
                });

        ApiClient.getApiService().getTotalIncome(userId)
                .enqueue(new Callback<Double>() {
                    @Override
                    public void onResponse(
                            Call<Double> call,
                            Response<Double> response) {
                        if (response.isSuccessful() &&
                                response.body() != null) {
                            incomeTotal[0] = response.body();
                            binding.tvTotalIncome.setText(
                                    "₹" + incomeTotal[0]);
                            binding.tvBalance.setText(
                                    "₹" + (incomeTotal[0]
                                            - expenseTotal[0]));
                        } else {
                            binding.tvTotalIncome.setText("₹0.0");
                        }
                    }
                    @Override
                    public void onFailure(
                            Call<Double> call, Throwable t) {
                        binding.tvTotalIncome.setText("₹0.0");
                    }
                });
    }
}