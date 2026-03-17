package com.example.expensetracker;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

public abstract class SwipeToDeleteCallback
        extends ItemTouchHelper.SimpleCallback {

    private final Paint bgPaint;
    private final Paint txtPaint;

    public SwipeToDeleteCallback(Context context) {
        super(0, ItemTouchHelper.LEFT);

        bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bgPaint.setColor(Color.parseColor("#E53935"));
        bgPaint.setStyle(Paint.Style.FILL);

        txtPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        txtPaint.setColor(Color.WHITE);
        txtPaint.setTextSize(40f);
        txtPaint.setTextAlign(Paint.Align.CENTER);
        txtPaint.setFakeBoldText(true);
    }

    @Override
    public boolean onMove(@NonNull RecyclerView recyclerView,
                          @NonNull RecyclerView.ViewHolder viewHolder,
                          @NonNull RecyclerView.ViewHolder target) {
        return false;
    }

    @Override
    public void onChildDraw(@NonNull Canvas canvas,
                            @NonNull RecyclerView recyclerView,
                            @NonNull RecyclerView.ViewHolder viewHolder,
                            float dX, float dY,
                            int actionState,
                            boolean isCurrentlyActive) {

        View itemView = viewHolder.itemView;

        if (dX < 0) {
            // ✅ Red background
            RectF bg = new RectF(
                    itemView.getRight() + dX,
                    itemView.getTop() + 4f,
                    itemView.getRight(),
                    itemView.getBottom() - 4f
            );
            canvas.drawRoundRect(bg, 12f, 12f, bgPaint);

            // ✅ DELETE text centered in red area
            float centerX = itemView.getRight() - 80f;
            float centerY = itemView.getTop() +
                    (itemView.getHeight() / 2f) + 14f;
            canvas.drawText("DELETE", centerX, centerY, txtPaint);
        }

        super.onChildDraw(canvas, recyclerView, viewHolder,
                dX, dY, actionState, isCurrentlyActive);
    }

    @Override
    public float getSwipeThreshold(@NonNull RecyclerView.ViewHolder viewHolder) {
        return 0.3f; // ✅ Only need to swipe 30% to trigger
    }
}