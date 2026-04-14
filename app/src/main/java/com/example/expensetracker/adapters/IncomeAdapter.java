package com.example.expensetracker.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.expensetracker.R;
import com.example.expensetracker.models.Income;
import java.util.ArrayList;
import java.util.List;

public class IncomeAdapter extends
        RecyclerView.Adapter<IncomeAdapter.ViewHolder> {

    private List<Income> list;

    public IncomeAdapter(List<Income> list) {
        this.list = list != null ? list : new ArrayList<>();
    }

    // ✅ This is the missing method
    public void updateData(List<Income> newList) {
        this.list.clear();
        if (newList != null) {
            this.list.addAll(newList);
        }
        notifyDataSetChanged();
    }

    // ✅ Get item safely
    public Income getItem(int position) {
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
                .inflate(R.layout.item_income, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder, int position) {
        Income i = list.get(position);
        holder.tvSource.setText(
                i.getSource() != null ? i.getSource() : "");
        holder.tvDate.setText(
                i.getDate() != null ? i.getDate().toString() : "");
        holder.tvAmount.setText("₹" + i.getAmount());
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvSource, tvDate, tvAmount;

        public ViewHolder(View v) {
            super(v);
            tvSource = v.findViewById(R.id.tvSource);
            tvDate = v.findViewById(R.id.tvDate);
            tvAmount = v.findViewById(R.id.tvAmount);
        }
    }
<<<<<<< HEAD
}
=======
}
>>>>>>> 49d51c50316b1dd7a737895592367413496df059
