package com.example.voltiva;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_details);

        databaseHelper = new BillDatabaseHelper(this);

        // Get bill ID from History page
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

        // Load bill details
        loadBillDetails();

        // Edit button
        buttonEditBill.setOnClickListener(v -> {

            Intent intent = new Intent(
                    BillDetailsActivity.this,
                    EditBillActivity.class
            );

            intent.putExtra("bill_id", billId);

            startActivity(intent);
        });

        // Delete button
        buttonDeleteBill.setOnClickListener(
                v -> confirmDeleteBill()
        );

        // Back to History
        buttonBackDetails.setOnClickListener(v -> finish());
    }

    private void loadBillDetails() {

        if (billId == -1) {
            Toast.makeText(
                    this,
                    "Bill record not found.",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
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
                        String.format(
                                Locale.US,
                                "RM %.2f",
                                totalCharges
                        )
                );

                detailRebate.setText(rebate + "%");

                detailFinalCost.setText(
                        String.format(
                                Locale.US,
                                "RM %.2f",
                                finalCost
                        )
                );

            } else {

                Toast.makeText(
                        this,
                        "Bill record not found.",
                        Toast.LENGTH_SHORT
                ).show();

                finish();
            }

            cursor.close();
        }
    }



    private void confirmDeleteBill() {

        android.app.Dialog dialog =
                new android.app.Dialog(this);

        // Dialog card background
        android.widget.LinearLayout card =
                new android.widget.LinearLayout(this);

        card.setOrientation(
                android.widget.LinearLayout.VERTICAL
        );

        card.setPadding(28, 28, 28, 24);

        android.graphics.drawable.GradientDrawable cardBackground =
                new android.graphics.drawable.GradientDrawable();

        cardBackground.setColor(
                android.graphics.Color.parseColor("#17252B")
        );

        cardBackground.setCornerRadius(24);

        card.setBackground(cardBackground);

        // Dialog title
        TextView title = new TextView(this);

        title.setText("Delete Bill?");
        title.setTextSize(22);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setTextColor(
                android.graphics.Color.parseColor("#A8E5E8")
        );

        card.addView(title);

        // Dialog message
        TextView message = new TextView(this);

        message.setText(
                "Are you sure you want to delete this bill?\n\n" +
                        "This action cannot be undone."
        );

        message.setTextSize(15);
        message.setTextColor(
                android.graphics.Color.parseColor("#EAF4F3")
        );

        android.widget.LinearLayout.LayoutParams messageParams =
                new android.widget.LinearLayout.LayoutParams(
                        android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                        android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
                );

        messageParams.topMargin = 16;
        messageParams.bottomMargin = 24;

        card.addView(message, messageParams);


        // Buttons layout
        android.widget.LinearLayout buttonLayout =
                new android.widget.LinearLayout(this);

        buttonLayout.setOrientation(
                android.widget.LinearLayout.HORIZONTAL
        );

        buttonLayout.setGravity(
                android.view.Gravity.END
        );

        // Convert dp to pixels
        float density =
                getResources().getDisplayMetrics().density;

        int buttonWidth = (int) (100 * density);
        int buttonHeight = (int) (48 * density);
        int buttonGap = (int) (12 * density);

        // CANCEL button
        TextView cancelButton = new TextView(this);

        cancelButton.setText("CANCEL");
        cancelButton.setTextSize(14);
        cancelButton.setTypeface(
                null,
                android.graphics.Typeface.BOLD
        );

        cancelButton.setTextColor(
                android.graphics.Color.parseColor("#A8E5E8")
        );

        cancelButton.setGravity(
                android.view.Gravity.CENTER
        );

        android.graphics.drawable.GradientDrawable cancelBackground =
                new android.graphics.drawable.GradientDrawable();

        cancelBackground.setColor(
                android.graphics.Color.parseColor("#263A40")
        );

        cancelBackground.setCornerRadius(12 * density);

        cancelButton.setBackground(cancelBackground);

        // DELETE button
        TextView deleteButton = new TextView(this);

        deleteButton.setText("DELETE");
        deleteButton.setTextSize(14);
        deleteButton.setTypeface(
                null,
                android.graphics.Typeface.BOLD
        );

        deleteButton.setTextColor(
                android.graphics.Color.WHITE
        );

        deleteButton.setGravity(
                android.view.Gravity.CENTER
        );

        android.graphics.drawable.GradientDrawable deleteBackground =
                new android.graphics.drawable.GradientDrawable();

        deleteBackground.setColor(
                android.graphics.Color.parseColor("#F06A86")
        );

        deleteBackground.setCornerRadius(12 * density);

        deleteButton.setBackground(deleteBackground);

        // Button dimensions
        android.widget.LinearLayout.LayoutParams cancelParams =
                new android.widget.LinearLayout.LayoutParams(
                        buttonWidth,
                        buttonHeight
                );

        cancelParams.rightMargin = buttonGap;

        android.widget.LinearLayout.LayoutParams deleteParams =
                new android.widget.LinearLayout.LayoutParams(
                        buttonWidth,
                        buttonHeight
                );

        buttonLayout.addView(cancelButton, cancelParams);
        buttonLayout.addView(deleteButton, deleteParams);

        card.addView(buttonLayout);
        dialog.setContentView(card);

        // Cancel action
        cancelButton.setOnClickListener(v ->
                dialog.dismiss()
        );

        // Delete action
        deleteButton.setOnClickListener(v -> {

            boolean deleted =
                    databaseHelper.deleteBill(billId);

            if (deleted) {

                Toast.makeText(
                        this,
                        "Bill deleted successfully.",
                        Toast.LENGTH_SHORT
                ).show();

                dialog.dismiss();
                finish();

            } else {

                Toast.makeText(
                        this,
                        "Unable to delete bill.",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        // Show dialog
        dialog.show();

        // Set dialog width
        if (dialog.getWindow() != null) {

            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.88),
                    android.view.WindowManager.LayoutParams.WRAP_CONTENT
            );
        }
    }


}
