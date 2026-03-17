package com.example.expensetracker.activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.expensetracker.api.ApiClient;
import com.example.expensetracker.databinding.ActivityAddExpenseBinding;
import com.example.expensetracker.models.Expense;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddExpenseActivity extends AppCompatActivity {

    ActivityAddExpenseBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddExpenseBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // ✅ Get THIS user's ID
        SharedPreferences prefs = getSharedPreferences("user", MODE_PRIVATE);
        long userId = prefs.getLong("userId", -1);

        // Set today's date
        String today = java.time.LocalDate.now().toString();
        binding.etDate.setText(today);

        binding.btnSave.setOnClickListener(v -> {
            String amountStr = binding.etAmount.getText().toString().trim();
            String category = binding.etCategory.getText().toString().trim();
            String description = binding.etDescription.getText()
                    .toString().trim();
            String date = binding.etDate.getText().toString().trim();

            if (amountStr.isEmpty() || category.isEmpty() || date.isEmpty()) {
                Toast.makeText(this, "Please fill required fields",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            double amount = Double.parseDouble(amountStr);
            Expense expense = new Expense(amount, category, description, date);

            // ✅ Add expense for THIS user only
            ApiClient.getApiService().addExpense(userId, expense)
                    .enqueue(new Callback<Expense>() {
                        @Override
                        public void onResponse(Call<Expense> call,
                                               Response<Expense> response) {
                            if (response.isSuccessful()) {
                                Toast.makeText(AddExpenseActivity.this,
                                        "Expense added!",
                                        Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                Toast.makeText(AddExpenseActivity.this,
                                        "Failed to add expense!",
                                        Toast.LENGTH_SHORT).show();
                            }
                        }
                        @Override
                        public void onFailure(Call<Expense> call,
                                              Throwable t) {
                            Toast.makeText(AddExpenseActivity.this,
                                    "Connection failed!",
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }
}