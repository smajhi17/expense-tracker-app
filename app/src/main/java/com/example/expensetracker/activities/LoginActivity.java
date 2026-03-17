package com.example.expensetracker.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.expensetracker.api.ApiClient;
import com.example.expensetracker.databinding.ActivityLoginBinding;
import com.example.expensetracker.models.User;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    ActivityLoginBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // ✅ Check if already logged in
        SharedPreferences prefs = getSharedPreferences("user", MODE_PRIVATE);
        long savedId = prefs.getLong("userId", -1);
        if (savedId != -1) {
            startActivity(new Intent(this, DashboardActivity.class));
            finish();
            return;
        }

        // ✅ Start animations
        animateViews();

        // ✅ Button press scale animation
        addPressAnimation(binding.btnLogin);

        // ✅ Login button click
        binding.btnLogin.setOnClickListener(v -> {
            String email = binding.etEmail.getText().toString().trim();
            String password = binding.etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                // ✅ Shake animation on empty fields
                shakeView(binding.btnLogin);
                Toast.makeText(this, "Please fill all fields",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // ✅ Show loading state
            binding.btnLogin.setText("Signing in...");
            binding.btnLogin.setEnabled(false);

            User user = new User();
            user.setEmail(email);
            user.setPassword(password);

            ApiClient.getApiService().login(user)
                    .enqueue(new Callback<User>() {
                        @Override
                        public void onResponse(Call<User> call,
                                               Response<User> response) {
                            // ✅ Reset button
                            binding.btnLogin.setText("Sign In");
                            binding.btnLogin.setEnabled(true);

                            if (response.isSuccessful() &&
                                    response.body() != null) {

                                User loggedIn = response.body();

                                SharedPreferences.Editor editor =
                                        prefs.edit();
                                editor.clear();
                                editor.putLong("userId", loggedIn.getId());
                                editor.putString("userName",
                                        loggedIn.getName());
                                editor.putString("userEmail",
                                        loggedIn.getEmail());
                                editor.apply();

                                Toast.makeText(LoginActivity.this,
                                        "Welcome " + loggedIn.getName() + "!",
                                        Toast.LENGTH_SHORT).show();

                                // ✅ Animate out before going to dashboard
                                binding.getRoot()
                                        .animate()
                                        .alpha(0f)
                                        .translationY(-30f)
                                        .setDuration(300)
                                        .withEndAction(() -> {
                                            startActivity(new Intent(
                                                    LoginActivity.this,
                                                    DashboardActivity.class));
                                            finish();
                                            overridePendingTransition(
                                                    android.R.anim.fade_in,
                                                    android.R.anim.fade_out);
                                        }).start();

                            } else {
                                // ✅ Shake on wrong credentials
                                shakeView(binding.btnLogin);
                                Toast.makeText(LoginActivity.this,
                                        "Invalid email or password!",
                                        Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<User> call,
                                              Throwable t) {
                            // ✅ Reset button
                            binding.btnLogin.setText("Sign In");
                            binding.btnLogin.setEnabled(true);

                            shakeView(binding.btnLogin);
                            Toast.makeText(LoginActivity.this,
                                    "Connection failed! Check IP address.",
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        });

        // ✅ Register link
        binding.tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
            overridePendingTransition(
                    android.R.anim.slide_in_left,
                    android.R.anim.slide_out_right);
        });
    }

    // ✅ Entrance animations
    private void animateViews() {
        // Whole screen fades in
        binding.getRoot().setAlpha(0f);
        binding.getRoot()
                .animate()
                .alpha(1f)
                .setDuration(400)
                .start();

        // Email field slides up
        binding.etEmail.setTranslationY(60f);
        binding.etEmail.setAlpha(0f);
        binding.etEmail.animate()
                .translationY(0f)
                .alpha(1f)
                .setDuration(500)
                .setStartDelay(200)
                .start();

        // Password field slides up
        binding.etPassword.setTranslationY(60f);
        binding.etPassword.setAlpha(0f);
        binding.etPassword.animate()
                .translationY(0f)
                .alpha(1f)
                .setDuration(500)
                .setStartDelay(300)
                .start();

        // Login button slides up
        binding.btnLogin.setTranslationY(60f);
        binding.btnLogin.setAlpha(0f);
        binding.btnLogin.animate()
                .translationY(0f)
                .alpha(1f)
                .setDuration(500)
                .setStartDelay(400)
                .start();

        // Register text fades in
        binding.tvRegister.setAlpha(0f);
        binding.tvRegister.animate()
                .alpha(1f)
                .setDuration(500)
                .setStartDelay(500)
                .start();
    }

    // ✅ Press scale animation
    private void addPressAnimation(View view) {
        view.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                v.animate()
                        .scaleX(0.95f)
                        .scaleY(0.95f)
                        .setDuration(100)
                        .start();
            } else if (event.getAction() == MotionEvent.ACTION_UP ||
                    event.getAction() == MotionEvent.ACTION_CANCEL) {
                v.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(100)
                        .start();
            }
            return false;
        });
    }

    // ✅ Shake animation for errors
    private void shakeView(View view) {
        view.animate()
                .translationX(-20f)
                .setDuration(60)
                .withEndAction(() ->
                        view.animate()
                                .translationX(20f)
                                .setDuration(60)
                                .withEndAction(() ->
                                        view.animate()
                                                .translationX(-15f)
                                                .setDuration(60)
                                                .withEndAction(() ->
                                                        view.animate()
                                                                .translationX(15f)
                                                                .setDuration(60)
                                                                .withEndAction(() ->
                                                                        view.animate()
                                                                                .translationX(0f)
                                                                                .setDuration(60)
                                                                                .start())
                                                                .start())
                                                .start())
                                .start())
                .start();
    }
}