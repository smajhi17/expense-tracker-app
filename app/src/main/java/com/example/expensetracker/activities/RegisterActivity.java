package com.example.expensetracker.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.expensetracker.api.ApiClient;
import com.example.expensetracker.databinding.ActivityRegisterBinding;
import com.example.expensetracker.models.User;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    ActivityRegisterBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnRegister.setOnClickListener(v -> {
            String name = binding.etName.getText().toString().trim();
            String email = binding.etEmail.getText().toString().trim();
            String password = binding.etPassword.getText().toString().trim();

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            User user = new User(name, email, password);

            ApiClient.getApiService().register(user)
                    .enqueue(new Callback<User>() {
                        @Override
                        public void onResponse(Call<User> call,
                                               Response<User> response) {
                            if (response.isSuccessful()) {
                                Toast.makeText(RegisterActivity.this,
                                        "Registered! Please login.",
                                        Toast.LENGTH_SHORT).show();
                                startActivity(new Intent(RegisterActivity.this,
                                        LoginActivity.class));
                                finish();
                            } else {
                                Toast.makeText(RegisterActivity.this,
                                        "Email already exists!",
                                        Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<User> call, Throwable t) {
                            Toast.makeText(RegisterActivity.this,
                                    "Connection failed! Check your IP address.",
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        });

        binding.tvLogin.setOnClickListener(v -> finish());
    }
}
