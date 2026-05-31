package com.Aliesa.electricitybill;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class ViewRecordsActivity extends AppCompatActivity {

    private ListView listViewRecords;
    private TextView txtEmpty;
    private AppDatabase database;
    private List<ElectricityBill> billList;
    private ArrayAdapter<String> adapter;
    private ArrayList<String> displayList;

    // Months array
    private String[] months = {"January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_records);

        // Set title bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("📋 Bill History");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Initialize
        listViewRecords = findViewById(R.id.listViewRecords);
        txtEmpty = findViewById(R.id.txtEmpty);

        // Back button
        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        database = AppDatabase.getInstance(this);
        billList = new ArrayList<>();
        displayList = new ArrayList<>();

        // Load records
        loadRecords();

        // Set item click listener
        listViewRecords.setOnItemClickListener((parent, view, position, id) -> {
            ElectricityBill bill = billList.get(position);
            showDetailDialog(bill);
        });
    }

    private void loadRecords() {
        new Thread(() -> {
            billList = database.electricityBillDao().getAllBills();
            runOnUiThread(() -> {
                if (billList.isEmpty()) {
                    listViewRecords.setVisibility(android.view.View.GONE);
                    txtEmpty.setVisibility(android.view.View.VISIBLE);
                } else {
                    listViewRecords.setVisibility(android.view.View.VISIBLE);
                    txtEmpty.setVisibility(android.view.View.GONE);

                    displayList.clear();
                    for (ElectricityBill bill : billList) {
                        String display = bill.getMonth() + " | RM " + String.format("%.2f", bill.getFinalCost());
                        displayList.add(display);
                    }

                    adapter = new ArrayAdapter<>(ViewRecordsActivity.this,
                            android.R.layout.simple_list_item_1, displayList);
                    listViewRecords.setAdapter(adapter);
                }
            });
        }).start();
    }

    private void showDetailDialog(ElectricityBill bill) {
        android.view.View dialogView = getLayoutInflater().inflate(R.layout.dialog_bill_detail, null);

        TextView txtMonth = dialogView.findViewById(R.id.txtDetailMonth);
        TextView txtUnits = dialogView.findViewById(R.id.txtDetailUnits);
        TextView txtRebate = dialogView.findViewById(R.id.txtDetailRebate);
        TextView txtTotalCharges = dialogView.findViewById(R.id.txtDetailTotalCharges);
        TextView txtFinalCost = dialogView.findViewById(R.id.txtDetailFinalCost);

        ImageView btnBack = dialogView.findViewById(R.id.btnBack);
        Button btnEdit = dialogView.findViewById(R.id.btnEdit);
        Button btnDelete = dialogView.findViewById(R.id.btnDelete);
        Button btnClose = dialogView.findViewById(R.id.btnClose);

        txtMonth.setText(bill.getMonth());
        txtUnits.setText(bill.getUnitsUsed() + " kWh");
        txtRebate.setText(bill.getRebatePercent() + "%");
        txtTotalCharges.setText(String.format("RM %.2f", bill.getTotalCharges()));
        txtFinalCost.setText(String.format("RM %.2f", bill.getFinalCost()));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(false)
                .create();

        btnBack.setOnClickListener(v -> dialog.dismiss());
        btnClose.setOnClickListener(v -> dialog.dismiss());

        btnEdit.setOnClickListener(v -> {
            dialog.dismiss();
            showEditDialog(bill);
        });

        btnDelete.setOnClickListener(v -> {
            dialog.dismiss();
            confirmDelete(bill);
        });

        dialog.show();
    }

    private void showEditDialog(ElectricityBill bill) {
        // Create custom edit dialog
        android.view.View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_bill, null);

        Spinner spinnerMonth = dialogView.findViewById(R.id.editSpinnerMonth);
        EditText editUnits = dialogView.findViewById(R.id.editEditUnits);
        EditText editRebate = dialogView.findViewById(R.id.editEditRebate);
        Button btnUpdate = dialogView.findViewById(R.id.btnUpdate);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);

        // Set up month spinner
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, months);
        spinnerMonth.setAdapter(spinnerAdapter);

        // Find current month position and set selection
        int currentMonthPosition = 0;
        for (int i = 0; i < months.length; i++) {
            if (months[i].equals(bill.getMonth())) {
                currentMonthPosition = i;
                break;
            }
        }
        spinnerMonth.setSelection(currentMonthPosition);

        // Set current values
        editUnits.setText(String.valueOf(bill.getUnitsUsed()));
        editRebate.setText(String.valueOf(bill.getRebatePercent()));

        // Create and show dialog
        AlertDialog editDialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(false)
                .create();

        btnUpdate.setOnClickListener(v -> {
            String selectedMonth = spinnerMonth.getSelectedItem().toString();
            String unitsStr = editUnits.getText().toString().trim();
            String rebateStr = editRebate.getText().toString().trim();

            if (unitsStr.isEmpty()) {
                editUnits.setError("Please enter units used");
                editUnits.requestFocus();
                return;
            }

            if (rebateStr.isEmpty()) {
                editRebate.setError("Please enter rebate (0-5%)");
                editRebate.requestFocus();
                return;
            }

            int newUnits = Integer.parseInt(unitsStr);
            double newRebate = Double.parseDouble(rebateStr);

            if (newUnits < 1 || newUnits > 1000) {
                editUnits.setError("Units must be between 1 and 1000 kWh");
                editUnits.requestFocus();
                return;
            }

            if (newRebate < 0 || newRebate > 5) {
                editRebate.setError("Rebate must be between 0% and 5%");
                editRebate.requestFocus();
                return;
            }

            // Calculate new charges
            double newTotalCharges = ElectricityCalculator.calculateTotalCharges(newUnits);
            double newFinalCost = ElectricityCalculator.calculateFinalCost(newTotalCharges, newRebate);

            // Update bill object
            bill.setMonth(selectedMonth);
            bill.setUnitsUsed(newUnits);
            bill.setRebatePercent(newRebate);
            bill.setTotalCharges(newTotalCharges);
            bill.setFinalCost(newFinalCost);

            // Update in database
            new Thread(() -> {
                database.electricityBillDao().update(bill);
                runOnUiThread(() -> {
                    loadRecords(); // Refresh the list
                    editDialog.dismiss();
                    Toast.makeText(ViewRecordsActivity.this, "✅ Bill updated successfully!", Toast.LENGTH_SHORT).show();
                });
            }).start();
        });

        btnCancel.setOnClickListener(v -> editDialog.dismiss());

        editDialog.show();
    }

    private void confirmDelete(ElectricityBill bill) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage("Are you sure you want to delete the bill for " + bill.getMonth() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    new Thread(() -> {
                        database.electricityBillDao().delete(bill);
                        runOnUiThread(() -> {
                            loadRecords();
                            Toast.makeText(ViewRecordsActivity.this, "🗑️ Record deleted successfully", Toast.LENGTH_SHORT).show();
                        });
                    }).start();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}