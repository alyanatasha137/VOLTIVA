package com.example.voltiva;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class EditBillActivity extends AppCompatActivity {

    private Spinner editSpinnerMonth;
    private EditText editBillUnits;
    private SeekBar editSeekBarRebate;
    private TextView editTextRebate;

    private Button buttonUpdateBill;
    private Button buttonCancelEdit;

    private BillDatabaseHelper databaseHelper;

    private int billId;
    private int rebatePercentage = 0;

    private final String[] months = {
            "January", "February", "March",
            "April", "May", "June",
            "July", "August", "September",
            "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_bill);

        databaseHelper = new BillDatabaseHelper(this);

        // Get bill ID from Details page
        billId = getIntent().getIntExtra("bill_id", -1);

        // Connect XML views
        editSpinnerMonth = findViewById(R.id.editSpinnerMonth);
        editBillUnits = findViewById(R.id.editBillUnits);
        editSeekBarRebate = findViewById(R.id.editSeekBarRebate);
        editTextRebate = findViewById(R.id.editTextRebate);

        buttonUpdateBill = findViewById(R.id.buttonUpdateBill);
        buttonCancelEdit = findViewById(R.id.buttonCancelEdit);

        // Set up month Spinner
        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        monthAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        editSpinnerMonth.setAdapter(monthAdapter);

        // Set up rebate SeekBar
        editSeekBarRebate.setMax(5);

        editSeekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        rebatePercentage = progress;
                        editTextRebate.setText(progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );

        // Load original bill data into form
        loadBillForEditing();

        // Update bill
        buttonUpdateBill.setOnClickListener(
                v -> updateBill()
        );

        // Cancel editing
        buttonCancelEdit.setOnClickListener(
                v -> finish()
        );
    }

    private void loadBillForEditing() {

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

                int rebate = cursor.getInt(
                        cursor.getColumnIndexOrThrow("rebate")
                );

                // Select existing month
                for (int i = 0; i < months.length; i++) {

                    if (months[i].equals(month)) {
                        editSpinnerMonth.setSelection(i);
                        break;
                    }
                }

                // Fill existing units
                editBillUnits.setText(String.valueOf(units));

                // Fill existing rebate
                editSeekBarRebate.setProgress(rebate);
                rebatePercentage = rebate;
                editTextRebate.setText(rebate + "%");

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

    private void updateBill() {

        // Validate electricity usage
        String unitsText =
                editBillUnits.getText().toString().trim();

        if (unitsText.isEmpty()) {

            editBillUnits.setError(
                    "Please enter electricity usage"
            );

            editBillUnits.requestFocus();
            return;
        }

        int units;

        try {
            units = Integer.parseInt(unitsText);

        } catch (NumberFormatException e) {

            editBillUnits.setError(
                    "Please enter a valid number"
            );

            editBillUnits.requestFocus();
            return;
        }

        if (units < 1 || units > 1000) {

            editBillUnits.setError(
                    "Units must be between 1 and 1000 kWh"
            );

            editBillUnits.requestFocus();
            return;
        }

        // Get selected month
        String month =
                editSpinnerMonth.getSelectedItem().toString();

        // Calculate updated charges
        double totalCharges = calculateTotalCharges(units);

        double rebateAmount =
                totalCharges * rebatePercentage / 100.0;

        double finalCost =
                totalCharges - rebateAmount;

        // Round to 2 decimal places
        totalCharges =
                Math.round(totalCharges * 100.0) / 100.0;

        finalCost =
                Math.round(finalCost * 100.0) / 100.0;

        // Update existing database record
        boolean updated = databaseHelper.updateBill(
                billId,
                month,
                units,
                totalCharges,
                rebatePercentage,
                finalCost
        );

        if (updated) {

            Toast.makeText(
                    this,
                    "Bill updated successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

        } else {

            Toast.makeText(
                    this,
                    "Unable to update bill. " +
                            "This month may already have a bill.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private double calculateTotalCharges(int units) {

        double total = 0.0;

        // First 200 kWh
        int firstBlock = Math.min(units, 200);
        total += firstBlock * 0.218;

        // Next 100 kWh
        if (units > 200) {

            int secondBlock = Math.min(
                    units - 200,
                    100
            );

            total += secondBlock * 0.334;
        }

        // Next 300 kWh
        if (units > 300) {

            int thirdBlock = Math.min(
                    units - 300,
                    300
            );

            total += thirdBlock * 0.516;
        }

        // Next 300 kWh
        if (units > 600) {

            int fourthBlock = units - 600;
            total += fourthBlock * 0.546;
        }

        return total;
    }
}
