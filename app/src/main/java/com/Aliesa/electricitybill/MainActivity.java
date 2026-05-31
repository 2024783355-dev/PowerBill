package com.Aliesa.electricitybill;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import android.content.Intent;

/**
 * MainActivity - Main screen of the Electricity Bill Calculator
 * Handles user input, calculation, and navigation to other activities
 */
public class MainActivity extends AppCompatActivity {

    // UI Components - Input fields and buttons
    private Spinner spinnerMonth;           // Month selection dropdown
    private EditText editUnits, editRebate; // Input fields for units and rebate
    private Button btnCalculate, btnSave, btnViewRecords, btnAbout;  // Buttons
    private CardView cardResults;           // Results card (initially hidden)

    // Result display TextViews
    private TextView txtResultTotalCharges, txtResultRebateAmount, txtResultFinalCost;

    // Variables for calculation
    private String selectedMonth;    // Currently selected month
    private int unitsUsed;           // Electricity usage in kWh
    private double rebatePercent;    // Rebate percentage (0-5)
    private double totalCharges;     // Calculated total charges
    private double finalCost;        // Final cost after rebate
    private double rebateAmount;     // Rebate amount deducted
    private AppDatabase database;    // Room database instance

    // Array of months for the spinner
    private String[] months = {"January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Customize action bar title and styling
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("⚡ PowerBill");
            getSupportActionBar().setElevation(0);
        }

        // Initialize database instance
        database = AppDatabase.getInstance(this);

        // Initialize all UI components
        initViews();

        // Setup month spinner with adapter and listener
        setupSpinner();

        // Setup button click listeners
        setupCalculateButton();
        setupSaveButton();
        setupViewRecordsButton();
        setupAboutButton();
    }

    /**
     * Initialize all UI component references
     */
    private void initViews() {
        spinnerMonth = findViewById(R.id.spinnerMonth);
        editUnits = findViewById(R.id.editUnits);
        editRebate = findViewById(R.id.editRebate);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);
        btnViewRecords = findViewById(R.id.btnViewRecords);
        btnAbout = findViewById(R.id.btnAbout);

        cardResults = findViewById(R.id.cardResults);
        txtResultTotalCharges = findViewById(R.id.txtResultTotalCharges);
        txtResultRebateAmount = findViewById(R.id.txtResultRebateAmount);
        txtResultFinalCost = findViewById(R.id.txtResultFinalCost);
    }

    /**
     * Setup month spinner with array adapter and selection listener
     */
    private void setupSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, months);
        spinnerMonth.setAdapter(adapter);

        spinnerMonth.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedMonth = months[position];
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedMonth = months[0];
            }
        });
    }

    /**
     * Setup Calculate button click listener
     */
    private void setupCalculateButton() {
        btnCalculate.setOnClickListener(v -> performCalculation());
    }

    /**
     * Perform bill calculation based on user inputs
     * Validates inputs, calculates charges, and displays results
     */
    private void performCalculation() {
        String unitsStr = editUnits.getText().toString().trim();
        String rebateStr = editRebate.getText().toString().trim();

        // Validate units input
        if (unitsStr.isEmpty()) {
            editUnits.setError("Please enter units used");
            editUnits.requestFocus();
            return;
        }

        unitsUsed = Integer.parseInt(unitsStr);

        if (unitsUsed < 1 || unitsUsed > 1000) {
            editUnits.setError("Units must be between 1 and 1000 kWh");
            editUnits.requestFocus();
            return;
        }

        // Validate rebate input
        if (rebateStr.isEmpty()) {
            editRebate.setError("Please enter rebate (0% - 5%)");
            editRebate.requestFocus();
            return;
        }

        rebatePercent = Double.parseDouble(rebateStr);

        if (rebatePercent < 0 || rebatePercent > 5) {
            editRebate.setError("Rebate must be between 0% and 5%");
            editRebate.requestFocus();
            return;
        }

        // Calculate charges using ElectricityCalculator class
        totalCharges = ElectricityCalculator.calculateTotalCharges(unitsUsed);
        finalCost = ElectricityCalculator.calculateFinalCost(totalCharges, rebatePercent);
        rebateAmount = totalCharges * (rebatePercent / 100);

        // Show results card and update values
        cardResults.setVisibility(View.VISIBLE);
        txtResultTotalCharges.setText(String.format("RM %.2f", totalCharges));
        txtResultRebateAmount.setText(String.format("RM %.2f", rebateAmount));
        txtResultFinalCost.setText(String.format("RM %.2f", finalCost));
    }

    /**
     * Save the calculated bill record to database
     */
    private void saveRecordToDatabase() {
        if (selectedMonth == null || selectedMonth.isEmpty()) {
            Toast.makeText(this, "Please select a month", Toast.LENGTH_SHORT).show();
            return;
        }

        if (totalCharges == 0) {
            Toast.makeText(this, "Please calculate first", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create new ElectricityBill object
        ElectricityBill bill = new ElectricityBill(selectedMonth, unitsUsed,
                totalCharges, rebatePercent, finalCost);

        // Insert into database (Room operations must be on background thread)
        new Thread(() -> {
            database.electricityBillDao().insert(bill);
            runOnUiThread(() -> {
                Toast.makeText(MainActivity.this, "✅ Bill saved successfully!", Toast.LENGTH_SHORT).show();
                resetForm();           // Clear input fields
                cardResults.setVisibility(View.GONE);  // Hide results
            });
        }).start();
    }

    /**
     * Reset all input fields and calculation variables
     */
    private void resetForm() {
        editUnits.setText("");
        editRebate.setText("");
        unitsUsed = 0;
        rebatePercent = 0;
        totalCharges = 0;
        finalCost = 0;
        spinnerMonth.setSelection(0);
        selectedMonth = months[0];
        editUnits.setError(null);
        editRebate.setError(null);
    }

    /**
     * Setup Save button click listener (quick save from main screen)
     */
    private void setupSaveButton() {
        btnSave.setOnClickListener(v -> {
            String unitsStr = editUnits.getText().toString().trim();
            String rebateStr = editRebate.getText().toString().trim();

            if (unitsStr.isEmpty() || rebateStr.isEmpty()) {
                Toast.makeText(this, "Please calculate first before saving", Toast.LENGTH_SHORT).show();
                return;
            }

            unitsUsed = Integer.parseInt(unitsStr);
            rebatePercent = Double.parseDouble(rebateStr);

            if (unitsUsed >= 1 && unitsUsed <= 1000 && rebatePercent >= 0 && rebatePercent <= 5) {
                totalCharges = ElectricityCalculator.calculateTotalCharges(unitsUsed);
                finalCost = ElectricityCalculator.calculateFinalCost(totalCharges, rebatePercent);
                saveRecordToDatabase();
            } else {
                Toast.makeText(this, "Please calculate first", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Setup View Records button - navigates to ViewRecordsActivity
     */
    private void setupViewRecordsButton() {
        btnViewRecords.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ViewRecordsActivity.class);
            startActivity(intent);
        });
    }

    /**
     * Setup About button - navigates to AboutActivity
     */
    private void setupAboutButton() {
        btnAbout.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AboutActivity.class);
            startActivity(intent);
        });
    }
}