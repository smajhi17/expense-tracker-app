package com.example.expensetracker.activities;

import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import com.example.expensetracker.api.ApiClient;
import com.example.expensetracker.databinding.ActivityAddIncomeBinding;
import com.example.expensetracker.models.Income;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddIncomeActivity extends AppCompatActivity {

    ActivityAddIncomeBinding binding;

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddIncomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // ✅ Get THIS user's ID
        SharedPreferences prefs = getSharedPreferences("user", MODE_PRIVATE);
        long userId = prefs.getLong("userId", -1);

        // Set today's date
        String today = java.time.LocalDate.now().toString();
        binding.etDate.setText(today);

        binding.btnSave.setOnClickListener(v -> {
            String amountStr = binding.etAmount.getText().toString().trim();
            String source = binding.etSource.getText().toString().trim();
            String date = binding.etDate.getText().toString().trim();

            if (amountStr.isEmpty() || source.isEmpty() || date.isEmpty()) {
                Toast.makeText(this, "Please fill all fields",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            double amount = Double.parseDouble(amountStr);
            Income income = new Income(amount, source, date);

            // ✅ Add income for THIS user only
            ApiClient.getApiService().addIncome(userId, income)
                    .enqueue(new Callback<Income>() {
                        @Override
                        public void onResponse(Call<Income> call,
                                               Response<Income> response) {
                            if (response.isSuccessful()) {
                                Toast.makeText(AddIncomeActivity.this,
                                        "Income added!",
                                        Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                Toast.makeText(AddIncomeActivity.this,
                                        "Failed to add income!",
                                        Toast.LENGTH_SHORT).show();
                            }
                        }
                        @Override
                        public void onFailure(Call<Income> call,
                                              Throwable t) {
                            Toast.makeText(AddIncomeActivity.this,
                                    "Connection failed!",
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }
}