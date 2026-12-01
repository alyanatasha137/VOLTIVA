package com.example.voltiva;

import android.content.Intent;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText editUnits;
    private SeekBar seekBarRebate;
    private TextView textRebate;

    // Bill Result views
    private TextView textTotalCharges;
    private TextView textFinalCost;
    private TextView textResultMonthUsage;
    private TextView textRebateAmount;

    private TextView textBlock1;
    private TextView textBlock2;
    private TextView textBlock3;
    private TextView textBlock4;

    // Buttons
    private Button buttonCalculate;
    private Button buttonReset;
    private Button buttonHistory;

    // Database and sound
    private BillDatabaseHelper databaseHelper;
    private ToneGenerator toneGenerator;

    private int rebatePercentage = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // About button
        Button buttonAbout = findViewById(R.id.buttonAbout);

        buttonAbout.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    AboutActivity.class
            );
            startActivity(intent);
        });

        // Initialize database
        databaseHelper = new BillDatabaseHelper(this);

        // Initialize sound
        toneGenerator = new ToneGenerator(
                AudioManager.STREAM_NOTIFICATION,
                80
        );

        // Connect input views
        spinnerMonth = findViewById(R.id.spinnerMonth);
        editUnits = findViewById(R.id.editUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        textRebate = findViewById(R.id.textRebate);

        // Connect result views
        textTotalCharges = findViewById(R.id.textTotalCharges);
        textFinalCost = findViewById(R.id.textFinalCost);

        textResultMonthUsage =
                findViewById(R.id.textResultMonthUsage);

        textRebateAmount =
                findViewById(R.id.textRebateAmount);

        textBlock1 = findViewById(R.id.textBlock1);
        textBlock2 = findViewById(R.id.textBlock2);
        textBlock3 = findViewById(R.id.textBlock3);
        textBlock4 = findViewById(R.id.textBlock4);

        // Connect buttons
        buttonCalculate = findViewById(R.id.buttonCalculate);
        buttonReset = findViewById(R.id.buttonReset);
        buttonHistory = findViewById(R.id.buttonHistory);

        // Set up month Spinner
        String[] months = {
                "Select a month",
                "January", "February", "March",
                "April", "May", "June",
                "July", "August", "September",
                "October", "November", "December"
        };

        ArrayAdapter<String> monthAdapter =
                new ArrayAdapter<>(
                        this,
                        R.layout.spinner_month_item,
                        months
                );

        monthAdapter.setDropDownViewResource(
                R.layout.spinner_month_dropdown_item
        );

        spinnerMonth.setAdapter(monthAdapter);
        spinnerMonth.setSelection(0);

        // Set Spinner dropdown background
        spinnerMonth.setPopupBackgroundResource(
                android.R.color.white
        );

        // Set up rebate SeekBar
        seekBarRebate.setMax(5);
        seekBarRebate.setProgress(0);
        textRebate.setText("0%");

        seekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        rebatePercentage = progress;
                        textRebate.setText(progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(
                            SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(
                            SeekBar seekBar) {
                    }
                }
        );

        // Calculate and Save button
        buttonCalculate.setOnClickListener(
                v -> calculateAndSaveBill()
        );

        // Reset button
        buttonReset.setOnClickListener(
                v -> resetCalculator()
        );

        // Bill History button
        buttonHistory.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    HistoryActivity.class
            );
            startActivity(intent);
        });
    }

    private void calculateAndSaveBill() {

        // Validate month selection
        if (spinnerMonth.getSelectedItemPosition() == 0) {

            Toast.makeText(
                    this,
                    "Please select a month.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Get electricity usage input
        String unitsText =
                editUnits.getText().toString().trim();

        // Validate empty input
        if (unitsText.isEmpty()) {

            editUnits.setError(
                    "Please enter electricity usage"
            );

            editUnits.requestFocus();
            return;
        }

        int units;

        // Convert input to integer
        try {
            units = Integer.parseInt(unitsText);

        } catch (NumberFormatException e) {

            editUnits.setError(
                    "Please enter a valid number"
            );

            editUnits.requestFocus();
            return;
        }

        // Validate electricity usage range
        if (units < 1 || units > 1000) {

            editUnits.setError(
                    "Units must be between 1 and 1000 kWh"
            );

            editUnits.requestFocus();
            return;
        }

        // Get selected month
        String month =
                spinnerMonth.getSelectedItem().toString();

        // Calculate total charges
        double totalCharges =
                calculateTotalCharges(units);

        // Round total charges to 2 decimal places
        totalCharges =
                Math.round(totalCharges * 100.0) / 100.0;

        // Calculate rebate amount
        double rebateAmount =
                totalCharges * rebatePercentage / 100.0;

        // Round rebate amount
        rebateAmount =
                Math.round(rebateAmount * 100.0) / 100.0;

        // Calculate final cost
        double finalCost =
                totalCharges - rebateAmount;

        // Round final cost
        finalCost =
                Math.round(finalCost * 100.0) / 100.0;

        // Display month and usage
        textResultMonthUsage.setText(
                month + " · " + units + " kWh"
        );

        // Display total charges
        textTotalCharges.setText(
                String.format(
                        Locale.US,
                        "RM %.2f",
                        totalCharges
                )
        );

        // Display rebate amount
        textRebateAmount.setText(
                String.format(
                        Locale.US,
                        "Rebate (%d%%) : RM %.2f",
                        rebatePercentage,
                        rebateAmount
                )
        );

        // Display final cost
        textFinalCost.setText(
                String.format(
                        Locale.US,
                        "RM %.2f",
                        finalCost
                )
        );

        // Display charges breakdown
        displayChargesBreakdown(units);

        // Save bill into SQLite database
        boolean saved = databaseHelper.insertBill(
                month,
                units,
                totalCharges,
                rebatePercentage,
                finalCost
        );

        if (saved) {

            Toast.makeText(
                    this,
                    "Bill calculated and saved successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            // Play sound after successful save
            if (toneGenerator != null) {
                toneGenerator.startTone(
                        ToneGenerator.TONE_PROP_ACK,
                        180
                );
            }

        } else {

            Toast.makeText(
                    this,
                    "A bill for this month already exists. "
                            + "Please use the existing record.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void displayChargesBreakdown(int units) {

        // Block 1: First 200 kWh
        int block1Units = Math.min(units, 200);
        double block1Charges = block1Units * 0.218;

        textBlock1.setText(
                String.format(
                        Locale.US,
                        "Block 1: %d kWh × RM0.218 = RM%.2f",
                        block1Units,
                        block1Charges
                )
        );

        // Block 2: Next 100 kWh
        int block2Units = Math.min(
                Math.max(units - 200, 0),
                100
        );

        double block2Charges = block2Units * 0.334;

        textBlock2.setText(
                String.format(
                        Locale.US,
                        "Block 2: %d kWh × RM0.334 = RM%.2f",
                        block2Units,
                        block2Charges
                )
        );

        // Block 3: Next 300 kWh
        int block3Units = Math.min(
                Math.max(units - 300, 0),
                300
        );

        double block3Charges = block3Units * 0.516;

        textBlock3.setText(
                String.format(
                        Locale.US,
                        "Block 3: %d kWh × RM0.516 = RM%.2f",
                        block3Units,
                        block3Charges
                )
        );

        // Block 4: Remaining units after 600 kWh
        int block4Units = Math.max(units - 600, 0);
        double block4Charges = block4Units * 0.546;

        textBlock4.setText(
                String.format(
                        Locale.US,
                        "Block 4: %d kWh × RM0.546 = RM%.2f",
                        block4Units,
                        block4Charges
                )
        );
    }

    private double calculateTotalCharges(int units) {

        double total = 0.0;

        // First 200 kWh: RM 0.218 per kWh
        int firstBlock = Math.min(units, 200);
        total += firstBlock * 0.218;

        // Next 100 kWh: RM 0.334 per kWh
        if (units > 200) {

            int secondBlock = Math.min(
                    units - 200,
                    100
            );

            total += secondBlock * 0.334;
        }

        // Next 300 kWh: RM 0.516 per kWh
        if (units > 300) {

            int thirdBlock = Math.min(
                    units - 300,
                    300
            );

            total += thirdBlock * 0.516;
        }

        // Next 300 kWh: RM 0.546 per kWh
        if (units > 600) {

            int fourthBlock = units - 600;
            total += fourthBlock * 0.546;
        }

        return total;
    }

    private void resetCalculator() {

        // Reset month
        spinnerMonth.setSelection(0);

        // Reset electricity usage
        editUnits.setText("");
        editUnits.setError(null);

        // Reset rebate
        seekBarRebate.setProgress(0);
        rebatePercentage = 0;
        textRebate.setText("0%");

        // Reset result card
        textResultMonthUsage.setText(
                "Select a month · 0 kWh"
        );

        textTotalCharges.setText("RM 0.00");

        textRebateAmount.setText(
                "Rebate (0%) : RM 0.00"
        );

        textFinalCost.setText("RM 0.00");

        // Reset charges breakdown
        textBlock1.setText(
                "Block 1: 0 kWh × RM0.218 = RM0.00"
        );

        textBlock2.setText(
                "Block 2: 0 kWh × RM0.334 = RM0.00"
        );

        textBlock3.setText(
                "Block 3: 0 kWh × RM0.516 = RM0.00"
        );

        textBlock4.setText(
                "Block 4: 0 kWh × RM0.546 = RM0.00"
        );

        Toast.makeText(
                this,
                "Calculator has been reset.",
                Toast.LENGTH_SHORT
        ).show();
    }

    @Override
    protected void onDestroy() {

        // Release sound resource
        if (toneGenerator != null) {
            toneGenerator.release();
            toneGenerator = null;
        }

        super.onDestroy();
    }
}
