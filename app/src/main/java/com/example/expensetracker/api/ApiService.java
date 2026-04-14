package com.example.expensetracker.api;

import com.example.expensetracker.models.Expense;
import com.example.expensetracker.models.Income;
import com.example.expensetracker.models.User;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {

    // Auth
    @POST("auth/register")
    Call<User> register(@Body User user);

    @POST("auth/login")
    Call<User> login(@Body User user);

    // Expenses
    @POST("users/{userId}/expenses")
    Call<Expense> addExpense(@Path("userId") long userId,
                             @Body Expense expense);

    @GET("users/{userId}/expenses")
    Call<List<Expense>> getExpenses(@Path("userId") long userId);

    @DELETE("users/{userId}/expenses/{id}")
    Call<Void> deleteExpense(@Path("userId") long userId,
                             @Path("id") long id);

    // ✅ Changed to Double
    @GET("users/{userId}/expenses/total")
    Call<Double> getTotalExpenses(@Path("userId") long userId);

    // Income
    @POST("users/{userId}/income")
    Call<Income> addIncome(@Path("userId") long userId,
                           @Body Income income);

    @GET("users/{userId}/income")
    Call<List<Income>> getIncome(@Path("userId") long userId);

    @DELETE("users/{userId}/income/{id}")
    Call<Void> deleteIncome(@Path("userId") long userId,
                            @Path("id") long id);

    // ✅ Changed to Double
    @GET("users/{userId}/income/total")
    Call<Double> getTotalIncome(@Path("userId") long userId);
}
<<<<<<< HEAD
=======

>>>>>>> 49d51c50316b1dd7a737895592367413496df059
