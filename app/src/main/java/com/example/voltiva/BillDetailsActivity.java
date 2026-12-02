package com.example.voltiva;

import android.app.Dialog;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class BillDetailsActivity extends AppCompatActivity {

    private TextView detailMonth;
    private TextView detailUnits;
    private TextView detailTotalCharges;
    private TextView detailRebate;
    private TextView detailFinalCost;

    private Button buttonEditBill;
    private Button buttonDeleteBill;
    private Button buttonBackDetails;

    private BillDatabaseHelper databaseHelper;

    private int billId;

    private ToneGenerator toneGenerator;

    private final int GRAPHITE = Color.rgb(23, 37, 43);
    private final int CYAN = Color.rgb(168, 229, 232);
    private final int PINK = Color.rgb(240, 106, 134);
    private final int ICE_WHITE = Color.rgb(234, 244, 243);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_details);

        databaseHelper = new BillDatabaseHelper(this);

        toneGenerator = new ToneGenerator(
                AudioManager.STREAM_NOTIFICATION,
                100
        );

        billId = getIntent().getIntExtra("bill_id", -1);

        // Connect XML views
        detailMonth = findViewById(R.id.detailMonth);
        detailUnits = findViewById(R.id.detailUnits);
        detailTotalCharges = findViewById(R.id.detailTotalCharges);
        detailRebate = findViewById(R.id.detailRebate);
        detailFinalCost = findViewById(R.id.detailFinalCost);

        buttonEditBill = findViewById(R.id.buttonEditBill);
        buttonDeleteBill = findViewById(R.id.buttonDeleteBill);
        buttonBackDetails = findViewById(R.id.buttonBackDetails);

        // Edit Bill button
        buttonEditBill.setOnClickListener(v -> {
            Intent intent = new Intent(
                    BillDetailsActivity.this,
                    EditBillActivity.class
            );

            intent.putExtra("bill_id", billId);
            startActivity(intent);
        });

        // Delete Bill button
        buttonDeleteBill.setOnClickListener(v -> {
            confirmDeleteBill();
        });

        // Back to History button
        buttonBackDetails.setOnClickListener(v -> {
            finish();
        });
    }

    // Refresh bill details whenever this page appears
    @Override
    protected void onResume() {
        super.onResume();
        loadBillDetails();
    }

    // Show custom Toast with VOLTIVA logo and sound
    private void showAppMessage(String message, boolean success) {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER_VERTICAL);

        // More spacious toast
        layout.setPadding(20, 16, 24, 16);
        layout.setMinimumHeight(64);

        // Brighter background
        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.parseColor("#294A54"));
        background.setCornerRadius(24);
        background.setStroke(1, Color.parseColor("#65D6E8"));

        layout.setBackground(background);

        // VOLTIVA logo
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.ic_voltiva_logo);

        LinearLayout.LayoutParams logoParams =
                new LinearLayout.LayoutParams(32, 32);

        logoParams.setMargins(0, 0, 12, 0);
        layout.addView(logo, logoParams);

        // Toast message
        TextView text = new TextView(this);
        text.setText(message);
        text.setTextColor(Color.WHITE);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        text.setTypeface(null, Typeface.BOLD);
        text.setGravity(Gravity.CENTER_VERTICAL);

        layout.addView(text);

        // Sound
        if (toneGenerator != null) {
            toneGenerator.startTone(
                    success
                            ? ToneGenerator.TONE_PROP_ACK
                            : ToneGenerator.TONE_PROP_NACK,
                    150
            );
        }

        // Display toast
        Toast toast = new Toast(getApplicationContext());
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setView(layout);
        toast.setGravity(
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL,
                0,
                120
        );
        toast.show();
    }

    // Load bill information from SQLite database
    private void loadBillDetails() {

        if (billId == -1) {

            showAppMessage(
                    "Bill information not found.",
                    false
            );

            new Handler(Looper.getMainLooper()).postDelayed(
                    this::finish,
                    1500
            );

            return;
        }

        Cursor cursor = databaseHelper.getBillById(billId);

        if (cursor != null) {

            if (cursor.moveToFirst()) {

                String month = cursor.getString(
                        cursor.getColumnIndexOrThrow("month")
                );

                int units = cursor.getInt(
                        cursor.getColumnIndexOrThrow("units")
                );

                double totalCharges = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("total_charges")
                );

                int rebate = cursor.getInt(
                        cursor.getColumnIndexOrThrow("rebate")
                );

                double finalCost = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("final_cost")
                );

                detailMonth.setText(month);

                detailUnits.setText(units + " kWh");

                detailTotalCharges.setText(
                        String.format("RM %.2f", totalCharges)
                );

                detailRebate.setText(rebate + "%");

                detailFinalCost.setText(
                        String.format("RM %.2f", finalCost)
                );

            } else {

                showAppMessage(
                        "Bill record not found.",
                        false
                );

                new Handler(Looper.getMainLooper()).postDelayed(
                        this::finish,
                        1500
                );
            }

            cursor.close();
        }
    }

    // Custom Delete Bill confirmation dialog
    private void confirmDeleteBill() {

        Dialog dialog = new Dialog(this);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(24, 24, 24, 24);

        GradientDrawable cardBackground = new GradientDrawable();
        cardBackground.setColor(GRAPHITE);
        cardBackground.setCornerRadius(20);

        card.setBackground(cardBackground);

        // Dialog title
        TextView title = new TextView(this);
        title.setText("Delete Bill?");
        title.setTextColor(CYAN);
        title.setTextSize(20);
        title.setTypeface(
                null,
                android.graphics.Typeface.BOLD
        );

        LinearLayout.LayoutParams titleParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        titleParams.bottomMargin = 16;
        card.addView(title, titleParams);

        // Dialog message
        TextView message = new TextView(this);
        message.setText(
                "Are you sure you want to delete this bill?\n\n" +
                        "This action cannot be undone."
        );

        message.setTextColor(ICE_WHITE);
        message.setTextSize(14);

        LinearLayout.LayoutParams messageParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        messageParams.bottomMargin = 24;
        card.addView(message, messageParams);

        // Buttons layout
        LinearLayout buttonLayout = new LinearLayout(this);
        buttonLayout.setOrientation(LinearLayout.HORIZONTAL);
        buttonLayout.setGravity(Gravity.END);

        // Cancel button
        Button buttonCancel = new Button(this);
        buttonCancel.setText("CANCEL");
        buttonCancel.setTextColor(CYAN);
        buttonCancel.setTextSize(12);

        GradientDrawable cancelBackground = new GradientDrawable();
        cancelBackground.setColor(Color.rgb(36, 57, 64));
        cancelBackground.setCornerRadius(12);

        buttonCancel.setBackground(cancelBackground);

        // Delete button
        Button buttonConfirmDelete = new Button(this);
        buttonConfirmDelete.setText("DELETE");
        buttonConfirmDelete.setTextColor(Color.WHITE);
        buttonConfirmDelete.setTextSize(12);

        GradientDrawable deleteBackground = new GradientDrawable();
        deleteBackground.setColor(PINK);
        deleteBackground.setCornerRadius(12);

        buttonConfirmDelete.setBackground(deleteBackground);

        LinearLayout.LayoutParams cancelParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        cancelParams.setMargins(0, 0, 12, 0);

        LinearLayout.LayoutParams deleteParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        buttonLayout.addView(buttonCancel, cancelParams);
        buttonLayout.addView(buttonConfirmDelete, deleteParams);

        card.addView(buttonLayout);

        // Set dialog content
        dialog.setContentView(card);

        Window window = dialog.getWindow();

        if (window != null) {

            window.setBackgroundDrawableResource(
                    android.R.color.transparent
            );

            window.setLayout(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT
            );

            WindowManager.LayoutParams params =
                    window.getAttributes();

            params.width = (int) (
                    getResources().getDisplayMetrics().widthPixels
                            * 0.85
            );

            params.dimAmount = 0.25f;
            window.setAttributes(params);

            window.addFlags(
                    WindowManager.LayoutParams.FLAG_DIM_BEHIND
            );
        }

        // Cancel dialog
        buttonCancel.setOnClickListener(v -> {
            dialog.dismiss();
        });

        // Confirm delete
        buttonConfirmDelete.setOnClickListener(v -> {

            databaseHelper.deleteBill(billId);

            dialog.dismiss();

            showAppMessage(
                    "Bill deleted successfully.",
                    true
            );

            // Wait for Toast before returning to History
            new Handler(Looper.getMainLooper()).postDelayed(
                    this::finish,
                    1500
            );
        });

        dialog.show();

        if (dialog.getWindow() != null) {

            dialog.getWindow().setBackgroundDrawableResource(
                    android.R.color.transparent
            );

            dialog.getWindow().setLayout(
                    (int) (
                            getResources().getDisplayMetrics().widthPixels
                                    * 0.85
                    ),
                    WindowManager.LayoutParams.WRAP_CONTENT
            );
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (toneGenerator != null) {
            toneGenerator.release();
            toneGenerator = null;
        }
    }
}



