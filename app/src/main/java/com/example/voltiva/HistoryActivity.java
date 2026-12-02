package com.example.voltiva;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CursorAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private ListView listViewBills;
    private Button buttonBack;

    private BillDatabaseHelper databaseHelper;
    private BillHistoryAdapter historyAdapter;
    private ToneGenerator toneGenerator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        // Initialize database
        databaseHelper = new BillDatabaseHelper(this);

        // Initialize sound
        toneGenerator = new ToneGenerator(
                AudioManager.STREAM_NOTIFICATION,
                80
        );

        // Connect views
        listViewBills = findViewById(R.id.listViewBills);
        buttonBack = findViewById(R.id.buttonBack);

        // Load saved bills
        Cursor billCursor = databaseHelper.getAllBills();

        historyAdapter = new BillHistoryAdapter(billCursor);
        listViewBills.setAdapter(historyAdapter);

        // Show message if History is empty
        if (billCursor == null || billCursor.getCount() == 0) {
            showAppMessage(
                    "No saved bills yet.",
                    false
            );
        }

        // Back to Calculator
        buttonBack.setOnClickListener(v -> finish());

        // Open selected bill details
        listViewBills.setOnItemClickListener(
                (parent, view, position, id) -> {

                    Cursor selectedCursor =
                            (Cursor) historyAdapter.getItem(position);

                    if (selectedCursor != null) {

                        int billId = selectedCursor.getInt(
                                selectedCursor.getColumnIndexOrThrow("_id")
                        );

                        Intent intent = new Intent(
                                HistoryActivity.this,
                                BillDetailsActivity.class
                        );

                        intent.putExtra("bill_id", billId);

                        startActivity(intent);
                    }
                }
        );
    }

    // Show custom Toast with VOLTIVA logo and sound
    private void showAppMessage(
            String message,
            boolean success) {

        // Play notification sound
        if (toneGenerator != null) {

            if (success) {
                toneGenerator.startTone(
                        ToneGenerator.TONE_PROP_ACK,
                        180
                );
            } else {
                toneGenerator.startTone(
                        ToneGenerator.TONE_PROP_NACK,
                        180
                );
            }
        }

        // Create custom Toast layout
        LinearLayout toastLayout = new LinearLayout(this);
        toastLayout.setOrientation(LinearLayout.HORIZONTAL);
        toastLayout.setGravity(Gravity.CENTER_VERTICAL);

        toastLayout.setPadding(
                16,
                12,
                20,
                12
        );

        // Set custom background
        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.parseColor("#17252B"));
        background.setCornerRadius(12);

        toastLayout.setBackground(background);

        // Add VOLTIVA logo
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.ic_voltiva_logo);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);

        LinearLayout.LayoutParams logoParams =
                new LinearLayout.LayoutParams(
                        40,
                        40
                );

        logoParams.setMargins(
                0,
                0,
                12,
                0
        );

        toastLayout.addView(
                logo,
                logoParams
        );

        // Add message text
        TextView messageText = new TextView(this);
        messageText.setText(message);
        messageText.setTextColor(
                Color.parseColor("#EAF4F3")
        );
        messageText.setTextSize(14);
        messageText.setMaxLines(3);

        toastLayout.addView(
                messageText,
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                )
        );

        // Display Toast at the bottom
        Toast toast = Toast.makeText(
                getApplicationContext(),
                message,
                Toast.LENGTH_LONG
        );

        toast.setView(toastLayout);

        toast.setGravity(
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL,
                0,
                100
        );

        toast.show();
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Refresh History after returning from Details
        if (databaseHelper != null && historyAdapter != null) {

            Cursor newCursor = databaseHelper.getAllBills();

            historyAdapter.changeCursor(newCursor);
        }
    }

    @Override
    protected void onDestroy() {

        // Close Cursor
        if (historyAdapter != null) {
            historyAdapter.changeCursor(null);
        }

        // Release sound resource
        if (toneGenerator != null) {
            toneGenerator.release();
            toneGenerator = null;
        }

        super.onDestroy();
    }

    private class BillHistoryAdapter extends CursorAdapter {

        public BillHistoryAdapter(Cursor cursor) {
            super(HistoryActivity.this, cursor, 0);
        }

        @Override
        public View newView(
                Context context,
                Cursor cursor,
                ViewGroup parent) {

            return LayoutInflater.from(context).inflate(
                    R.layout.item_bill_history,
                    parent,
                    false
            );
        }

        @Override
        public void bindView(
                View view,
                Context context,
                Cursor cursor) {

            TextView textMonth =
                    view.findViewById(R.id.textMonth);

            TextView textHistoryCost =
                    view.findViewById(R.id.textHistoryCost);

            String month = cursor.getString(
                    cursor.getColumnIndexOrThrow("month")
            );

            double finalCost = cursor.getDouble(
                    cursor.getColumnIndexOrThrow("final_cost")
            );

            textMonth.setText(month);

            textHistoryCost.setText(
                    String.format(
                            Locale.US,
                            "RM %.2f",
                            finalCost
                    )
            );
        }
    }
}


