package com.Aliesa.electricitybill;

import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    // UI Components
    private Spinner spinnerMonth;
    private EditText editUnits;
    private SeekBar seekBarRebate;
    private TextView txtRebateValue;
    private Button btnCalculate, btnSave, btnViewRecords, btnAbout;
    private CardView cardResults;

    // Result display TextViews
    private TextView txtResultTotalCharges, txtResultRebateAmount, txtResultFinalCost;

    // Variables for calculation
    private String selectedMonth;
    private int unitsUsed;
    private double rebatePercent;
    private double totalCharges;
    private double finalCost;
    private double rebateAmount;
    private AppDatabase database;

    // Months array
    private String[] months = {"January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Disable full-screen mode
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);

        // Customize action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("⚡ PowerBill");
            getSupportActionBar().setElevation(0);
        }

        // Initialize database
        database = AppDatabase.getInstance(this);

        // Initialize UI components
        initViews();

        // Setup month spinner
        setupSpinner();

        // Setup SeekBar (ONLY updates the percentage display, NO calculation)
        setupSeekBar();

        // Setup button click listeners
        setupCalculateButton();
        setupSaveButton();
        setupViewRecordsButton();
        setupAboutButton();
    }

    private void initViews() {
        spinnerMonth = findViewById(R.id.spinnerMonth);
        editUnits = findViewById(R.id.editUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        txtRebateValue = findViewById(R.id.txtRebateValue);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);
        btnViewRecords = findViewById(R.id.btnViewRecords);
        btnAbout = findViewById(R.id.btnAbout);

        cardResults = findViewById(R.id.cardResults);
        txtResultTotalCharges = findViewById(R.id.txtResultTotalCharges);
        txtResultRebateAmount = findViewById(R.id.txtResultRebateAmount);
        txtResultFinalCost = findViewById(R.id.txtResultFinalCost);
    }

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

    private void setupSeekBar() {
        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                rebatePercent = progress;
                txtRebateValue.setText(rebatePercent + "%");
                // DO NOT call performCalculation() here
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                // Nothing here
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                // DO NOT auto-calculate here - ONLY when user clicks CALCULATE button
            }
        });
    }

    private void setupCalculateButton() {
        btnCalculate.setOnClickListener(v -> performCalculation());
    }

    private void performCalculation() {
        String unitsStr = editUnits.getText().toString().trim();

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

        // Calculate charges
        totalCharges = ElectricityCalculator.calculateTotalCharges(unitsUsed);
        finalCost = ElectricityCalculator.calculateFinalCost(totalCharges, rebatePercent);
        rebateAmount = totalCharges * (rebatePercent / 100);

        // Show results card and update values
        cardResults.setVisibility(View.VISIBLE);
        txtResultTotalCharges.setText(String.format("RM %.2f", totalCharges));
        txtResultRebateAmount.setText(String.format("RM %.2f", rebateAmount));
        txtResultFinalCost.setText(String.format("RM %.2f", finalCost));
    }

    private void saveRecordToDatabase() {
        if (selectedMonth == null || selectedMonth.isEmpty()) {
            Toast.makeText(this, "Please select a month", Toast.LENGTH_SHORT).show();
            return;
        }

        if (totalCharges == 0) {
            Toast.makeText(this, "Please calculate first", Toast.LENGTH_SHORT).show();
            return;
        }

        ElectricityBill bill = new ElectricityBill(selectedMonth, unitsUsed,
                totalCharges, rebatePercent, finalCost);

        new Thread(() -> {
            database.electricityBillDao().insert(bill);
            runOnUiThread(() -> {
                Toast.makeText(MainActivity.this, "✅ Bill saved successfully!", Toast.LENGTH_SHORT).show();
                resetForm();
            });
        }).start();
    }

    private void resetForm() {
        editUnits.setText("");
        seekBarRebate.setProgress(0);
        rebatePercent = 0;
        txtRebateValue.setText("0%");
        unitsUsed = 0;
        totalCharges = 0;
        finalCost = 0;
        spinnerMonth.setSelection(0);
        selectedMonth = months[0];
        editUnits.setError(null);
        cardResults.setVisibility(View.GONE);
    }

    private void setupSaveButton() {
        btnSave.setOnClickListener(v -> {
            String unitsStr = editUnits.getText().toString().trim();

            if (unitsStr.isEmpty()) {
                Toast.makeText(this, "Please calculate first before saving", Toast.LENGTH_SHORT).show();
                return;
            }

            unitsUsed = Integer.parseInt(unitsStr);

            if (unitsUsed >= 1 && unitsUsed <= 1000 && rebatePercent >= 0 && rebatePercent <= 5) {
                totalCharges = ElectricityCalculator.calculateTotalCharges(unitsUsed);
                finalCost = ElectricityCalculator.calculateFinalCost(totalCharges, rebatePercent);
                saveRecordToDatabase();
            } else {
                Toast.makeText(this, "Please calculate first", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupViewRecordsButton() {
        btnViewRecords.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ViewRecordsActivity.class);
            startActivity(intent);
        });
    }

    private void setupAboutButton() {
        btnAbout.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AboutActivity.class);
            startActivity(intent);
        });
    }
}