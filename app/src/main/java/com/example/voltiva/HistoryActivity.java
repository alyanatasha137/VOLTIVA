
package com.example.voltiva;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CursorAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private ListView listViewBills;
    private Button buttonBack;

    private BillDatabaseHelper databaseHelper;
    private BillHistoryAdapter historyAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        databaseHelper = new BillDatabaseHelper(this);

        listViewBills = findViewById(R.id.listViewBills);
        buttonBack = findViewById(R.id.buttonBack);

        // Load saved bills
        Cursor billCursor = databaseHelper.getAllBills();

        historyAdapter = new BillHistoryAdapter(billCursor);
        listViewBills.setAdapter(historyAdapter);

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

        if (historyAdapter != null) {
            historyAdapter.changeCursor(null);
        }

        super.onDestroy();
    }

    private class BillHistoryAdapter extends CursorAdapter {

        public BillHistoryAdapter(Cursor cursor) {
            super(HistoryActivity.this, cursor, 0);
        }

        @Override
        public View newView(
                android.content.Context context,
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
                android.content.Context context,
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

