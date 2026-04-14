package com.example.expensetracker.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.expensetracker.R;
import com.example.expensetracker.models.Expense;
import java.util.ArrayList;
import java.util.List;

public class ExpenseAdapter extends
        RecyclerView.Adapter<ExpenseAdapter.ViewHolder> {

    private List<Expense> list;

    public ExpenseAdapter(List<Expense> list) {
        this.list = list != null ? list : new ArrayList<>();
    }

    // ✅ This is the missing method
    public void updateData(List<Expense> newList) {
        this.list.clear();
        if (newList != null) {
            this.list.addAll(newList);
        }
        notifyDataSetChanged();
    }

    // ✅ Get item safely
    public Expense getItem(int position) {
        if (position >= 0 && position < list.size()) {
            return list.get(position);
        }
        return null;
    }

    // ✅ Remove item safely
    public void removeItem(int position) {
        if (position >= 0 && position < list.size()) {
            list.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, list.size());
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_expense, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder, int position) {
        Expense e = list.get(position);
        holder.tvCategory.setText(
                e.getCategory() != null ? e.getCategory() : "");
        holder.tvDescription.setText(
                e.getDescription() != null ? e.getDescription() : "");
        holder.tvDate.setText(
                e.getDate() != null ? e.getDate().toString() : "");
        holder.tvAmount.setText("₹" + e.getAmount());
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategory, tvDescription, tvDate, tvAmount;

        public ViewHolder(View v) {
            super(v);
            tvCategory = v.findViewById(R.id.tvCategory);
            tvDescription = v.findViewById(R.id.tvDescription);
            tvDate = v.findViewById(R.id.tvDate);
            tvAmount = v.findViewById(R.id.tvAmount);
        }
    }
<<<<<<< HEAD
}
=======
}
>>>>>>> 49d51c50316b1dd7a737895592367413496df059
